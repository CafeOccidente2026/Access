import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of, throwError } from 'rxjs';
import { beforeEach, describe, expect, it, vi } from 'vitest';

import menu from '../../../../public/assets/data/main-menu.json';
import { Screen, UserRole } from '../../core/models';
import { API_BASE_URL } from '../../core/config/api.config';
import { AgencyService } from '../../core/services/agency.service';
import { AuthService } from '../../core/services/auth.service';
import { ContentService } from '../../core/services/content.service';
import { MainMenuComponent } from './main-menu';

const ADMIN_ONLY = ['Registro de Control', 'Usuarios'];

describe('MainMenuComponent (HU-01, HU-06)', () => {
  let chooseSpy: ReturnType<typeof vi.spyOn>;

  beforeEach(() => localStorage.clear());

  let fixtureRef: { detectChanges(): void } | null = null;

  function render(role: UserRole, screens: readonly Screen[] = []): HTMLElement {
    localStorage.setItem('cafeoccidente.token', 'jwt');
    localStorage.setItem('cafeoccidente.role', role);
    localStorage.setItem('cafeoccidente.agencyId', '1');
    localStorage.setItem('cafeoccidente.screens', JSON.stringify(screens));
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        provideHttpClient(),
        provideHttpClientTesting(),
        { provide: ContentService, useValue: { loadJson: () => of(menu) } },
        { provide: AgencyService, useValue: { list: () => of([{ id: 1, name: 'Buesaco' }, { id: 4, name: 'El Tambo' }]) } },
      ],
    });
    chooseSpy = vi
      .spyOn(TestBed.inject(AuthService), 'chooseWorkingAgency')
      .mockReturnValue(of({ username: 'x', roleName: role, agencyId: 4, agencyName: 'El Tambo' }));
    const fixture = TestBed.createComponent(MainMenuComponent);
    fixture.detectChanges();
    fixtureRef = fixture;
    return fixture.nativeElement as HTMLElement;
  }

  const labels = (el: HTMLElement) => Array.from(el.querySelectorAll('app-button')).map((b) => b.textContent?.trim());

  it('marca: the heading only says APLICATIVO DE COMPRAS, without the year', () => {
    const el = render('USUARIO');
    expect(el.querySelector('[data-testid="main-menu-heading"]')?.textContent?.trim()).toBe('APLICATIVO DE COMPRAS');
    expect(el.textContent).not.toContain('AÑO');
  });

  it('CA-1: the Administrator sees every option, including the exclusive ones, and the Agencias button', () => {
    const el = render('ADMINISTRADOR');
    expect(labels(el)).toEqual(expect.arrayContaining([...ADMIN_ONLY, 'Actualizar Anuncios', 'Compras', 'Suministros', 'Vendedores']));
    expect(el.querySelector('[data-testid="agencies"]')).not.toBeNull();
  });

  it('CA-2: the User does not see the exclusive options nor Agencias, but sees Compras', () => {
    const el = render('USUARIO');
    expect(labels(el)).toContain('Compras');
    for (const exclusive of [...ADMIN_ONLY, 'Actualizar Anuncios']) {
      expect(labels(el)).not.toContain(exclusive);
    }
    expect(el.querySelector('[data-testid="agencies"]')).toBeNull();
  });

  it('simulador (3-dic): the User and the Administrator see Simulador de compra; Operaciones does not', () => {
    expect(labels(render('USUARIO'))).toContain('Simulador de compra');
    TestBed.resetTestingModule();
    expect(labels(render('ADMINISTRADOR'))).toContain('Simulador de compra');
    TestBed.resetTestingModule();
    expect(labels(render('OPERACIONES'))).not.toContain('Simulador de compra');
  });

  it('CA-3: Operaciones only sees Actualizar Anuncios (plus leaving the application)', () => {
    expect(labels(render('OPERACIONES'))).toEqual(['Actualizar Anuncios', 'Salir de la aplicación']);
  });

  it('HU-01 CA-4: a granted screen shows its option, and the menu that holds it, to a role without it', () => {
    expect(labels(render('USUARIO', ['REGISTRO_CONTROL']))).toContain('Registro de Control');
    TestBed.resetTestingModule();
    expect(labels(render('OPERACIONES', ['ANULAR_DOCUMENTO']))).toEqual(['Actualizar Anuncios', 'Compras', 'Salir de la aplicación']);
  });

  it('C6: Operaciones with Acceso a Tablas gets the way back to Acceso Principal', () => {
    expect(labels(render('OPERACIONES', ['ACCESO_TABLAS']))).toEqual([
      'Actualizar Anuncios',
      'Volver Acceso Principal',
      'Salir de la aplicación',
    ]);
  });

  it('HU-05: the User with Corregir Compra gets the way back to Acceso Principal, where Menú Habilitación is', () => {
    expect(labels(render('USUARIO', ['CORREGIR_COMPRA']))).toContain('Volver Acceso Principal');
  });

  it('HU-03 CA-3: opening the menu rereads the permissions, so a revoked screen disappears', () => {
    const el = render('USUARIO', ['REGISTRO_CONTROL']);
    expect(labels(el)).toContain('Registro de Control');

    TestBed.inject(HttpTestingController)
      .expectOne(`${API_BASE_URL}/me`)
      .flush({ username: 'x', roleName: 'USUARIO', agencyId: 1, agencyName: 'Buesaco 1', screens: [] });
    fixtureRef?.detectChanges();

    expect(labels(el)).not.toContain('Registro de Control');
  });

  it('RF-29 (7-dic, el area lo reabre): Contabilizado vuelve al menu, solo para el Administrador', () => {
    expect(labels(render('ADMINISTRADOR'))).toContain('Contabilizado');
    TestBed.resetTestingModule();
    expect(labels(render('USUARIO'))).not.toContain('Contabilizado');
  });

  it('HU-06 CA-1: choosing an agency in the Agencias button sends it to the server', () => {
    const el = render('ADMINISTRADOR');
    const select = el.querySelector('[data-testid="agencies"] select') as HTMLSelectElement;
    expect(select.value).toBe('1');

    select.value = '4';
    select.dispatchEvent(new Event('change'));

    expect(chooseSpy).toHaveBeenCalledWith(4);
  });

  it('prueba del 11-nov (punto 4): if the agency cannot be chosen, shows the reason of the server', () => {
    const el = render('ADMINISTRADOR');
    chooseSpy.mockReturnValue(throwError(() => ({ error: { message: 'La agencia no tiene Registro de Control' } })));
    const select = el.querySelector('[data-testid="agencies"] select') as HTMLSelectElement;
    select.value = '4';
    select.dispatchEvent(new Event('change'));

    fixtureRef?.detectChanges();
    expect(el.textContent).toContain('La agencia no tiene Registro de Control');
  });
});
