import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { beforeEach, describe, expect, it } from 'vitest';

import { API_BASE_URL } from '../config/api.config';
import { AuthService } from './auth.service';

/** La agencia de trabajo la decide el servidor (RF-05.1); la sesion solo la guarda para mostrarla. */
describe('AuthService', () => {
  let auth: AuthService;
  let backend: HttpTestingController;
  const tambo = { username: 'admin', roleName: 'ADMINISTRADOR', agencyId: 4, agencyName: 'El Tambo' };

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    auth = TestBed.inject(AuthService);
    backend = TestBed.inject(HttpTestingController);
  });

  it('HU-06 CA-1: the chosen agency becomes the working agency of the session', () => {
    auth.chooseWorkingAgency(4).subscribe();
    const request = backend.expectOne(`${API_BASE_URL}/me/working-agency`);
    expect(request.request.method).toBe('PUT');
    expect(request.request.body).toEqual({ agencyId: 4 });
    request.flush(tambo);

    expect(auth.agencyId()).toBe(4);
    expect(auth.agencyName()).toBe('El Tambo');
    expect(localStorage.getItem('cafeoccidente.agencyName')).toBe('El Tambo');
  });

  it('opening the app refreshes role and agency from the server', () => {
    localStorage.setItem('cafeoccidente.token', 'jwt');
    auth.refreshSession().subscribe();
    backend.expectOne(`${API_BASE_URL}/me`).flush(tambo);

    expect(auth.roleName()).toBe('ADMINISTRADOR');
    expect(auth.agencyId()).toBe(4);
  });

  it('M1: signing out clears the session right away and tells the server, with the old token', () => {
    localStorage.setItem('cafeoccidente.token', 'jwt-viejo');
    localStorage.setItem('cafeoccidente.username', 'jperez');
    auth.signOut().subscribe();

    expect(auth.getToken()).toBeNull();
    expect(auth.username()).toBeNull();
    const request = backend.expectOne(`${API_BASE_URL}/me/logout`);
    expect(request.request.method).toBe('POST');
    expect(request.request.headers.get('Authorization')).toBe('Bearer jwt-viejo');
    request.flush(null, { status: 204, statusText: 'No Content' });
  });

  it('M1: if the server does not answer, the session is closed in the browser anyway', () => {
    localStorage.setItem('cafeoccidente.token', 'jwt-viejo');
    let done = false;
    auth.signOut().subscribe({ complete: () => (done = true) });
    backend.expectOne(`${API_BASE_URL}/me/logout`).flush(null, { status: 0, statusText: 'Unknown Error' });
    expect(done).toBe(true);
    expect(auth.getToken()).toBeNull();
  });

  it('M1: without a session, signing out does not call the server', () => {
    auth.signOut().subscribe();
    backend.expectNone(`${API_BASE_URL}/me/logout`);
  });

  it('without a session there is nothing to refresh', () => {
    let session: unknown = 'sin respuesta';
    auth.refreshSession().subscribe((s) => (session = s));
    backend.expectNone(`${API_BASE_URL}/me`);
    expect(session).toBeNull();
  });

  it('hasRole: no role list means any session', () => {
    localStorage.setItem('cafeoccidente.role', 'OPERACIONES');
    const fresh = TestBed.inject(AuthService);
    fresh.roleName.set('OPERACIONES');
    expect(fresh.hasRole(undefined)).toBe(true);
    expect(fresh.hasRole(['ADMINISTRADOR', 'OPERACIONES'])).toBe(true);
    expect(fresh.hasRole(['ADMINISTRADOR', 'USUARIO'])).toBe(false);
  });
});
