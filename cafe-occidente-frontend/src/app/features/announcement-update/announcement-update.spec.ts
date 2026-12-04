import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Subject, of, throwError } from 'rxjs';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';

import content from '../../../../public/assets/data/announcement-update.json';
import { NavigationService } from '../../core/services/navigation.service';
import { AnnouncementService } from '../../core/services/announcement.service';
import { ContentService } from '../../core/services/content.service';
import { SUCCESS_MESSAGE_DURATION_MS } from '../../shared/ui';
import { AnnouncementUpdateComponent } from './announcement-update';

const TYPES = [
  { specialType: 'RN', basePriceLoad: 1546900, specialSurcharge: 80000, defectiveUnitPrice: 6000, announcementDate: '2026-10-26' },
  { specialType: 'ILLY', basePriceLoad: null, specialSurcharge: null, defectiveUnitPrice: null, announcementDate: null },
];

describe('AnnouncementUpdateComponent (HU-10, HU-11)', () => {
  let service: {
    funds: ReturnType<typeof vi.fn>;
    publishAll: ReturnType<typeof vi.fn>;
    types: ReturnType<typeof vi.fn>;
    publishType: ReturnType<typeof vi.fn>;
    publishTypes: ReturnType<typeof vi.fn>;
  };

  let navigation: { goTo: ReturnType<typeof vi.fn> };

  beforeEach(() => {
    vi.useFakeTimers();
    navigation = { goTo: vi.fn() };
    service = {
      funds: vi.fn(() => of([{ id: 1, code: 'RP' }, { id: 2, code: 'LF' }])),
      publishAll: vi.fn(() => of([{ announcementNumber: 'SDBU-33' }])),
      types: vi.fn(() => of(TYPES)),
      publishType: vi.fn(() => of([{ announcementNumber: 'SDBU-34' }])),
      publishTypes: vi.fn(() => of([{ announcementNumber: 'SDBU-35' }])),
    };
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        { provide: ContentService, useValue: { loadJson: () => of(content) } },
        { provide: AnnouncementService, useValue: service },
        { provide: NavigationService, useValue: navigation },
      ],
    });
  });

  afterEach(() => vi.useRealTimers());

  function render() {
    const fixture = TestBed.createComponent(AnnouncementUpdateComponent);
    fixture.detectChanges();
    vi.runOnlyPendingTimers();
    return { fixture, component: fixture.componentInstance, el: fixture.nativeElement as HTMLElement };
  }

  const field = (el: HTMLElement, key: string) => el.querySelector(`[data-field-key="${key}"]`) as HTMLElement;

  it('RN-08.1: the cursor starts on Fondo, and Enter only moves on when the field is filled', () => {
    const { component, el } = render();
    expect(document.activeElement).toBe(field(el, 'fundId'));

    component.onEnter('fundId');
    vi.runOnlyPendingTimers();
    expect(document.activeElement).toBe(field(el, 'fundId'));

    component.fundId = 1;
    component.onEnter('fundId');
    vi.runOnlyPendingTimers();
    expect(document.activeElement).toBe(field(el, 'basePriceLoad'));

    component.onEnter('basePriceLoad'); // vacio: no guarda
    expect(service.publishAll).not.toHaveBeenCalled();
  });

  it('prueba del 9-nov (segunda): choosing a Fondo in the list moves on to the price', () => {
    const { fixture, el } = render();
    const select = field(el, 'fundId') as HTMLSelectElement;

    select.value = select.options[1].value;
    select.dispatchEvent(new Event('change'));
    fixture.detectChanges();
    vi.runOnlyPendingTimers();

    expect(document.activeElement).toBe(field(el, 'basePriceLoad'));
  });

  it('decision del 10-nov: an arrow on Fondo only changes it; the focus stays until Enter', () => {
    const { fixture, el } = render();
    const select = field(el, 'fundId') as HTMLSelectElement;
    select.focus();

    select.dispatchEvent(new KeyboardEvent('keydown', { key: 'ArrowDown', bubbles: true }));
    select.value = select.options[1].value;
    select.dispatchEvent(new Event('change'));
    fixture.detectChanges();
    vi.runOnlyPendingTimers();
    expect(document.activeElement).toBe(select);

    select.dispatchEvent(new KeyboardEvent('keydown', { key: 'Enter', bubbles: true }));
    vi.runOnlyPendingTimers();
    expect(document.activeElement).toBe(field(el, 'basePriceLoad'));
  });

  it('RN-08.1: the mouse cannot skip an empty Fondo', () => {
    const { component, el } = render();
    component.onFocus('basePriceLoad');
    vi.runOnlyPendingTimers();
    expect(document.activeElement).toBe(field(el, 'fundId'));
  });

  it('HU-10 CA-1 and CA-2: one price for every type, then "Anuncio actualizado" for 3 seconds', () => {
    const { fixture, component, el } = render();
    component.fundId = 1;
    component.onPriceInput('1546900');
    expect(component.basePriceLoad).toBe('1.546.900');

    component.onEnter('basePriceLoad');
    expect(service.publishAll).toHaveBeenCalledWith({ fundId: 1, basePriceLoad: 1546900 });

    fixture.detectChanges();
    expect(el.querySelector('app-confirm-dialog')?.textContent).toContain('Anuncio actualizado');
    vi.advanceTimersByTime(SUCCESS_MESSAGE_DURATION_MS - 1);
    expect(component.message()).toBe('Anuncio actualizado');
    vi.advanceTimersByTime(1);
    expect(component.message()).toBeNull();
    expect(SUCCESS_MESSAGE_DURATION_MS).toBe(3000);
  });

  it('C6 (prueba del 11-nov, punto 1): the Guardar on top closes the window after the 3 seconds of the notice', () => {
    const { component } = render();
    component.fundId = 1;
    component.onPriceInput('1546900');
    component.onEnter('basePriceLoad');

    vi.advanceTimersByTime(SUCCESS_MESSAGE_DURATION_MS - 1);
    expect(navigation.goTo).not.toHaveBeenCalled();
    vi.advanceTimersByTime(1);
    expect(navigation.goTo).toHaveBeenCalledWith('/menu-principal');
  });

  it('HU-11 CA-1: Actualizar lists each type with its price, bonus and pasilla price', () => {
    const { fixture, component, el } = render();
    component.openList();
    expect(service.types).not.toHaveBeenCalled(); // sin Fondo no hay listado

    component.fundId = 1;
    component.openList();
    fixture.detectChanges();
    expect(service.types).toHaveBeenCalledWith(1);
    const cells = Array.from(el.querySelectorAll('[data-testid="types"] tbody tr')).map((tr) =>
      Array.from(tr.querySelectorAll('input')).map((i) => i.value),
    );
    expect(el.querySelector('[data-testid="types"]')?.textContent).toContain('RN');
    expect(cells[0]).toEqual(['1.546.900', '80.000', '6.000']);
    expect(cells[1]).toEqual(['', '0', '0']);

    component.onFundChange();
    expect(component.rows()).toBeNull();
  });

  it('accessibility: each input of the list has its own id and a label that says what it is', () => {
    const { fixture, component, el } = render();
    component.fundId = 1;
    component.openList();
    fixture.detectChanges();
    const inputs = Array.from(el.querySelectorAll<HTMLInputElement>('[data-testid="types"] tbody input'));
    expect(new Set(inputs.map((i) => i.id)).size).toBe(inputs.length);
    expect(inputs.map((i) => i.labels?.[0]?.textContent?.trim())).toEqual([
      'Pr Base Carg Perg Seco de RN', 'SobrePr Carga Esp de RN', 'Precio Pasilla de RN',
      'Pr Base Carg Perg Seco de ILLY', 'SobrePr Carga Esp de ILLY', 'Precio Pasilla de ILLY',
    ]);
    expect(inputs[1].labels?.[0]?.htmlFor).toBe(inputs[1].id);
  });

  it('HU-11 CA-2: saving a row sends only that type; an unchanged price takes the price of the day', () => {
    const { component } = render();
    component.fundId = 1;
    component.openList();
    const rn = component.rows()![0];

    component.onRowInput(rn, 'specialSurcharge', '100000');
    component.saveRow(rn);
    expect(service.publishType).toHaveBeenLastCalledWith({
      fundId: 1, specialType: 'RN', basePriceLoad: null, specialSurcharge: 100000, defectiveUnitPrice: 6000,
    });

    component.onPriceInput('1600000'); // precio del dia digitado arriba
    component.saveRow(component.rows()![0]);
    expect(service.publishType).toHaveBeenLastCalledWith(expect.objectContaining({ basePriceLoad: 1600000 }));

    const changed = component.rows()![0];
    component.onRowInput(changed, 'basePriceLoad', '1700000');
    component.saveRow(changed);
    expect(service.publishType).toHaveBeenLastCalledWith(expect.objectContaining({ basePriceLoad: 1700000 }));
    expect(component.message()).toBe('Anuncio actualizado');
    // C6: el Guardar de una fila no cierra la pantalla.
    vi.advanceTimersByTime(SUCCESS_MESSAGE_DURATION_MS);
    expect(navigation.goTo).not.toHaveBeenCalled();
  });

  it('double submit: while saving, a second click or Enter does not send again and the buttons are disabled', () => {
    const pending = new Subject<unknown[]>();
    service.publishAll.mockReturnValue(pending);
    const { fixture, component, el } = render();
    component.fundId = 1;
    component.onPriceInput('1546900');

    component.save();
    component.save();
    component.onEnter('basePriceLoad');
    fixture.detectChanges();
    expect(service.publishAll).toHaveBeenCalledTimes(1);
    const saveButton = Array.from(el.querySelectorAll('app-button button')).find((b) => b.textContent?.trim() === 'Guardar');
    expect((saveButton as HTMLButtonElement).disabled).toBe(true);

    pending.next([]);
    pending.complete();
    fixture.detectChanges();
    expect(component.saving()).toBe(false);
    expect((saveButton as HTMLButtonElement).disabled).toBe(false);
  });

  it('double submit: a row of the list is saved only once while the first request is in progress', () => {
    const pending = new Subject<unknown>();
    service.publishType.mockReturnValue(pending);
    const { component } = render();
    component.fundId = 1;
    component.openList();
    const rn = component.rows()![0];

    component.saveRow(rn);
    component.saveRow(rn);
    component.saveRow(component.rows()![1]);
    expect(service.publishType).toHaveBeenCalledTimes(1);

    pending.error({});
    expect(component.saving()).toBe(false);
    component.saveRow(rn);
    expect(service.publishType).toHaveBeenCalledTimes(2);
  });

  it('shows the message of the server when it rejects the request', () => {
    service.publishAll.mockReturnValue(throwError(() => ({ error: { message: 'Fondo no encontrado' } })));
    service.types.mockReturnValue(throwError(() => ({})));
    const { component } = render();
    component.fundId = 9;
    component.onPriceInput('1000');
    component.save();
    expect(component.error()).toBe('Fondo no encontrado');

    component.openList();
    expect(component.error()).toBe('No se pudo publicar el anuncio.');

    component.onPriceInput('abc');
    expect(component.priceError).not.toBeNull();
    component.save();
    expect(service.publishAll).toHaveBeenCalledTimes(1);
  });

  // 3-dic: "Aplicar a todos" por columna, Guardar todos solo con lo que cambio, y sin cambios no se publica.
  function openRows() {
    const r = render();
    r.component.fundId = 1;
    r.component.openList();
    r.fixture.detectChanges();
    return r;
  }

  const rowValues = (el: HTMLElement) =>
    Array.from(el.querySelectorAll('[data-testid="types"] tbody tr')).map((tr) => Array.from(tr.querySelectorAll('input')).map((i) => i.value));

  it('Aplicar todos: fills that column only in the rows that already have a price; each row is still editable', () => {
    const { fixture, component, el } = openRows();
    const applyAll = el.querySelector('[data-testid="apply-all-defectiveUnitPrice"]') as HTMLInputElement;
    expect(applyAll.labels?.[0]?.textContent?.trim()).toBe('Aplicar todos: Precio Pasilla');

    applyAll.value = '7500';
    applyAll.dispatchEvent(new Event('input'));
    fixture.detectChanges();
    // ILLY no tiene anuncio (sin precio): no se llena; se llena a mano si hace falta.
    expect(rowValues(el).map((row) => row[2])).toEqual(['7.500', '0']);
    expect(rowValues(el).map((row) => row[1])).toEqual(['80.000', '0']); // las otras columnas no cambian

    const illyPasilla = el.querySelector('#type-pasilla-1') as HTMLInputElement;
    illyPasilla.value = '8000';
    illyPasilla.dispatchEvent(new Event('input'));
    fixture.detectChanges();
    expect(rowValues(el).map((row) => row[2])).toEqual(['7.500', '8.000']);
    expect(component.rows()!.map((row) => row.defectiveUnitPrice)).toEqual(['7.500', '8.000']);
  });

  it('Aplicar todos skips a row whose price is 0', () => {
    const { component } = openRows();
    component.rows.update((rows) => rows!.map((row) => (row.specialType === 'ILLY' ? { ...row, basePriceLoad: '0' } : row)));
    component.applyAll('specialSurcharge', '90000');
    expect(component.rows()!.map((row) => row.specialSurcharge)).toEqual(['90.000', '0']);
  });

  it('Guardar todos sends in one request only the types that changed', () => {
    const { component } = openRows();
    component.applyAll('defectiveUnitPrice', '6000'); // RN ya tenia 6.000: no cambia; ILLY no tiene precio
    component.onRowInput(component.rows()![1], 'basePriceLoad', '1600000');

    component.saveAll();

    expect(service.publishTypes).toHaveBeenCalledTimes(1);
    expect(service.publishTypes).toHaveBeenCalledWith([
      { fundId: 1, specialType: 'ILLY', basePriceLoad: 1600000, specialSurcharge: 0, defectiveUnitPrice: 0 },
    ]);
    expect(component.message()).toBe('Anuncio actualizado');
  });

  it('without changes Guardar todos sends nothing and says so', () => {
    const { component } = openRows();
    component.saveAll();
    expect(service.publishTypes).not.toHaveBeenCalled();
    expect(component.message()).toBe('No hubo cambios: no se publicó ningún anuncio.');
  });

  it('when the server publishes nothing (same values as the current one) it says so and does not close', () => {
    service.publishAll.mockReturnValue(of([]));
    service.publishType.mockReturnValue(of([]));
    const { component } = openRows();
    component.saveRow(component.rows()![0]);
    expect(component.message()).toBe('No hubo cambios: no se publicó ningún anuncio.');

    component.onPriceInput('1546900');
    component.save();
    expect(component.message()).toBe('No hubo cambios: no se publicó ningún anuncio.');
    vi.advanceTimersByTime(SUCCESS_MESSAGE_DURATION_MS);
    expect(navigation.goTo).not.toHaveBeenCalled();
  });

  it('double submit: Guardar todos sends once while saving and its button is disabled', () => {
    const pending = new Subject<unknown[]>();
    service.publishTypes.mockReturnValue(pending);
    const { fixture, component, el } = openRows();
    component.applyAll('specialSurcharge', '90000');

    component.saveAll();
    component.saveAll();
    fixture.detectChanges();
    expect(service.publishTypes).toHaveBeenCalledTimes(1);
    const saveAll = el.querySelector('[data-testid="save-all"] button') as HTMLButtonElement;
    expect(saveAll.disabled).toBe(true);

    pending.next([]);
    pending.complete();
    fixture.detectChanges();
    expect(saveAll.disabled).toBe(false);
  });

  it('typing in the middle of a price keeps the cursor next to the same digit, also in the list', () => {
    const { component } = render();
    const input = document.createElement('input');
    document.body.appendChild(input);
    input.value = '4.5690';
    input.setSelectionRange(4, 4);
    component.onPriceInput(input.value, input);
    expect(component.basePriceLoad).toBe('45.690');
    expect(input.selectionStart).toBe(4);

    const row = { specialType: 'RN', basePriceLoad: '', specialSurcharge: '', defectiveUnitPrice: '' } as Parameters<typeof component.onRowInput>[0];
    input.value = '1.2000';
    input.setSelectionRange(3, 3);
    component.onRowInput(row, 'specialSurcharge', input.value, input);
    expect(row.specialSurcharge).toBe('12.000');
    expect(input.selectionStart).toBe(2);
    input.remove();
  });
});
