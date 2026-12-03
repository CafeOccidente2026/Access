import { signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { describe, expect, it } from 'vitest';

import dry from '../../../../../public/assets/data/purchase-form-dry.json';
import { PurchaseFormContent } from '../../../core/models';
import { PURCHASE_SIMULATION } from '../../utils/purchase-simulation';
import { PurchaseFormViewComponent } from './purchase-form-view';

describe('PurchaseFormViewComponent', () => {
  it('a complete payment sends the focus to Imprimir, so Enter prints (prueba del 9-nov, punto 8)', async () => {
    TestBed.configureTestingModule({ providers: [provideRouter([])] });
    const fixture = TestBed.createComponent(PurchaseFormViewComponent);
    document.body.appendChild(fixture.nativeElement);
    fixture.componentRef.setInput('content', {
      ...(dry as unknown as PurchaseFormContent),
      paymentNetToPay: 1000,
      reprintButtonLabel: 'Imprimir',
    });
    fixture.detectChanges();
    const host = fixture.nativeElement as HTMLElement;

    host.querySelector<HTMLInputElement>('[data-field-key="payCash"]')!
      .dispatchEvent(new KeyboardEvent('keydown', { key: 'Enter' }));
    await new Promise((resolve) => setTimeout(resolve));

    expect(document.activeElement?.textContent?.trim()).toBe('Imprimir');
    fixture.nativeElement.remove();
  });

  it('without payment panel (Compras a Futuro), the print button takes the focus when it appears', async () => {
    TestBed.configureTestingModule({ providers: [provideRouter([])] });
    const fixture = TestBed.createComponent(PurchaseFormViewComponent);
    document.body.appendChild(fixture.nativeElement);
    const base = { ...(dry as unknown as PurchaseFormContent), paymentPanel: undefined };
    fixture.componentRef.setInput('content', base);
    fixture.detectChanges();

    fixture.componentRef.setInput('content', { ...base, reprintButtonLabel: 'Imprimir Manifiesto' });
    fixture.detectChanges();
    await new Promise((resolve) => setTimeout(resolve));

    expect(document.activeElement?.textContent?.trim()).toBe('Imprimir Manifiesto');
    fixture.nativeElement.remove();
  });

  it('en el simulador de compra no muestra Imprimir', () => {
    TestBed.configureTestingModule({
      providers: [provideRouter([]), { provide: PURCHASE_SIMULATION, useValue: { sellerKind: signal(null) } }],
    });
    const fixture = TestBed.createComponent(PurchaseFormViewComponent);
    fixture.componentRef.setInput('content', { ...(dry as unknown as PurchaseFormContent), reprintButtonLabel: 'Imprimir' });
    fixture.detectChanges();

    expect((fixture.nativeElement as HTMLElement).querySelector('[data-print]')).toBeNull();
  });
});
