import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { Type, signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { defer, of } from 'rxjs';
import { beforeEach, describe, expect, it, vi } from 'vitest';

import { ContentService } from '../../core/services/content.service';
import { DryCoffeePurchaseService } from '../../core/services/dry-coffee-purchase.service';
import { GreenCoffeePurchaseService } from '../../core/services/green-coffee-purchase.service';
import { GrowerService } from '../../core/services/grower.service';
import { HuskPurchaseService } from '../../core/services/husk-purchase.service';
import { PurchaseFormContent } from '../../core/models';
import { SellerKind } from '../purchase-simulator/purchase-simulator.model';
import { PurchaseSimulatorService } from '../purchase-simulator/purchase-simulator.service';
import { DryCoffeeFormComponent } from './dry-coffee/dry-coffee-form';
import { GreenCoffeeFormComponent } from './green-coffee/green-coffee-form';
import { HuskFormComponent } from './husk/husk-form';
import { PURCHASE_SIMULATION } from '../../shared/utils/purchase-simulation';

/**
 * Simulador gemelo (pedido del área, 3-dic): las tres pantallas reales de compra con el modo simulación. No piden
 * consecutivo de factura, no guardan, no muestran Imprimir y calculan con /api/purchases/simulation.
 */
type SimulatedForm = {
  model: Record<string, string>;
  onFieldCommitted(key: string): void;
  payment: { set(value: unknown): void };
  viewContent(): PurchaseFormContent | null;
  print(): void;
  onClose(): void;
  pendingClose(): boolean;
};

const content = { windowTitle: 'Compra', theme: 'teal', topFields: [], identificationFields: [], messages: {} };
const calculation = { netKg: 1200, unitPrice: 12000, grossValue: 14400000, withholding: 0, netToPay: 14000000 };
const announcement = { fundId: 1, productCode: '011', announcementNumber: 'SDBU-5', announcementDate: '2026-12-03',
  basePriceLoad: 1113500, basePriceDryLoad: 1113500, pointPrice: 8908, defectiveUnitPrice: 0, healthyUnitPrice: 8908,
  bonus: 0, costs: 692, sample: null, sampleReady: true };
const grower = { id: 1, idNumber: '990514', firstName: 'VENDEDOR', secondName: '', lastName: 'PRUEBA', secondLastName: '',
  address: 'VEREDA', phone: '3000000001', growerType: 'S', active: true, deceased: false, withdrawn: false,
  transportCompany: null, vehiclePlate: null };

interface Case {
  readonly name: string;
  readonly kind: 'DRY' | 'HUSK' | 'GREEN';
  readonly component: Type<unknown>;
  readonly formKey: 'dryCoffee' | 'husk' | 'greenCoffee';
  readonly values: readonly [string, string][];
}

const CASES: readonly Case[] = [
  {
    name: 'Café seco', kind: 'DRY', component: DryCoffeeFormComponent, formKey: 'dryCoffee',
    values: [['fund', 'RP'], ['idPart1', ''], ['special', 'RN'], ['totalStoredWeight', '220'], ['totalHuskWeight', '20'],
      ['bags', '10'], ['grossKg', '1250'], ['tare', '50'], ['penalty', '0'], ['shrinkageDiscount', '0'], ['otherDiscounts', '0']],
  },
  {
    name: 'Pasilla', kind: 'HUSK', component: HuskFormComponent, formKey: 'husk',
    values: [['idPart1', ''], ['almondWeight', '200'], ['bags', '10'], ['grossKg', '1250'], ['tare', '50'],
      ['shrinkageDiscount', '0'], ['otherDiscounts', '0']],
  },
  {
    name: 'Café verde', kind: 'GREEN', component: GreenCoffeeFormComponent, formKey: 'greenCoffee',
    values: [['idPart1', ''], ['bags', '10'], ['grossKg', '1250'], ['tare', '50'], ['compKgPrice', '12000'],
      ['penalty', '0'], ['shrinkageDiscount', '0'], ['otherDiscounts', '0']],
  },
];

describe.each(CASES)('$name en modo simulación', ({ kind, component: type, formKey, values }) => {
  let purchase: Record<string, ReturnType<typeof vi.fn>>;
  let invoiceRequests: number;
  let simulate: ReturnType<typeof vi.fn>;
  let sellerKind: ReturnType<typeof signal<SellerKind | null>>;
  let form: SimulatedForm;

  beforeEach(() => {
    TestBed.resetTestingModule();
    localStorage.setItem('cafeoccidente.agencyName', 'Buesaco');
    invoiceRequests = 0;
    purchase = {
      funds: vi.fn(() => of([{ id: 1, code: 'RP', name: 'Resolución Propia' }])),
      // Cuenta las peticiones reales (suscripciones), no las veces que se arma el observable.
      nextInvoiceNumber: vi.fn(() => defer(() => (invoiceRequests++, of({ invoiceNumber: 100, prefix: 'SDBU', warning: null })))),
      announcementInfo: vi.fn(() => of(announcement)),
      specialInfo: vi.fn(() => of(announcement)),
      qualityPercentages: vi.fn(() => of({ wastePercentage: 12, defectivePercentage: 8, healthyStoredWeight: 200, healthyPercentage: 90 })),
      preview: vi.fn(() => of(calculation)),
      create: vi.fn(() => of({})),
    };
    simulate = vi.fn(() => of({ kind, sellerName: '', dryCoffee: calculation, husk: calculation, greenCoffee: calculation }));
    sellerKind = signal<SellerKind | null>('ASOCIADO');
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        { provide: ContentService, useValue: { loadJson: () => of(content) } },
        { provide: DryCoffeePurchaseService, useValue: purchase },
        { provide: HuskPurchaseService, useValue: purchase },
        { provide: GreenCoffeePurchaseService, useValue: purchase },
        { provide: GrowerService, useValue: { findByIdNumber: vi.fn(() => of(grower)), findProgram: vi.fn(() => of(null)) } },
        { provide: PurchaseSimulatorService, useValue: { simulate } },
        { provide: PURCHASE_SIMULATION, useValue: { sellerKind } },
      ],
    });
    form = TestBed.createComponent(type).componentInstance as SimulatedForm;
  });

  function fill(): void {
    for (const [key, value] of values) {
      form.model[key] = value;
      form.onFieldCommitted(key);
    }
    form.payment.set({ cashAmount: 1, checkAmount: 0, transferAmount: 0, cardAmount: 0, checkNumber: null });
  }

  it('no pide consecutivo de factura y deja vacíos Prefijo y No. Factura', () => {
    fill();
    expect(invoiceRequests).toBe(0);
    const fields = Object.values(form.viewContent()!).flat().filter((f) => (f as { key?: string })?.key);
    const value = (key: string) => (fields.find((f) => (f as { key: string }).key === key) as { value?: unknown } | undefined)?.value;
    expect(value('invoiceNumber') ?? '').toBe('');
    expect(value('invoicePrefix') ?? '').toBe('');
  });

  it('sin cédula calcula con /simulation y el tipo de vendedor, nunca con la vista previa ni el guardado', () => {
    fill();
    expect(simulate).toHaveBeenCalled();
    const request = simulate.mock.calls.at(-1)![0];
    expect(request).toMatchObject({ kind, idNumber: null, sellerKind: 'ASOCIADO' });
    expect(request[formKey]).toMatchObject({ grossKg: 1250 });
    expect(purchase['preview']).not.toHaveBeenCalled();
    expect(purchase['create']).not.toHaveBeenCalled();
    expect(form.viewContent()!.paymentNetToPay).toBe(calculation.netToPay);
  });

  it('con cédula manda la cédula y no el tipo de vendedor', () => {
    fill();
    form.model['idPart1'] = grower.idNumber;
    form.onFieldCommitted('tare');
    expect(simulate.mock.calls.at(-1)![0]).toMatchObject({ idNumber: grower.idNumber, sellerKind: null });
  });

  it('cambiar el tipo de vendedor vuelve a simular', () => {
    fill();
    const before = simulate.mock.calls.length;
    sellerKind.set('ASOCIACION');
    TestBed.tick();
    expect(simulate.mock.calls.length).toBe(before + 1);
    expect(simulate.mock.calls.at(-1)![0]).toMatchObject({ sellerKind: 'ASOCIACION' });
  });

  it('print() no guarda aunque todo esté lleno', () => {
    fill();
    form.print();
    expect(purchase['create']).not.toHaveBeenCalled();
  });

  it('cerrar no pregunta por datos sin guardar', () => {
    fill();
    form.onClose();
    expect(form.pendingClose()).toBe(false);
  });
});

describe.each(CASES)('$name en modo normal', ({ component: type, values }) => {
  it('sigue pidiendo el consecutivo y calculando con la vista previa', () => {
    TestBed.resetTestingModule();
    localStorage.setItem('cafeoccidente.agencyName', 'Buesaco');
    const purchase = {
      funds: vi.fn(() => of([{ id: 1, code: 'RP', name: 'Resolución Propia' }])),
      nextInvoiceNumber: vi.fn(() => of({ invoiceNumber: 100, prefix: 'SDBU', warning: null })),
      announcementInfo: vi.fn(() => of(announcement)),
      specialInfo: vi.fn(() => of(announcement)),
      qualityPercentages: vi.fn(() => of({ wastePercentage: 12, defectivePercentage: 8, healthyStoredWeight: 200, healthyPercentage: 90 })),
      preview: vi.fn(() => of(calculation)),
      create: vi.fn(() => of({})),
    };
    const simulate = vi.fn();
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        { provide: ContentService, useValue: { loadJson: () => of(content) } },
        { provide: DryCoffeePurchaseService, useValue: purchase },
        { provide: HuskPurchaseService, useValue: purchase },
        { provide: GreenCoffeePurchaseService, useValue: purchase },
        { provide: GrowerService, useValue: { findByIdNumber: vi.fn(() => of(grower)), findProgram: vi.fn(() => of(null)) } },
        { provide: PurchaseSimulatorService, useValue: { simulate } },
      ],
    });
    const form = TestBed.createComponent(type).componentInstance as SimulatedForm;
    for (const [key, value] of values) {
      form.model[key] = key === 'idPart1' ? grower.idNumber : value;
      form.onFieldCommitted(key);
    }
    form.payment.set({ cashAmount: 1, checkAmount: 0, transferAmount: 0, cardAmount: 0, checkNumber: null });
    expect(purchase.nextInvoiceNumber).toHaveBeenCalled();
    expect(purchase.preview).toHaveBeenCalled();
    expect(simulate).not.toHaveBeenCalled();
    expect(form.viewContent()!.reprintButtonLabel).toBe('Imprimir');
  });
});
