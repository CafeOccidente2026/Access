import { HttpErrorResponse, provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ChangeDetectorRef } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { Subject, of, throwError } from 'rxjs';
import { beforeEach, describe, expect, it, vi } from 'vitest';

import content from '../../../../public/assets/data/user-management.json';
import { AgencyService } from '../../core/services/agency.service';
import { ContentService } from '../../core/services/content.service';
import { RoleService } from '../../core/services/role.service';
import { UserService } from '../../core/services/user.service';
import { UserManagementComponent, digitsOnly } from './user-management';

describe('UserManagementComponent', () => {
  let createAgency: ReturnType<typeof vi.fn>;

  beforeEach(() => {
    createAgency = vi.fn(() => of({ id: 50, name: 'Nueva', hasControlRecord: false, suggestedPrefix: null }));
    TestBed.configureTestingModule({
      providers: [
        provideRouter([{ path: 'menu-principal', children: [] }]),
        provideHttpClient(),
        provideHttpClientTesting(),
        { provide: ContentService, useValue: { loadJson: () => of(content) } },
        { provide: RoleService, useValue: { list: () => of([{ id: 1, name: 'ADMINISTRADOR' }]) } },
        { provide: AgencyService, useValue: { list: () => of([{ id: 1, name: 'Buesaco' }]), create: createAgency } },
        { provide: UserService, useValue: { list: () => of([]), create: vi.fn() } },
      ],
    });
  });

  it('HU-09 CA-1: the new agency is in the list right away, selected, with a control record warning', () => {
    const component = TestBed.createComponent(UserManagementComponent).componentInstance;
    component.newAgencyName = '  Nueva  ';
    component.createAgency();

    expect(createAgency).toHaveBeenCalledWith('Nueva');
    expect(component.agencies().map((a) => a.name)).toEqual(['Buesaco', 'Nueva']);
    expect(component.agencyId).toBe(50);
    expect(component.agencyNotice()).toBe(content.agencyCreatedNotice);
  });

  it('shows the server message when the name already exists', () => {
    createAgency.mockReturnValue(throwError(() => new HttpErrorResponse({
      status: 400, error: { message: 'Ya existe una agencia con ese nombre' } })));
    const component = TestBed.createComponent(UserManagementComponent).componentInstance;
    component.newAgencyName = 'Buesaco';
    component.createAgency();
    expect(component.agencyError()).toBe('Ya existe una agencia con ese nombre');
  });

  it('double submit: while saving, creating a user, an agency or saving an edit sends only once', () => {
    const userService = TestBed.inject(UserService) as unknown as { create: ReturnType<typeof vi.fn>; update: ReturnType<typeof vi.fn> };
    const pendingUser = new Subject<unknown>();
    userService.create.mockReturnValue(pendingUser);
    const fixture = TestBed.createComponent(UserManagementComponent);
    const component = fixture.componentInstance;
    Object.assign(component, { username: 'fiel1', idNumber: '9961699481', password: 'clave12345', roleId: 1, agencyId: 1 });

    component.createUser();
    component.createUser();
    component.onEnter('agencyId'); // Enter en el ultimo campo tambien crea
    expect(userService.create).toHaveBeenCalledTimes(1);
    fixture.detectChanges();
    const createButton = Array.from((fixture.nativeElement as HTMLElement).querySelectorAll('app-button button'))
      .find((b) => b.textContent?.trim() === content.createUserButton) as HTMLButtonElement;
    expect(createButton.disabled).toBe(true);
    pendingUser.error(new HttpErrorResponse({ status: 500 }));
    fixture.detectChanges();
    expect(createButton.disabled).toBe(false);

    const pendingAgency = new Subject<unknown>();
    createAgency.mockReturnValue(pendingAgency);
    component.newAgencyName = 'Nueva';
    component.createAgency();
    component.createAgency();
    expect(createAgency).toHaveBeenCalledTimes(1);
    pendingAgency.error(new HttpErrorResponse({ status: 500 }));

    const pendingEdit = new Subject<unknown>();
    userService.update = vi.fn(() => pendingEdit);
    component.startEdit({ id: 9, username: 'fiel1', idNumber: '1', active: true, roleId: 1, roleName: 'USUARIO', agencyId: 1, agencyName: 'Buesaco' });
    component.saveEdit();
    component.saveEdit();
    expect(userService.update).toHaveBeenCalledTimes(1);
  });

  it('HU-08: the Cedula only keeps digits, also in the input itself', () => {
    const input = document.createElement('input');
    input.value = '12a3b4';
    expect(digitsOnly(input)).toBe('1234');
    expect(input.value).toBe('1234');
  });

  it('HU-08 CA-1: the user is created with Cedula, Role and Agency; without Cedula it is not sent', () => {
    const userService = TestBed.inject(UserService) as unknown as { create: ReturnType<typeof vi.fn> };
    userService.create.mockReturnValue(of({}));
    const component = TestBed.createComponent(UserManagementComponent).componentInstance;
    Object.assign(component, { username: 'fiel1', password: 'clave12345', roleId: 1, agencyId: 1 });

    component.createUser();
    expect(userService.create).not.toHaveBeenCalled();
    expect(component.userError()).toBe(content.idNumberRequiredMessage);

    component.idNumber = '9961699481';
    component.createUser();
    expect(userService.create).toHaveBeenCalledWith({ username: 'fiel1', idNumber: '9961699481', password: 'clave12345', roleId: 1, agencyId: 1,
      allowedAgencyIds: [] });
  });

  it('C4: editing sends agency, role, active and only a new password; the list shows the saved user', () => {
    const saved = { id: 7, username: 'ana', idNumber: '55', active: false, roleId: 1, roleName: 'ADMINISTRADOR', agencyId: 1, agencyName: 'Buesaco' };
    const update = vi.fn(() => of(saved));
    const userService = TestBed.inject(UserService) as unknown as { list: ReturnType<typeof vi.fn>; update: typeof update };
    userService.update = update;
    const component = TestBed.createComponent(UserManagementComponent).componentInstance;
    component.users.set([{ ...saved, active: true, idNumber: null }]);

    component.startEdit(component.users()[0]);
    component.editActive = false;
    component.editIdNumber = '55';
    component.saveEdit();

    expect(update).toHaveBeenCalledWith(7, { username: 'ana', idNumber: '55', firstName: null, secondName: null,
      lastName: null, secondLastName: null, roleId: 1, agencyId: 1, active: false, password: null, allowedAgencyIds: [] });
    expect(component.users()[0].active).toBe(false);
    expect(component.editing()).toBeNull();
    expect(component.editNotice()).toBe(content.userSavedMessage);
  });

  it('S4: Desbloquear lets the user try again before the 15 minutes, only once per click burst', () => {
    const unlock = vi.fn(() => of(undefined));
    (TestBed.inject(UserService) as unknown as { unlock: typeof unlock }).unlock = unlock;
    const component = TestBed.createComponent(UserManagementComponent).componentInstance;
    component.startEdit({ id: 7, username: 'ana', idNumber: '55', active: true, roleId: 1, roleName: 'USUARIO', agencyId: 1, agencyName: 'Buesaco' });

    component.unlock();
    expect(unlock).toHaveBeenCalledExactlyOnceWith(7);
    expect(component.editNotice()).toBe(content.userUnlockedMessage);
    expect(component.editing()).not.toBeNull();
  });

  it('S4: while unlocking, a second click does not send again; an error is shown as it comes', () => {
    const pending = new Subject<void>();
    const unlock = vi.fn(() => pending);
    (TestBed.inject(UserService) as unknown as { unlock: typeof unlock }).unlock = unlock;
    const component = TestBed.createComponent(UserManagementComponent).componentInstance;
    component.unlock();
    expect(unlock).not.toHaveBeenCalled();
    component.startEdit({ id: 7, username: 'ana', idNumber: '55', active: true, roleId: 1, roleName: 'USUARIO', agencyId: 1, agencyName: 'Buesaco' });
    component.unlock();
    component.unlock();
    expect(unlock).toHaveBeenCalledTimes(1);
    pending.error(new HttpErrorResponse({ status: 404, error: { message: 'Usuario no encontrado' } }));
    expect(component.editError()).toBe('Usuario no encontrado');
  });

  it('C4: the server rules (last Administrator, own account) are shown as they come', () => {
    const userService = TestBed.inject(UserService) as unknown as { update: ReturnType<typeof vi.fn> };
    userService.update = vi.fn(() => throwError(() => new HttpErrorResponse({
      status: 400, error: { message: 'Debe quedar al menos un Administrador activo' } })));
    const component = TestBed.createComponent(UserManagementComponent).componentInstance;
    component.startEdit({ id: 1, username: 'admin', idNumber: null, active: true, roleId: 1, roleName: 'ADMINISTRADOR', agencyId: 1, agencyName: 'Buesaco' });
    component.editActive = false;
    component.saveEdit();
    expect(component.editError()).toBe('Debe quedar al menos un Administrador activo');
    expect(component.editing()).not.toBeNull();
  });

  it('CA-2: a weak password is not sent, neither when creating nor when editing', () => {
    const userService = TestBed.inject(UserService) as unknown as { create: ReturnType<typeof vi.fn>; update: ReturnType<typeof vi.fn> };
    userService.update = vi.fn();
    const component = TestBed.createComponent(UserManagementComponent).componentInstance;
    // Minimo 10 (pedido del 3-dic): 9 caracteres con letras y numeros ya no alcanzan.
    Object.assign(component, { username: 'fiel1', idNumber: '55', password: 'clave1234', roleId: 1, agencyId: 1 });
    component.createUser();
    expect(userService.create).not.toHaveBeenCalled();
    expect(component.userError()).toBe(content.passwordInvalidMessage);

    component.startEdit({ id: 7, username: 'ana', idNumber: '55', active: true, roleId: 1, roleName: 'USUARIO', agencyId: 1, agencyName: 'Buesaco' });
    component.editPassword = 'nueva1234';
    component.saveEdit();
    expect(userService.update).not.toHaveBeenCalled();
    expect(component.editError()).toBe(content.passwordInvalidMessage);

    component.cancelEdit();
    expect(component.editing()).toBeNull();
  });

  it('Enter on the last field creates the user and the server message is shown', () => {
    const userService = TestBed.inject(UserService) as unknown as { create: ReturnType<typeof vi.fn> };
    userService.create.mockReturnValue(throwError(() => new HttpErrorResponse({
      status: 400, error: { message: 'Ya existe un usuario con esa cedula' } })));
    const component = TestBed.createComponent(UserManagementComponent).componentInstance;
    Object.assign(component, { username: 'fiel1', idNumber: '55', password: 'clave12345', roleId: 1, agencyId: 1 });
    component.onEnter('username');
    component.onEnter('desconocido');
    expect(userService.create).not.toHaveBeenCalled();
    component.onEnter('agencyId');
    expect(userService.create).toHaveBeenCalled();
    expect(component.userError()).toBe('Ya existe un usuario con esa cedula');
  });

  it('prueba del 9-nov (segunda): choosing Rol moves to Agencia, and choosing Agencia moves to Crear Usuario without saving', async () => {
    const userService = TestBed.inject(UserService) as unknown as { create: ReturnType<typeof vi.fn> };
    const fixture = TestBed.createComponent(UserManagementComponent);
    document.body.appendChild(fixture.nativeElement);
    fixture.detectChanges();
    const el = fixture.nativeElement as HTMLElement;
    const choose = async (key: string) => {
      const select = el.querySelector<HTMLSelectElement>(`[data-field-key="${key}"]`)!;
      select.value = select.options[1].value;
      select.dispatchEvent(new Event('change'));
      fixture.detectChanges();
      await new Promise((resolve) => setTimeout(resolve));
    };

    await choose('roleId');
    expect(document.activeElement?.getAttribute('data-field-key')).toBe('agencyId');

    await choose('agencyId');
    expect(document.activeElement?.textContent?.trim()).toBe(content.createUserButton);
    expect(userService.create).not.toHaveBeenCalled();
    fixture.nativeElement.remove();
  });

  it('decision del 10-nov: an arrow on Rol only changes it; the focus stays until Enter', async () => {
    const fixture = TestBed.createComponent(UserManagementComponent);
    document.body.appendChild(fixture.nativeElement);
    fixture.detectChanges();
    await new Promise((resolve) => setTimeout(resolve)); // foco inicial en Usuario
    const select = (fixture.nativeElement as HTMLElement).querySelector<HTMLSelectElement>('[data-field-key="roleId"]')!;
    select.focus();

    select.dispatchEvent(new KeyboardEvent('keydown', { key: 'ArrowDown', bubbles: true }));
    select.value = select.options[1].value;
    select.dispatchEvent(new Event('change'));
    fixture.detectChanges();
    await new Promise((resolve) => setTimeout(resolve));
    expect(document.activeElement).toBe(select);

    select.dispatchEvent(new KeyboardEvent('keydown', { key: 'Enter', bubbles: true }));
    await new Promise((resolve) => setTimeout(resolve));
    expect(document.activeElement?.getAttribute('data-field-key')).toBe('agencyId');
    fixture.nativeElement.remove();
  });

  it('pedido del 18-nov: Editar opens above the list instead of Crear usuario, scrolls to it and focuses its first field', async () => {
    const scroll = vi.fn();
    Element.prototype.scrollIntoView = scroll;
    const fixture = TestBed.createComponent(UserManagementComponent);
    document.body.appendChild(fixture.nativeElement);
    fixture.detectChanges();
    const el = fixture.nativeElement as HTMLElement;

    fixture.componentInstance.startEdit({ id: 7, username: 'ana', idNumber: '55', active: true, roleId: 1, roleName: 'USUARIO', agencyId: 1, agencyName: 'Buesaco' });
    fixture.detectChanges();
    await new Promise((resolve) => setTimeout(resolve));

    const box = el.querySelector('[data-testid="edit-user"]')!;
    const list = el.querySelector('[data-testid="users"]')!;
    expect(box.compareDocumentPosition(list) & Node.DOCUMENT_POSITION_FOLLOWING).toBeTruthy();
    expect(el.querySelector('[data-create-user]')).toBeNull();
    expect(scroll).toHaveBeenCalled();
    // Pedido del 3-dic: todo se edita, asi que el primer campo es siempre Usuario.
    expect(document.activeElement?.getAttribute('data-edit-key')).toBe('username');

    fixture.componentInstance.startEdit({ id: 1, username: 'admin', idNumber: null, active: true, roleId: 1, roleName: 'ADMINISTRADOR', agencyId: 1, agencyName: 'Buesaco' });
    fixture.detectChanges();
    await new Promise((resolve) => setTimeout(resolve));
    expect(document.activeElement?.getAttribute('data-edit-key')).toBe('username');

    fixture.componentInstance.cancelEdit();
    fixture.detectChanges();
    expect(el.querySelector('[data-testid="edit-user"]')).toBeNull();
    expect(el.querySelector('[data-create-user]')).not.toBeNull();
    fixture.nativeElement.remove();
  });

  it('pedido del 18-nov: the browser and password managers do not autofill Usuario or the passwords', () => {
    const fixture = TestBed.createComponent(UserManagementComponent);
    fixture.detectChanges();
    const el = fixture.nativeElement as HTMLElement;
    expect(el.querySelector('[data-field-key="username"]')?.getAttribute('autocomplete')).toBe('off');
    expect(el.querySelector('[data-field-key="password"]')?.getAttribute('autocomplete')).toBe('new-password');

    fixture.componentInstance.startEdit({ id: 7, username: 'ana', idNumber: '55', active: true, roleId: 1, roleName: 'USUARIO', agencyId: 1, agencyName: 'Buesaco' });
    fixture.detectChanges();
    expect(el.querySelector('[data-testid="edit-user"] input[type="password"]')?.getAttribute('autocomplete')).toBe('new-password');
  });

  it('7-dic: choosing the agency shows its point prefix; saving sends it once and the list shows the new one', () => {
    const pending = new Subject<unknown>();
    const updatePointPrefix = vi.fn(() => pending);
    TestBed.overrideProvider(AgencyService, { useValue: {
      list: () => of([{ id: 1, name: 'Buesaco', pointPrefix: 'BU' }, { id: 7, name: 'Santa María', pointPrefix: null }]),
      create: createAgency, updatePointPrefix } });
    const fixture = TestBed.createComponent(UserManagementComponent);
    const component = fixture.componentInstance;

    component.choosePrefixAgency(1);
    expect(component.pointPrefix).toBe('BU');
    component.choosePrefixAgency(7);
    expect(component.pointPrefix).toBe('');
    component.pointPrefix = 'stm';
    component.savePointPrefix();
    component.savePointPrefix();
    expect(updatePointPrefix).toHaveBeenCalledTimes(1);
    expect(updatePointPrefix).toHaveBeenCalledWith(7, 'stm');
    pending.next({ id: 7, name: 'Santa María', pointPrefix: 'STM' });
    pending.complete();

    expect(component.pointPrefix).toBe('STM');
    expect(component.agencies().map((a) => a.pointPrefix)).toEqual(['BU', 'STM']);
    expect(component.agencyNotice()).toBe(content.pointPrefixSavedNotice);
  });

  it('7-dic: without agency or prefix nothing is sent; the server message is shown', () => {
    const updatePointPrefix = vi.fn(() => throwError(() => new HttpErrorResponse({
      status: 400, error: { message: 'El prefijo del punto lleva de 1 a 5 letras, sin números (ej. YA)' } })));
    TestBed.overrideProvider(AgencyService, { useValue: {
      list: () => of([{ id: 1, name: 'Buesaco', pointPrefix: 'BU' }]), create: createAgency, updatePointPrefix } });
    const component = TestBed.createComponent(UserManagementComponent).componentInstance;

    component.savePointPrefix();
    component.choosePrefixAgency(1);
    component.pointPrefix = '  ';
    component.savePointPrefix();
    expect(updatePointPrefix).not.toHaveBeenCalled();

    component.pointPrefix = 'YA1';
    component.savePointPrefix();
    expect(component.agencyError()).toBe('El prefijo del punto lleva de 1 a 5 letras, sin números (ej. YA)');
  });

  it('creating an agency is optional: an empty name does nothing', () => {
    const component = TestBed.createComponent(UserManagementComponent).componentInstance;
    component.createAgency();
    expect(createAgency).not.toHaveBeenCalled();
  });

  const ana = { id: 7, username: 'ana', idNumber: '55', active: true, roleId: 1, roleName: 'USUARIO', agencyId: 1,
    agencyName: 'Buesaco', firstName: 'ANA', secondName: null, lastName: 'PEREZ', secondLastName: 'GOMEZ' };

  it('pedido del 3-dic: editing changes every field, the names included, and sends them all', async () => {
    const update = vi.fn(() => of({ ...ana, username: 'ana.maria', firstName: 'ANA MARIA' }));
    (TestBed.inject(UserService) as unknown as { update: typeof update }).update = update;
    const fixture = TestBed.createComponent(UserManagementComponent);
    const component = fixture.componentInstance;
    component.users.set([ana]);
    component.startEdit(ana);
    fixture.detectChanges();
    await fixture.whenStable();
    const box = (fixture.nativeElement as HTMLElement).querySelector('[data-testid="edit-user"]')!;
    const value = (key: string) => (box.querySelector(`[data-edit-key="${key}"]`) as HTMLInputElement).value;
    expect(value('username')).toBe('ana');
    expect(value('idNumber')).toBe('55');
    expect(value('firstName')).toBe('ANA');
    expect(value('secondLastName')).toBe('GOMEZ');

    Object.assign(component, { editUsername: ' ana.maria ', editIdNumber: '56', editFirstName: 'ana maria', editSecondName: '' });
    component.saveEdit();
    expect(update).toHaveBeenCalledWith(7, { username: 'ana.maria', idNumber: '56', firstName: 'ana maria', secondName: null,
      lastName: 'PEREZ', secondLastName: 'GOMEZ', roleId: 1, agencyId: 1, active: true, password: null, allowedAgencyIds: [] });
    expect(component.users()[0].username).toBe('ana.maria');
  });

  it('pedido del 3-dic: an empty Usuario is not sent', () => {
    const update = vi.fn();
    (TestBed.inject(UserService) as unknown as { update: typeof update }).update = update;
    const component = TestBed.createComponent(UserManagementComponent).componentInstance;
    component.startEdit(ana);
    component.editUsername = '  ';
    component.saveEdit();
    expect(update).not.toHaveBeenCalled();
  });

  it('pedido del 3-dic: the edit box warns that editing is to correct data, not to hand the user to someone else', () => {
    const fixture = TestBed.createComponent(UserManagementComponent);
    fixture.componentInstance.startEdit(ana);
    fixture.detectChanges();
    expect((fixture.nativeElement as HTMLElement).querySelector('[data-testid="edit-warning"]')?.textContent?.trim())
      .toBe('Si el usuario lo va a usar otra persona, desactívelo y cree uno nuevo; editar es para corregir datos.');
  });

  it('pedido del 3-dic: the eye shows and hides the password, when creating and when editing', () => {
    const fixture = TestBed.createComponent(UserManagementComponent);
    fixture.detectChanges();
    const el = fixture.nativeElement as HTMLElement;
    const createInput = () => el.querySelector('[data-field-key="password"]') as HTMLInputElement;
    expect(createInput().type).toBe('password');
    (el.querySelector('[data-testid="create-password"] app-password-toggle button') as HTMLButtonElement).click();
    fixture.detectChanges();
    expect(createInput().type).toBe('text');
    expect(createInput().closest('[data-keep-case]')).not.toBeNull(); // visible, no la pasa a mayusculas

    fixture.componentInstance.startEdit(ana);
    fixture.detectChanges();
    const editInput = () => el.querySelector('[data-edit-key="password"]') as HTMLInputElement;
    expect(editInput().type).toBe('password');
    const eye = el.querySelector('[data-testid="edit-user"] app-password-toggle button') as HTMLButtonElement;
    expect(eye.getAttribute('aria-label')).toBe(content.showPasswordLabel);
    eye.click();
    fixture.detectChanges();
    expect(editInput().type).toBe('text');
    expect(editInput().closest('[data-keep-case]')).not.toBeNull();
    expect(eye.getAttribute('aria-label')).toBe(content.hidePasswordLabel);
  });

  it('pedido del 3-dic: Eliminar asks first; Cancelar does nothing; confirming deletes once and takes it off the list', () => {
    const pending = new Subject<void>();
    const remove = vi.fn(() => pending);
    (TestBed.inject(UserService) as unknown as { delete: typeof remove }).delete = remove;
    const fixture = TestBed.createComponent(UserManagementComponent);
    const component = fixture.componentInstance;
    component.users.set([ana]);
    component.startEdit(ana);
    fixture.detectChanges();
    const el = fixture.nativeElement as HTMLElement;
    (Array.from(el.querySelectorAll('button')) as HTMLButtonElement[]).find((b) => b.textContent?.trim() === content.deleteButton)!.click();
    fixture.detectChanges();
    expect(el.textContent).toContain(content.deleteConfirm.replace('{username}', 'ana'));
    (Array.from(el.querySelectorAll('app-confirm-dialog button')) as HTMLButtonElement[])
      .find((b) => b.textContent?.trim() === content.deleteCancel)!.click();
    fixture.detectChanges();
    expect(remove).not.toHaveBeenCalled();
    expect(component.confirmingDelete()).toBe(false);

    component.askDelete();
    component.confirmDelete();
    component.confirmDelete();
    expect(remove).toHaveBeenCalledExactlyOnceWith(7);
    pending.next();
    pending.complete();
    expect(component.users()).toEqual([]);
    expect(component.editing()).toBeNull();
    expect(component.editNotice()).toBe(content.userDeletedMessage);
  });

  it('pedido del 3-dic: a user with records is not deleted and the server message is shown', () => {
    const remove = vi.fn(() => throwError(() => new HttpErrorResponse({
      status: 400, error: { message: 'Este usuario tiene registros; desactívelo en lugar de eliminarlo' } })));
    (TestBed.inject(UserService) as unknown as { delete: typeof remove }).delete = remove;
    const component = TestBed.createComponent(UserManagementComponent).componentInstance;
    component.users.set([ana]);
    component.confirmDelete(); // sin usuario en edicion no hace nada
    expect(remove).not.toHaveBeenCalled();
    component.startEdit(ana);
    component.askDelete();
    component.confirmDelete();
    expect(component.editError()).toBe('Este usuario tiene registros; desactívelo en lugar de eliminarlo');
    expect(component.users()).toEqual([ana]);
    expect(component.editing()).not.toBeNull();
  });

  describe('pedido del 3-dic: agencias permitidas', () => {
    const roles = [{ id: 1, name: 'ADMINISTRADOR' }, { id: 2, name: 'USUARIO' }];
    const agencies = [{ id: 1, name: 'Buesaco 1' }, { id: 4, name: 'El Tambo' }, { id: 5, name: 'Matituy' }];

    function render() {
      TestBed.overrideProvider(RoleService, { useValue: { list: () => of(roles) } });
      TestBed.overrideProvider(AgencyService, { useValue: { list: () => of(agencies), create: createAgency } });
      const fixture = TestBed.createComponent(UserManagementComponent);
      fixture.detectChanges();
      // Los campos se asignan sin evento: la vista OnPush se marca para repintar, como lo haria el ngModel.
      const refresh = () => { fixture.debugElement.injector.get(ChangeDetectorRef).markForCheck(); fixture.detectChanges(); };
      return { fixture, refresh, component: fixture.componentInstance, el: fixture.nativeElement as HTMLElement };
    }

    const boxes = (el: HTMLElement, where: string) =>
      Array.from(el.querySelectorAll(`[data-testid="${where}"] input[type="checkbox"]`)) as HTMLInputElement[];

    it('creating, the Administrator marks the other agencies where the user works; the assigned one is not offered', () => {
      const create = vi.fn(() => of({}));
      const { refresh, component, el } = render();
      (TestBed.inject(UserService) as unknown as { create: typeof create }).create = create;
      Object.assign(component, { username: 'fiel2', idNumber: '77', password: 'clave12345', roleId: 2, agencyId: 1 });
      refresh();
      const options = boxes(el, 'create-allowed');
      expect(options.map((b) => b.closest('label')?.textContent?.trim())).toEqual(['El Tambo', 'Matituy']);
      options[0].click();
      component.createUser();
      expect(create).toHaveBeenCalledWith(expect.objectContaining({ agencyId: 1, allowedAgencyIds: [4] }));
    });

    it('editing, the allowed agencies come checked, can change, and are sent', () => {
      const update = vi.fn(() => of({}));
      const { fixture, component, el } = render();
      (TestBed.inject(UserService) as unknown as { update: typeof update }).update = update;
      component.startEdit({ id: 9, username: 'fiel', idNumber: '1', active: true, roleId: 2, roleName: 'USUARIO', agencyId: 1,
        agencyName: 'Buesaco 1', allowedAgencyIds: [1, 4], allowedAgencies: 'Buesaco 1, El Tambo' });
      fixture.detectChanges();
      const options = boxes(el, 'edit-allowed');
      expect(options.map((b) => b.checked)).toEqual([true, false]);
      options[0].click();
      options[1].click();
      component.saveEdit();
      expect(update).toHaveBeenCalledWith(9, expect.objectContaining({ allowedAgencyIds: [5] }));
    });

    it('the Administrator works with his Agencias button: no checkboxes for that role', () => {
      const { refresh, component, el } = render();
      Object.assign(component, { roleId: 1, agencyId: 1 });
      refresh();
      expect(el.querySelector('[data-testid="create-allowed"]')).toBeNull();
      component.roleId = 2;
      refresh();
      expect(el.querySelector('[data-testid="create-allowed"]')).not.toBeNull();
    });

    it('the list shows every agency where the user works', () => {
      const { fixture, component, el } = render();
      component.users.set([{ id: 9, username: 'fiel', idNumber: '1', active: true, roleId: 2, roleName: 'USUARIO', agencyId: 1,
        agencyName: 'Buesaco 1', allowedAgencyIds: [1, 4], allowedAgencies: 'Buesaco 1, El Tambo' }]);
      fixture.detectChanges();
      expect(el.querySelector('[data-testid="users"] tbody')?.textContent).toContain('Buesaco 1, El Tambo');
    });
  });
});
