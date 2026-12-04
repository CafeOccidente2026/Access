import { CommonModule } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, ElementRef, effect, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { forkJoin } from 'rxjs';

import { AgencyOption, LoginRequest } from '../../core/models/user.model';
import { AuthService } from '../../core/services/auth.service';
import { ContentService } from '../../core/services/content.service';
import { NavigationService } from '../../core/services/navigation.service';
import { AppButtonComponent, PasswordToggleComponent, WindowShellComponent } from '../../shared/ui';
import { LoginContent, ShellContent } from './login.model';

/** Orden de captura y de avance de foco al presionar Enter. */
const FOCUS_ORDER: readonly string[] = ['username', 'password'];

/** Pantalla de autenticacion, replica del dialogo "AplicCompras Login" de Access (encabezado: ApliCompras). */
@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule, WindowShellComponent, AppButtonComponent, PasswordToggleComponent],
  templateUrl: './login.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class LoginComponent {
  private readonly content = inject(ContentService);
  private readonly navigation = inject(NavigationService);
  private readonly auth = inject(AuthService);
  private readonly elementRef = inject(ElementRef);

  readonly page = toSignal(
    forkJoin({
      shell: this.content.loadJson<ShellContent>('shell'),
      form: this.content.loadJson<LoginContent>('login'),
    }),
  );

  /** M1: todo «Salir» llega al login; al abrirlo se cierra en el servidor la sesion que hubiera. */
  private readonly signedOut = toSignal(this.auth.signOut());

  username = '';
  password = '';
  readonly showPassword = signal(false);
  readonly errorMessage = signal<string | null>(null);
  /** Fiel con varias agencias (3-dic): se pregunta en cada inicio de sesion en cual trabaja hoy. */
  readonly agencyChoices = signal<readonly AgencyOption[]>([]);

  constructor() {
    // Foco en el campo Usuario apenas la pantalla termina de cargar su contenido.
    effect(() => {
      if (this.page()) {
        this.focusField(FOCUS_ORDER[0]);
      }
    });
  }

  togglePasswordVisibility(): void {
    this.showPassword.update((value) => !value);
  }

  /** Enter avanza al siguiente campo; en el ultimo (Contraseña) dispara el login. */
  onEnter(field: string): void {
    const idx = FOCUS_ORDER.indexOf(field);
    if (idx === -1) {
      return;
    }
    if (idx === FOCUS_ORDER.length - 1) {
      this.onAccept();
      return;
    }
    this.focusField(FOCUS_ORDER[idx + 1]);
  }

  private focusField(key: string): void {
    setTimeout(() => {
      const el = this.elementRef.nativeElement.querySelector(`[data-field-key="${key}"]`) as HTMLElement | null;
      el?.focus();
    });
  }

  onAccept(): void {
    this.signIn({ username: this.username, password: this.password });
  }

  /** La agencia escogida: el login se repite con ella y el servidor revisa que le este permitida. */
  chooseAgency(agencyId: number): void {
    this.agencyChoices.set([]);
    this.signIn({ username: this.username, password: this.password, agencyId });
  }

  /** Cancelar la pregunta: no entra a ninguna agencia y la clave se borra. */
  cancelAgency(): void {
    this.agencyChoices.set([]);
    this.password = '';
  }

  private signIn(request: LoginRequest): void {
    this.errorMessage.set(null);
    this.auth.login(request).subscribe({
      // El rol ADMIN pasa por "Acceso Principal"; el resto de roles va directo a "Menu Principal".
      next: (response) => {
        if (!response.token) {
          this.agencyChoices.set(response.agencies ?? []);
          return;
        }
        this.navigation.goTo(
          this.auth.isAdmin() ? this.page()?.form.successRoute : this.page()?.form.userSuccessRoute,
        );
      },
      // El servidor marca con code USER_DISABLED al usuario desactivado que digito bien su contrasena, y con
      // LOGIN_LOCKED la espera por intentos fallidos (S4): ese mensaje dice cuanto falta.
      error: (error: unknown) => {
        const form = this.page()?.form;
        const code = error instanceof HttpErrorResponse ? error.error?.code : undefined;
        // 403: la agencia escogida no le esta permitida (el servidor dice por que).
        if (code === 'LOGIN_LOCKED' || (error instanceof HttpErrorResponse && error.status === 403 && error.error?.message)) {
          this.errorMessage.set((error as HttpErrorResponse).error.message);
          return;
        }
        const disabled = code === 'USER_DISABLED';
        this.errorMessage.set((disabled ? form?.userDisabledError : form?.invalidCredentialsError) ?? null);
      },
    });
  }

  onCancel(): void {
    this.username = '';
    this.password = '';
    this.errorMessage.set(null);
  }
}
