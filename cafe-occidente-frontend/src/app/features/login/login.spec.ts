import { HttpErrorResponse } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of, tap, throwError } from 'rxjs';
import { beforeEach, describe, expect, it, vi } from 'vitest';

import loginContent from '../../../../public/assets/data/login.json';
import shellContent from '../../../../public/assets/data/shell.json';
import { AuthService } from '../../core/services/auth.service';
import { ContentService } from '../../core/services/content.service';
import { NavigationService } from '../../core/services/navigation.service';
import { LoginComponent } from './login';

function loginFailingWith(body: unknown, status = 401): LoginComponent {
  TestBed.configureTestingModule({
    providers: [
      provideRouter([]),
      { provide: ContentService, useValue: { loadJson: (name: string) => of(name === 'login' ? loginContent : shellContent) } },
      { provide: AuthService, useValue: {
        signOut: () => of(undefined),
        login: () => throwError(() => new HttpErrorResponse({ status, error: body })),
      } },
    ],
  });
  const component = TestBed.createComponent(LoginComponent).componentInstance;
  component.onAccept();
  return component;
}

describe('LoginComponent', () => {
  beforeEach(() => TestBed.resetTestingModule());

  it('tells a disabled user to contact the Administrator', () => {
    const component = loginFailingWith({ code: 'USER_DISABLED', message: 'x' });
    expect(component.errorMessage()).toBe('Su usuario está desactivado. Comuníquese con el Administrador.');
  });

  it('a wrong password keeps the usual message', () => {
    const component = loginFailingWith({ message: 'Usuario o contrasena invalidos' });
    expect(component.errorMessage()).toBe('Usuario o contraseña incorrectos');
  });

  it('M1: opening the login closes the previous session in the server (every "Salir" ends here)', () => {
    let signedOut = 0;
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        { provide: ContentService, useValue: { loadJson: (name: string) => of(name === 'login' ? loginContent : shellContent) } },
        { provide: AuthService, useValue: { signOut: () => of(undefined).pipe(tap(() => signedOut++)) } },
      ],
    });
    TestBed.createComponent(LoginComponent).detectChanges();
    expect(signedOut).toBe(1);
  });

  it('marca: shows the Café Occidente logo instead of the lock, and the bar says ApliCompras with the logo', () => {
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        { provide: ContentService, useValue: { loadJson: (name: string) => of(name === 'login' ? loginContent : shellContent) } },
        { provide: AuthService, useValue: { signOut: () => of(undefined) } },
      ],
    });
    const fixture = TestBed.createComponent(LoginComponent);
    fixture.detectChanges();
    const el = fixture.nativeElement as HTMLElement;
    const logo = 'assets/images/cafe-occidente-logo.png';

    expect(el.textContent).not.toContain('🔒');
    expect(el.querySelector('h1')?.textContent?.trim()).toBe('ApliCompras');
    expect(el.querySelector('[data-testid="login-logo"]')?.getAttribute('src')).toBe(logo);
    const bar = el.querySelector('app-window-shell header') as HTMLElement;
    expect(bar.textContent).toContain('ApliCompras');
    expect(bar.querySelector('img')?.getAttribute('src')).toBe(logo);
  });

  it('S4: after too many attempts it says how long to wait, as the server says', () => {
    const message = 'Demasiados intentos fallidos. Intente de nuevo en 12 minutos.';
    const component = loginFailingWith({ code: 'LOGIN_LOCKED', message }, 429);
    expect(component.errorMessage()).toBe(message);
  });

  describe('pedido del 3-dic: fieles con varias agencias', () => {
    const agencies = [{ id: 1, name: 'Buesaco 1' }, { id: 4, name: 'El Tambo' }];

    function render(login: ReturnType<typeof vi.fn>, isAdmin = false) {
      const goTo = vi.fn();
      TestBed.configureTestingModule({
        providers: [
          provideRouter([]),
          { provide: ContentService, useValue: { loadJson: (name: string) => of(name === 'login' ? loginContent : shellContent) } },
          { provide: AuthService, useValue: { signOut: () => of(undefined), login, isAdmin: () => isAdmin } },
          { provide: NavigationService, useValue: { goTo } },
        ],
      });
      const fixture = TestBed.createComponent(LoginComponent);
      fixture.detectChanges();
      const component = fixture.componentInstance;
      component.username = 'fiel';
      component.password = 'Clave12345';
      return { fixture, component, goTo, el: fixture.nativeElement as HTMLElement };
    }

    it('with one agency it goes straight in, without asking', () => {
      const login = vi.fn(() => of({ token: 't', agencyId: 1 }));
      const { component, goTo, el } = render(login);
      component.onAccept();
      expect(login).toHaveBeenCalledExactlyOnceWith({ username: 'fiel', password: 'Clave12345' });
      expect(goTo).toHaveBeenCalledWith(loginContent.userSuccessRoute);
      expect(el.querySelector('[data-testid="agency-choice"]')).toBeNull();
    });

    it('with several it always asks where the user works today, and signs in with the chosen one', () => {
      const login = vi.fn((request: { agencyId?: number }) =>
        of(request.agencyId ? { token: 't', agencyId: request.agencyId } : { token: null, agencies }));
      const { fixture, component, goTo, el } = render(login);
      component.onAccept();
      fixture.detectChanges();
      const box = el.querySelector('[data-testid="agency-choice"]')!;
      expect(box.textContent).toContain('¿En qué agencia trabaja hoy?');
      const buttons = Array.from(box.querySelectorAll('button')) as HTMLButtonElement[];
      expect(buttons.map((b) => b.textContent?.trim())).toEqual(['Buesaco 1', 'El Tambo', loginContent.cancelLabel]);
      expect(goTo).not.toHaveBeenCalled();

      buttons[1].click();
      expect(login).toHaveBeenLastCalledWith({ username: 'fiel', password: 'Clave12345', agencyId: 4 });
      expect(goTo).toHaveBeenCalledWith(loginContent.userSuccessRoute);
      fixture.detectChanges();
      expect(el.querySelector('[data-testid="agency-choice"]')).toBeNull();
    });

    it('Cancelar closes the question and signs in nowhere', () => {
      const login = vi.fn(() => of({ token: null, agencies }));
      const { fixture, component, goTo } = render(login);
      component.onAccept();
      component.cancelAgency();
      fixture.detectChanges();
      expect(component.agencyChoices()).toEqual([]);
      expect(component.password).toBe('');
      expect(goTo).not.toHaveBeenCalled();
    });

    it('a refused agency shows the message of the server', () => {
      const login = vi.fn((request: { agencyId?: number }) => request.agencyId
        ? throwError(() => new HttpErrorResponse({ status: 403, error: { message: 'No tiene permitido trabajar en esa agencia' } }))
        : of({ token: null, agencies }));
      const { component } = render(login);
      component.onAccept();
      component.chooseAgency(4);
      expect(component.errorMessage()).toBe('No tiene permitido trabajar en esa agencia');
      expect(component.agencyChoices()).toEqual([]);
    });
  });
});
