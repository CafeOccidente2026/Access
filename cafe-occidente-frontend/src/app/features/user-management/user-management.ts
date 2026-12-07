import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, Component, ElementRef, computed, effect, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { finalize } from 'rxjs';

/** Misma regla que UserRequest.password en el backend (Pattern): minimo 10 caracteres, letras y numeros (3-dic). */
const PASSWORD_PATTERN = /^(?=.*[A-Za-z])(?=.*\d).{10,}$/;

/** Orden de captura y de avance de foco al presionar Enter. */
const FOCUS_ORDER: readonly string[] = ['username', 'idNumber', 'password', 'roleId', 'agencyId'];

/** La cedula solo acepta numeros (RF-07): se limpia el input mismo para que la letra no quede visible. */
export function digitsOnly(input: HTMLInputElement): string {
  input.value = input.value.replace(/\D/g, '');
  return input.value;
}

/** Mensaje del backend: el de la validacion de campo o el de la regla de negocio. */
function apiError(err: HttpErrorResponse): string | undefined {
  const fieldError = err.error?.fieldErrors && Object.values(err.error.fieldErrors)[0];
  return (fieldError as string | undefined) ?? err.error?.message;
}

/** Texto sin espacios de mas, o null si queda vacio. */
function orNull(value: string): string | null {
  return value.trim() || null;
}

/** Ruta a la que vuelve la pantalla al crear el usuario con exito (misma que closeRoute del access-window). */
const CLOSE_ROUTE = '/menu-principal';

import { Agency } from '../../core/models/agency.model';
import { Role } from '../../core/models/role.model';
import { User } from '../../core/models/user.model';
import { AgencyService } from '../../core/services/agency.service';
import { ContentService } from '../../core/services/content.service';
import { NavigationService } from '../../core/services/navigation.service';
import { RoleService } from '../../core/services/role.service';
import { UserService } from '../../core/services/user.service';
import { AccessWindowComponent, AppButtonComponent, PasswordToggleComponent } from '../../shared/ui';
import { UserManagementContent } from './user-management.model';
import { changedByKeyboard } from '../../shared/utils/select-keys';
import { saveOnce } from '../../shared/utils/save-once';
import { ConfirmDialogComponent } from '../../shared/ui/confirm-dialog/confirm-dialog';

/** Pantalla ADMIN: alta de usuarios (HU-08), alta de agencias (HU-09) y edicion de usuarios (fase 3, C4). */
@Component({
  selector: 'app-user-management',
  standalone: true,
  imports: [ConfirmDialogComponent, CommonModule, FormsModule, AccessWindowComponent, AppButtonComponent, PasswordToggleComponent],
  templateUrl: './user-management.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class UserManagementComponent {
  private readonly content = inject(ContentService);
  private readonly agencyService = inject(AgencyService);
  private readonly roleService = inject(RoleService);
  private readonly userService = inject(UserService);
  private readonly navigation = inject(NavigationService);
  private readonly elementRef = inject(ElementRef);

  readonly page = toSignal(this.content.loadJson<UserManagementContent>('user-management'));
  readonly roles = signal<Role[]>([]);
  readonly agencies = signal<Agency[]>([]);

  readonly digitsOnly = digitsOnly;
  readonly users = signal<User[]>([]);

  username = '';
  idNumber = '';
  password = '';
  roleId: number | null = null;
  agencyId: number | null = null;
  readonly userError = signal<string | null>(null);
  /** Otras agencias en que trabaja el usuario (3-dic), al crear y al editar. */
  allowedAgencyIds: number[] = [];
  editAllowedAgencyIds: number[] = [];

  /** El ojito de la contrasena (pedido del 3-dic), al crear y al editar. */
  readonly showPassword = signal(false);
  readonly showEditPassword = signal(false);

  /** Usuario en edicion y sus valores (fase 3, C4; todos los datos desde el pedido del 3-dic). */
  readonly editing = signal<User | null>(null);
  editUsername = '';
  editFirstName = '';
  editSecondName = '';
  editLastName = '';
  editSecondLastName = '';
  editRoleId: number | null = null;
  editAgencyId: number | null = null;
  editActive = true;
  editPassword = '';
  editIdNumber = '';
  readonly editError = signal<string | null>(null);
  readonly editNotice = signal<string | null>(null);
  /** Eliminar pregunta antes (pedido del 3-dic). */
  readonly confirmingDelete = signal(false);
  readonly deleteMessage = computed(() =>
    (this.page()?.deleteConfirm ?? '').replace('{username}', this.editing()?.username ?? ''));

  /** Hay un guardado en curso: los botones que guardan quedan deshabilitados y Enter no vuelve a enviar. */
  readonly saving = signal(false);

  newAgencyName = '';
  readonly agencyNotice = signal<string | null>(null);
  readonly agencyError = signal<string | null>(null);
  /** 7-dic: agencia y prefijo del punto que el Administrador edita. */
  prefixAgencyId: number | null = null;
  pointPrefix = '';

  constructor() {
    this.roleService.list().subscribe((roles) => this.roles.set(roles));
    this.agencyService.list().subscribe((agencies) => this.agencies.set(agencies));
    this.userService.list().subscribe((users) => this.users.set(users));
    // Foco en el primer campo apenas la pantalla termina de cargar su contenido.
    effect(() => {
      if (this.page()) {
        this.focusField(FOCUS_ORDER[0]);
      }
    });
  }

  /** Enter avanza al siguiente campo; en el ultimo (Agencia) dispara la creacion. */
  onEnter(field: string): void {
    const idx = FOCUS_ORDER.indexOf(field);
    if (idx === -1) {
      return;
    }
    if (idx === FOCUS_ORDER.length - 1) {
      this.createUser();
      return;
    }
    this.focusField(FOCUS_ORDER[idx + 1]);
  }

  /** Prueba del 9-nov (segunda): al elegir en una lista pasa al siguiente campo; despues de Agencia, a Crear Usuario
   *  (sin crear: eso lo hace Enter). */
  onChosen(field: string): void {
    if (changedByKeyboard(this.elementRef.nativeElement.querySelector(`[data-field-key="${field}"]`))) {
      return; // con la flecha solo cambia (decision del 10-nov)
    }
    const next = FOCUS_ORDER[FOCUS_ORDER.indexOf(field) + 1];
    if (next) {
      this.focusField(next);
      return;
    }
    setTimeout(() => this.elementRef.nativeElement.querySelector('[data-create-user] button')?.focus());
  }

  private focusField(key: string): void {
    setTimeout(() => {
      const el = this.elementRef.nativeElement.querySelector(`[data-field-key="${key}"]`) as HTMLElement | null;
      el?.focus();
    });
  }

  /** HU-09: la agencia nueva entra de inmediato a la lista y queda elegida para el usuario. */
  createAgency(): void {
    if (this.saving()) {
      return;
    }
    this.agencyNotice.set(null);
    this.agencyError.set(null);
    const name = this.newAgencyName.trim();
    if (!name) {
      return;
    }
    this.saving.set(true);
    this.agencyService.create(name).pipe(finalize(() => this.saving.set(false))).subscribe({
      next: (agency) => {
        this.agencies.update((list) => [...list, agency]);
        this.agencyId = agency.id;
        this.newAgencyName = '';
        this.agencyNotice.set(this.page()?.agencyCreatedNotice ?? null);
      },
      error: (err: HttpErrorResponse) => this.agencyError.set(apiError(err) ?? this.page()?.errorMessage ?? null),
    });
  }

  /** Al elegir la agencia se ve su prefijo actual para cambiarlo. */
  choosePrefixAgency(id: number | null): void {
    this.prefixAgencyId = id;
    this.pointPrefix = this.agencies().find((a) => a.id === id)?.pointPrefix ?? '';
  }

  savePointPrefix(): void {
    const id = this.prefixAgencyId;
    if (id == null || !this.pointPrefix.trim()) {
      return;
    }
    this.agencyNotice.set(null);
    this.agencyError.set(null);
    saveOnce(this.saving, () => this.agencyService.updatePointPrefix(id, this.pointPrefix), {
      next: (agency) => {
        this.agencies.update((list) => list.map((a) => (a.id === agency.id ? agency : a)));
        this.pointPrefix = agency.pointPrefix ?? '';
        this.agencyNotice.set(this.page()?.pointPrefixSavedNotice ?? null);
      },
      error: (err: HttpErrorResponse) => this.agencyError.set(apiError(err) ?? this.page()?.errorMessage ?? null),
    });
  }

  createUser(): void {
    if (this.saving()) {
      return;
    }
    this.userError.set(null);
    if (!this.roleId || !this.agencyId) {
      return;
    }
    if (!this.idNumber) {
      this.userError.set(this.page()?.idNumberRequiredMessage ?? null);
      return;
    }
    if (!PASSWORD_PATTERN.test(this.password)) {
      this.userError.set(this.page()?.passwordInvalidMessage ?? null);
      return;
    }
    this.saving.set(true);
    this.userService
      .create({
        username: this.username,
        idNumber: this.idNumber,
        password: this.password,
        roleId: this.roleId,
        agencyId: this.agencyId,
        allowedAgencyIds: this.others(this.allowedAgencyIds, this.agencyId, this.roleId),
      })
      .pipe(finalize(() => this.saving.set(false)))
      .subscribe({
        next: () => this.navigation.goTo(CLOSE_ROUTE),
        // El mensaje del backend (validacion de campo o regla) dice que corregir; el generico no.
        error: (err: HttpErrorResponse) => this.userError.set(apiError(err) ?? this.page()?.errorMessage ?? null),
      });
  }

  startEdit(user: User): void {
    this.editError.set(null);
    this.editNotice.set(null);
    this.confirmingDelete.set(false);
    this.showEditPassword.set(false);
    this.editUsername = user.username;
    this.editIdNumber = user.idNumber ?? '';
    this.editFirstName = user.firstName ?? '';
    this.editSecondName = user.secondName ?? '';
    this.editLastName = user.lastName ?? '';
    this.editSecondLastName = user.secondLastName ?? '';
    this.editRoleId = user.roleId;
    this.editAgencyId = user.agencyId;
    this.editActive = user.active;
    this.editPassword = '';
    this.editAllowedAgencyIds = (user.allowedAgencyIds ?? []).filter((id) => id !== user.agencyId);
    this.editing.set(user);
    // Pedido del 18-nov: el cuadro sale arriba; la pantalla sube a el y el cursor queda en su primer campo.
    setTimeout(() => {
      const box = this.elementRef.nativeElement.querySelector('[data-testid="edit-user"]') as HTMLElement | null;
      box?.scrollIntoView({ block: 'start' });
      (box?.querySelector('[data-edit-key="username"]') as HTMLElement | null)?.focus();
    });
  }

  cancelEdit(): void {
    this.editing.set(null);
  }

  /** Las reglas del ultimo Administrador y de no desactivarse a si mismo las aplica el servidor. */
  saveEdit(): void {
    if (this.saving()) {
      return;
    }
    const user = this.editing();
    const username = this.editUsername.trim();
    if (!user || !username || !this.editRoleId || !this.editAgencyId) {
      return;
    }
    this.editError.set(null);
    if (this.editPassword && !PASSWORD_PATTERN.test(this.editPassword)) {
      this.editError.set(this.page()?.passwordInvalidMessage ?? null);
      return;
    }
    this.saving.set(true);
    this.userService
      .update(user.id, {
        username,
        idNumber: this.editIdNumber || null,
        firstName: orNull(this.editFirstName),
        secondName: orNull(this.editSecondName),
        lastName: orNull(this.editLastName),
        secondLastName: orNull(this.editSecondLastName),
        roleId: this.editRoleId,
        agencyId: this.editAgencyId,
        active: this.editActive,
        password: this.editPassword || null,
        allowedAgencyIds: this.others(this.editAllowedAgencyIds, this.editAgencyId, this.editRoleId),
      })
      .pipe(finalize(() => this.saving.set(false)))
      .subscribe({
        next: (saved) => {
          this.users.update((list) => list.map((u) => (u.id === saved.id ? saved : u)));
          this.editing.set(null);
          this.editNotice.set(this.page()?.userSavedMessage ?? null);
        },
        error: (err: HttpErrorResponse) => this.editError.set(apiError(err) ?? this.page()?.errorMessage ?? null),
      });
  }

  /** S4: quita la espera por intentos fallidos de login del usuario en edicion, sin cerrar la edicion. */
  unlock(): void {
    const user = this.editing();
    if (!user) {
      return;
    }
    this.editError.set(null);
    this.editNotice.set(null);
    saveOnce(this.saving, () => this.userService.unlock(user.id), {
      next: () => this.editNotice.set(this.page()?.userUnlockedMessage ?? null),
      error: (err: HttpErrorResponse) => this.editError.set(apiError(err) ?? this.page()?.errorMessage ?? null),
    });
  }

  /** El Administrador trabaja con su boton Agencias: no se le marcan agencias (3-dic). */
  isAdminRole(roleId: number | null): boolean {
    return this.roles().find((r) => r.id === roleId)?.name === 'ADMINISTRADOR';
  }

  /** Las agencias que se le pueden permitir ademas de la asignada. */
  otherAgencies(assignedId: number | null): Agency[] {
    return this.agencies().filter((a) => a.id !== assignedId);
  }

  toggleAllowed(list: number[], agencyId: number): number[] {
    return list.includes(agencyId) ? list.filter((id) => id !== agencyId) : [...list, agencyId];
  }

  /** Las marcadas, sin la asignada; ninguna para el Administrador. */
  private others(list: number[], assignedId: number | null, roleId: number | null): number[] {
    return this.isAdminRole(roleId) ? [] : list.filter((id) => id !== assignedId);
  }

  askDelete(): void {
    this.editError.set(null);
    this.editNotice.set(null);
    this.confirmingDelete.set(true);
  }

  /** Solo se elimina un usuario sin registros: si tiene, el servidor dice que se desactive y no se borra nada. */
  confirmDelete(): void {
    const user = this.editing();
    if (!user) {
      return;
    }
    saveOnce(this.saving, () => this.userService.delete(user.id), {
      complete: () => {
        this.confirmingDelete.set(false);
        this.users.update((list) => list.filter((u) => u.id !== user.id));
        this.editing.set(null);
        this.editNotice.set(this.page()?.userDeletedMessage ?? null);
      },
      error: (err: HttpErrorResponse) => {
        this.confirmingDelete.set(false);
        this.editError.set(apiError(err) ?? this.page()?.errorMessage ?? null);
      },
    });
  }
}
