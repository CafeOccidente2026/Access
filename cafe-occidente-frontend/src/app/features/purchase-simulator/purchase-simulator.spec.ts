import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of } from 'rxjs';
import { beforeEach, describe, expect, it } from 'vitest';

import content from '../../../../public/assets/data/purchase-simulator.json';
import { routes } from '../../app.routes';
import { ContentService } from '../../core/services/content.service';
import { PurchaseSimulatorComponent } from './purchase-simulator';

/**
 * Simulador gemelo (pedido del área, 3-dic): arriba el aviso y el tipo de compra; abajo la misma pantalla real de
 * compra de ese tipo en modo simulación.
 */
describe('PurchaseSimulatorComponent', () => {
  let backend: HttpTestingController;

  function render() {
    localStorage.setItem('cafeoccidente.token', 'jwt');
    const forms: Record<string, object> = { 'purchase-simulator': content };
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        provideHttpClient(),
        provideHttpClientTesting(),
        { provide: ContentService, useValue: { loadJson: (name: string) => of(forms[name] ?? { windowTitle: name, topFields: [], identificationFields: [], messages: {} }) } },
      ],
    });
    backend = TestBed.inject(HttpTestingController);
    const fixture = TestBed.createComponent(PurchaseSimulatorComponent);
    fixture.detectChanges();
    const el = fixture.nativeElement as HTMLElement;
    const choose = (testid: string, value: string) => {
      const select = el.querySelector(`[data-testid="${testid}"]`) as HTMLSelectElement;
      select.value = value;
      select.dispatchEvent(new Event('change'));
      fixture.detectChanges();
    };
    return { el, choose };
  }

  beforeEach(() => {
    localStorage.clear();
    TestBed.resetTestingModule();
  });

  it('muestra el aviso grande: SIMULACIÓN — NO SE GUARDA NI GENERA FACTURA', () => {
    const { el } = render();
    expect(el.querySelector('[data-testid="simulation-banner"]')?.textContent?.trim())
      .toBe('SIMULACIÓN — NO SE GUARDA NI GENERA FACTURA');
  });

  it('el tipo de compra muestra la pantalla real de ese tipo (gemelos)', () => {
    const { el, choose } = render();
    expect(el.querySelector('app-dry-coffee-form')).not.toBeNull();
    choose('kind', 'HUSK');
    expect(el.querySelector('app-husk-form')).not.toBeNull();
    expect(el.querySelector('app-dry-coffee-form')).toBeNull();
    choose('kind', 'GREEN');
    expect(el.querySelector('app-green-coffee-form')).not.toBeNull();
  });

  it('tiene el tipo de vendedor para simular sin cédula', () => {
    const { el } = render();
    const options = Array.from(el.querySelectorAll('[data-testid="seller-kind"] option')).map((o) => o.textContent?.trim());
    expect(options).toEqual(['Asociado', 'No asociado', 'Asociación']);
  });

  it('ninguno de los tres tipos pide consecutivo ni guarda, y no hay botón Guardar ni Imprimir', () => {
    const { el, choose } = render();
    for (const kind of ['HUSK', 'GREEN', 'DRY']) {
      choose('kind', kind);
      const buttons = Array.from(el.querySelectorAll('button')).map((b) => b.textContent?.trim());
      expect(buttons).not.toContain('Imprimir');
      expect(buttons).not.toContain('Guardar');
    }
    expect(backend.match((r) => r.url.includes('next-invoice-number'))).toEqual([]);
    expect(backend.match((r) => r.method === 'POST')).toEqual([]);
  });

  it('la ruta es solo para el Usuario y el Administrador', () => {
    const route = routes.flatMap((r) => r.children ?? []).find((r) => r.path === 'simulador');
    expect(route?.data?.['roles']).toEqual(['ADMINISTRADOR', 'USUARIO']);
  });
});
