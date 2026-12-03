import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of } from 'rxjs';
import { beforeEach, describe, expect, it } from 'vitest';

import content from '../../../../public/assets/data/purchase-simulator.json';
import { routes } from '../../app.routes';
import { API_BASE_URL } from '../../core/config/api.config';
import { ContentService } from '../../core/services/content.service';
import { PurchaseSimulatorComponent } from './purchase-simulator';

/** Simulador de compra (pedido del area, 3-dic): calcula como la vista previa y no guarda nada. */
describe('PurchaseSimulatorComponent', () => {
  let backend: HttpTestingController;

  function render(): { el: HTMLElement; detect: () => void; component: PurchaseSimulatorComponent } {
    localStorage.setItem('cafeoccidente.token', 'jwt');
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        provideHttpClient(),
        provideHttpClientTesting(),
        { provide: ContentService, useValue: { loadJson: () => of(content) } },
      ],
    });
    backend = TestBed.inject(HttpTestingController);
    const fixture = TestBed.createComponent(PurchaseSimulatorComponent);
    fixture.detectChanges();
    backend.expectOne(`${API_BASE_URL}/funds`).flush([{ id: 1, code: 'RP', name: 'Resolucion Propia' }]);
    fixture.detectChanges();
    return { el: fixture.nativeElement as HTMLElement, detect: () => fixture.detectChanges(), component: fixture.componentInstance };
  }

  const buttons = (el: HTMLElement) => Array.from(el.querySelectorAll('button')).map((b) => b.textContent?.trim() ?? '');
  const set = (el: HTMLElement, selector: string, value: string) => {
    const input = el.querySelector(selector) as HTMLInputElement | HTMLSelectElement;
    input.value = value;
    input.dispatchEvent(new Event(input.tagName === 'SELECT' ? 'change' : 'input'));
  };

  beforeEach(() => {
    localStorage.clear();
    TestBed.resetTestingModule();
  });

  it('shows the big banner: SIMULACIÓN — NO SE GUARDA NI GENERA FACTURA', () => {
    const { el } = render();
    expect(el.querySelector('[data-testid="simulation-banner"]')?.textContent?.trim())
      .toBe('SIMULACIÓN — NO SE GUARDA NI GENERA FACTURA');
  });

  it('has no button to save nor to print, only Simular', () => {
    const { el } = render();
    expect(buttons(el)).toEqual(['Simular']);
    for (const word of ['Guardar', 'Aceptar', 'Imprimir', 'Facturar']) {
      expect(el.textContent).not.toContain(word);
    }
  });

  it('the kind selector changes the fields: green has Vr Kilo Comp, husk has Peso Almendra, dry has Especial', () => {
    const { el, detect } = render();
    const labels = () => Array.from(el.querySelectorAll('[data-testid="simulation-field"] span')).map((s) => s.textContent?.trim());
    expect(el.querySelector('[data-testid="special"]')).not.toBeNull();
    expect(labels()).toContain('Peso Tot Alm');
    set(el, '[data-testid="kind"]', 'GREEN');
    detect();
    expect(labels()).toContain('Vr Kilo Comp');
    expect(el.querySelector('[data-testid="special"]')).toBeNull();
    set(el, '[data-testid="kind"]', 'HUSK');
    detect();
    expect(labels()).toContain('Peso Almendra');
    expect(labels()).not.toContain('Vr Kilo Comp');
  });

  it('without id number it asks for the seller kind; with id number it hides it', () => {
    const { el, detect } = render();
    expect(el.querySelector('[data-testid="seller-kind"]')).not.toBeNull();
    set(el, '[data-testid="id-number"]', '12345');
    detect();
    expect(el.querySelector('[data-testid="seller-kind"]')).toBeNull();
  });

  it('Simular sends only the chosen kind to the simulation endpoint (never to create a purchase) and shows the result', () => {
    const { el, detect } = render();
    set(el, '[data-testid="kind"]', 'HUSK');
    detect();
    set(el, '[data-testid="seller-kind"]', 'ASOCIADO');
    for (const input of Array.from(el.querySelectorAll('[data-testid="simulation-field"] input')) as HTMLInputElement[]) {
      input.value = '10';
      input.dispatchEvent(new Event('input'));
    }
    detect();
    (el.querySelector('[data-testid="simulate"] button') as HTMLButtonElement).click();
    const request = backend.expectOne(`${API_BASE_URL}/purchases/simulation`);
    expect(request.request.method).toBe('POST');
    expect(request.request.body.kind).toBe('HUSK');
    expect(request.request.body.sellerKind).toBe('ASOCIADO');
    expect(request.request.body.husk.fundId).toBe(1);
    expect(request.request.body.dryCoffee).toBeNull();
    expect(request.request.body.greenCoffee).toBeNull();
    request.flush({ kind: 'HUSK', sellerName: '', dryCoffee: null, greenCoffee: null,
      husk: { netKg: 10, almondPercentage: 50, unitPrice: 9000, grossValue: 90000, inventoryValue: 90000,
        associateContribution: 1800, cooperativeDiscount: 0, withholding: 0, netToPay: 88200 } });
    detect();
    expect(el.querySelector('[data-testid="result-netToPay"]')?.textContent).toContain('88.200');
    backend.verify();
  });

  it('dry coffee sends the chosen fund, special and id number; an empty field goes as 0 and empty sacks as null', () => {
    const { el, detect } = render();
    set(el, '[data-testid="special"]', 'ESTANDAR');
    set(el, '[data-testid="id-number"]', ' 1335632 ');
    detect();
    const inputs = Array.from(el.querySelectorAll('[data-testid="simulation-field"] input')) as HTMLInputElement[];
    inputs[1].value = '300,5';
    inputs[1].dispatchEvent(new Event('input'));
    detect();
    (el.querySelector('[data-testid="simulate"] button') as HTMLButtonElement).click();
    const request = backend.expectOne(`${API_BASE_URL}/purchases/simulation`);
    expect(request.request.body.kind).toBe('DRY');
    expect(request.request.body.idNumber).toBe('1335632');
    expect(request.request.body.sellerKind).toBeNull();
    expect(request.request.body.dryCoffee).toMatchObject({ fundId: 1, specialType: 'ESTANDAR', idNumber: '1335632',
      grossKg: 300.5, bagsCount: null, tareKg: 0 });
    expect(request.request.body.husk).toBeNull();
    request.flush({ kind: 'DRY', sellerName: 'LUIS PACHAJOA', husk: null, greenCoffee: null,
      dryCoffee: { netKg: 298, unitPrice: 20138, netToPay: 5953115 } });
    detect();
    expect(el.textContent).toContain('LUIS PACHAJOA');
    expect(el.querySelector('[data-testid="result-netKg"]')).not.toBeNull();
    expect(el.querySelector('[data-testid="result-almondPercentage"]')).toBeNull();
  });

  it('shows the reason the server gives when it cannot simulate, and clears the previous result', () => {
    const { el, detect } = render();
    set(el, '[data-testid="seller-kind"]', 'NO_ASOCIADO');
    (el.querySelector('[data-testid="simulate"] button') as HTMLButtonElement).click();
    backend.expectOne(`${API_BASE_URL}/purchases/simulation`).flush(
      { message: 'No hay un anuncio de precio vigente para esa agencia/fondo/especial' },
      { status: 404, statusText: 'Not Found' },
    );
    detect();
    expect(el.textContent).toContain('No hay un anuncio de precio vigente');
    expect(el.querySelector('[data-testid^="result-"]')).toBeNull();
  });

  it('without a message from the server it shows the generic error', () => {
    const { el, detect } = render();
    (el.querySelector('[data-testid="simulate"] button') as HTMLButtonElement).click();
    backend.expectOne(`${API_BASE_URL}/purchases/simulation`).flush(null, { status: 500, statusText: 'Error' });
    detect();
    expect(el.textContent).toContain('No se pudo simular');
  });

  it('changing the kind or a value clears the previous result', () => {
    const { el, detect, component } = render();
    component.result.set({ kind: 'DRY', sellerName: '', husk: null, greenCoffee: null, dryCoffee: { netToPay: 1 } });
    detect();
    expect(el.querySelector('[data-testid="result-netToPay"]')).not.toBeNull();
    component.setValue('grossKg', '10');
    expect(component.result()).toBeNull();
    component.result.set({ kind: 'DRY', sellerName: '', husk: null, greenCoffee: null, dryCoffee: { netToPay: 1 } });
    component.setKind('GREEN');
    expect(component.result()).toBeNull();
    expect(component.values()).toEqual({});
  });

  it('the route is only for the User and the Administrator', () => {
    const route = routes.flatMap((r) => r.children ?? []).find((r) => r.path === 'simulador');
    expect(route?.data?.['roles']).toEqual(['ADMINISTRADOR', 'USUARIO']);
  });
});
