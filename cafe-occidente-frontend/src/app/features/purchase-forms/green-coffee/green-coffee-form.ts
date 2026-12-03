import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, Component, ElementRef, HostListener, computed, effect, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { Observable, map } from 'rxjs';

import { FormFieldDefinition, PurchaseFormContent, PurchasePayment } from '../../../core/models';
import {
  GreenAnnouncementInfo,
  GreenCoffeePurchaseCalculation,
  GreenCoffeePurchaseRequest,
  GreenNextInvoiceNumber,
} from '../../../core/models/green-coffee-purchase.model';
import { AuthService } from '../../../core/services/auth.service';
import { ContentService } from '../../../core/services/content.service';
import { GreenCoffeePurchaseService } from '../../../core/services/green-coffee-purchase.service';
import { GrowerService } from '../../../core/services/grower.service';
import { ConfirmDialogComponent, PurchaseFormViewComponent } from '../../../shared/ui';
import { announcementDisplay, parseDisplayNumber, stripAnnouncementPrefix } from '../../../shared/utils/number-format';
import { buildGreenCoffeeInvoiceDocDefinition } from './green-coffee-invoice';
import { hasRequired, saveAndPrint } from '../purchase-print';
import { settlementRows } from '../settlement';
import { lookupSeller } from '../seller-lookup';
import { advanceFocus, focusField } from '../form-focus';
import { fieldRows, purchaseFieldMap } from '../field-state';
import { askCellphoneOr } from '../seller-cellphone';
import { PurchaseMessages, UnsavedCloseForm } from '../unsaved-close';
import { WeightMessages } from '../weight-check';
import { serverError } from '../../../shared/utils/server-error';
import { reserveInvoice } from '../invoice-reservation';
import { FEDERATION_KEYS, loadFederation } from '../federation';
import { localToday } from '../../../shared/utils/local-date';
import { PurchaseSimulatorService } from '../../purchase-simulator/purchase-simulator.service';
import { PURCHASE_SIMULATION, followSellerKind, requiredKeys, simulate } from '../simulation-mode';

/** Valores digitados, indexados por la `key` del campo en purchase-form-green.json. */
type FormModel = Record<string, string>;

interface GreenCoffeeMessages extends PurchaseMessages, WeightMessages {
  readonly cooperativeDiscountLabel?: string;
  readonly noAnnouncement: string;
  readonly deceasedBlocked: string;
  readonly sampleMissing: string;
}

type GreenCoffeeContent = PurchaseFormContent & { readonly messages: GreenCoffeeMessages };

/**
 * Especial ("CV") y Fondo ("RP") son fijos en VERDES (sin AfterUpdate/combo real - ver
 * Form_VERDES.bas y VERDES.txt), a diferencia de Cafe Seco. El bloque Informacion Federacion sale de
 * NESS (C3) y es de solo lectura.
 */
const EDITABLE: string[] = [
  'idPart1', 'firstName', 'lastName', 'idType', 'address', 'cellphone',
  'bags', 'grossKg', 'tare', 'compKgPrice', 'penalty', 'shrinkageDiscount', 'otherDiscounts',
];

/** Requeridos para habilitar "Imprimir" (penalty/descuentos pueden quedar en blanco = 0). */
// El servidor no calcula sin el celular del vendedor (prueba del 10-nov): sin el no se pide el calculo.
const REQUIRED: string[] = ['idPart1', 'cellphone', 'bags', 'grossKg', 'tare', 'compKgPrice'];

/** Si se confirman en blanco quedan en 0 (no bloquean, pero tampoco se ven vacios). */
const ZERO_IF_EMPTY: string[] = ['penalty', 'shrinkageDiscount', 'otherDiscounts'];

const READONLY: string[] = [
  'agency', 'date', 'announcement', 'announcementDate', 'productCode', 'fund', 'invoicePrefix',
  'invoiceNumber', 'basePriceLoad', 'special', 'healthyStoredPrice', 'defectStoredPrice',
  'bonus', 'costs', 'greenKg', 'netKg', 'kgPrice', 'withholding', 'grossValue', 'contribution', 'netToPay',
  // C3: el bloque Informacion Federacion lo llena NESS (lookupProgram).
  ...FEDERATION_KEYS,
  // HU-23 CA-2: muestra fija del Registro de Control.
  'totalStoredWeight', 'wastePercentage', 'totalHuskWeight', 'huskPercentage', 'healthyStoredWeight', 'factor',
];

/** Orden en que el foco salta de un campo al siguiente que le toca llenar al usuario. */
const FOCUS_ORDER: string[] = [
  'idPart1', 'bags', 'grossKg', 'tare', 'compKgPrice', 'penalty', 'shrinkageDiscount', 'otherDiscounts', 'payCash',
];

const num = parseDisplayNumber;

/**
 * Compras Cafe Verde (VERDES). Mismo patron que Compras Cafe Seco (dry-coffee-form): agencia fija
 * por sesion, factura/anuncio/Cod_Prod se resuelven al iniciar (Especial/Fondo fijos - ver arriba),
 * busqueda de caficultor, bloqueo secuencial, Escape para reiniciar, guardado solo al imprimir.
 * La cascada de calculo corre en el servidor (GreenCoffeePurchaseCalculator).
 */
@Component({
  selector: 'app-green-coffee-form',
  standalone: true,
  imports: [CommonModule, PurchaseFormViewComponent, ConfirmDialogComponent],
  templateUrl: '../purchase-form.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class GreenCoffeeFormComponent extends UnsavedCloseForm {
  private readonly content = inject(ContentService);
  private readonly service = inject(GreenCoffeePurchaseService);
  private readonly growerService = inject(GrowerService);
  private readonly authService = inject(AuthService);
  private readonly elementRef = inject(ElementRef);
  /** Simulador de compra: sin consecutivo, sin guardar ni imprimir; null en la compra real. */
  private readonly simulation = inject(PURCHASE_SIMULATION);
  private readonly simulator = inject(PurchaseSimulatorService);

  private readonly base = toSignal(this.content.loadJson<GreenCoffeeContent>('purchase-form-green'));
  readonly messages = computed<GreenCoffeeMessages | undefined>(() => this.base()?.messages);
  readonly announcementInfo = signal<GreenAnnouncementInfo | null>(null);
  /** true mientras se guarda: un segundo Imprimir no vuelve a enviar (una sola factura). */
  readonly saving = signal(false);
  readonly invoiceReservation = signal<GreenNextInvoiceNumber | null>(null);
  readonly calc = signal<GreenCoffeePurchaseCalculation | null>(null);
  /** FORMAS DE PAGO cuadrado (cascada FPef/FPch/FPtx/FPdat); null mientras no cuadra. */
  readonly payment = signal<PurchasePayment | null>(null);
  readonly errorMessage = signal<string | null>(null);
  readonly blockedByDeceased = signal(false);
  /** Q23: el Registro de Control no tiene los pesos de verde; la pantalla no deja digitar. */
  readonly sampleMissing = signal(false);
  readonly savedNoticeOpen = signal(false);
  private readonly tick = signal(0);

  override model: FormModel = {};
  readonly locked = new Set<string>();
  private readonly today = localToday();
  readonly fieldCache = new Map<string, FormFieldDefinition>();


  readonly viewContent = computed<PurchaseFormContent | null>(() => {
    const base = this.base();
    this.tick();
    if (!base) {
      return null;
    }
    return this.buildContent(base);
  });

  constructor() {
    super();
    this.prefillAgency();
    this.reserveInvoiceNumber();
    this.loadAnnouncementInfo();
    followSellerKind(this.simulation, () => this.model, () => this.recalculate());
    // Foco en el primer campo apenas carga el contenido - ver mismo fix en dry-coffee-form.ts.
    effect(() => {
      if (this.base()) {
        this.focusField(FOCUS_ORDER[0]);
      }
    });
  }

  private prefillAgency(): void {
    const agencyName = this.authService.agencyName();
    if (agencyName) {
      this.model['agency'] = agencyName;
      this.locked.add('agency');
    }
  }

  onFieldValueChange(event: { key: string; value: string | number }): void {
    this.model[event.key] = String(event.value);
  }

  onFieldCommitted(key: string): void {
    if (this.sampleMissing() || !EDITABLE.includes(key)) {
      return;
    }
    const value = (this.model[key] ?? '').trim();
    if (value === '' && this.simulation && key === 'idPart1') {
      this.skipSeller();
      return;
    }
    if (value === '' && requiredKeys(this.simulation, REQUIRED).includes(key)) {
      return;
    }
    if (value === '' && ZERO_IF_EMPTY.includes(key)) {
      this.model[key] = '0';
    }
    if (key !== 'idPart1') {
      this.locked.add(key);
    }
    this.runSideEffects(key);
    this.tick.update((n) => n + 1);
    if (key !== 'idPart1') {
      this.advanceFocus(key);
    }
  }



  private runSideEffects(key: string): void {
    if (this.rejectedWeight(key, this.locked, this.messages())) {
      return;
    }
    switch (key) {
      case 'idPart1':
        this.lookupGrower();
        break;
      case 'cellphone':
      case 'grossKg':
      case 'tare':
      case 'compKgPrice':
      case 'penalty':
      case 'shrinkageDiscount':
      case 'otherDiscounts':
        this.recalculate();
        break;
    }
  }

  /** "Para asignar # factura verdes": siguiente factura propia de VERDES. */
  private reserveInvoiceNumber(): void {
    if (this.simulation) {
      return;
    }
    reserveInvoice(this, this.service.nextInvoiceNumber(), () => this.tick.update((n) => n + 1));
  }

  /** "Asignar numero anuncio verdes": Cod Prod + anuncio vigente (Especial "CV" / Fondo "RP" fijos). */
  private loadAnnouncementInfo(): void {
    this.service.announcementInfo().subscribe({
      next: (info) => {
        // HU-23 CA-2 / Q23: sin los pesos de verde no hay cálculo ni factura (sin info no hay preview
        // ni Imprimir); se avisa apenas abre la pantalla.
        this.announcementInfo.set(info.sampleReady ? info : null);
        this.rememberPrice();
        this.sampleMissing.set(!info.sampleReady);
        if (!info.sampleReady) {
          this.errorMessage.set(this.messages()?.sampleMissing ?? null);
        }
        this.tick.update((n) => n + 1);
      },
      error: (err) => {
        this.announcementInfo.set(null);
        this.errorMessage.set(serverError(err, this.messages()?.noAnnouncement));
        this.tick.update((n) => n + 1);
      },
    });
  }

  /** Cedula_AfterUpdate: busca el caficultor; bloquea el formulario si esta fallecido. */
  private lookupGrower(): void {
    lookupSeller(this, this.growerService, this.locked, () => this.tick.update((n) => n + 1), () => {
      this.lookupProgram();
      if (this.simulation) {
        this.advanceFocus('idPart1');
        return;
      }
      askCellphoneOr(this.elementRef.nativeElement, this, () => this.advanceFocus('idPart1'));
    });
  }

  /** C3: el bloque Informacion Federacion sale de NESS (especial CV); sin NESS queda vacio. */
  private lookupProgram(): void {
    loadFederation(this.growerService, this.model['idPart1'], 'CV', this.model, () => this.tick.update((n) => n + 1));
  }

  /** Destare_LostFocus / Castigo_lostFocus / Descuento_Fro_LostFocus / OtrosDescuentos: recalcula la cascada. */
  private recalculate(): void {
    const request = this.buildRequest();
    if (!request) {
      return;
    }
    const calculation$ = this.simulation
      ? simulate(this.simulator, this.simulation, 'GREEN', this.model['idPart1'], request)
      : this.service.preview(request);
    calculation$.subscribe({
      next: (c) => {
        this.calc.set(c);
        this.tick.update((n) => n + 1);
      },
      error: (err) => {
        this.calc.set(null);
        this.errorMessage.set(serverError(err, this.messages()?.saveError));
        this.tick.update((n) => n + 1);
      },
    });
  }

  private buildRequest(): GreenCoffeePurchaseRequest | null {
    const info = this.announcementInfo();
    const invoiceNumber = this.invoiceReservation()?.invoiceNumber;
    if ((!invoiceNumber && !this.simulation) || !info || !hasRequired(this.model, requiredKeys(this.simulation, REQUIRED))) {
      return null;
    }
    return {
      fundId: info.fundId,
      idNumber: this.model['idPart1'],
      address: this.model['address'] ?? '',
      cellphone: this.model['cellphone'] ?? '',
      bagsCount: num(this.model['bags']),
      grossKg: num(this.model['grossKg']),
      tareKg: num(this.model['tare']),
      penalty: num(this.model['penalty']),
      compKgPrice: num(this.model['compKgPrice']),
      shrinkageDiscount: num(this.model['shrinkageDiscount']),
      otherDiscounts: num(this.model['otherDiscounts']),
      payment: this.payment(),
      startedAnnouncementNumber: Number(stripAnnouncementPrefix(info.announcementNumber)),
    };
  }

  /** Hallazgo #6: el anuncio vigente ahora de este café. */
  protected override currentAnnouncement(): Observable<string> | null {
    return this.announcementNumber(this.announcementInfo() ? this.service.announcementInfo() : null);
  }

  print(): void {
    if (!this.canPrint()) {
      return;
    }
    const request = this.buildRequest();
    if (!request) {
      return;
    }
    saveAndPrint(this, {
      name: 'Cafe Verde',
      save: () => this.service.create(request),
      invoice: buildGreenCoffeeInvoiceDocDefinition,
      messages: () => this.messages(),
      refresh: () => this.tick.update((n) => n + 1),
    });
  }

  dismissError(): void {
    this.refocusRetry((k) => this.focusField(k));
    const wasBlocked = this.blockedByDeceased();
    this.errorMessage.set(null);
    this.blockedByDeceased.set(false);
    if (wasBlocked) {
      this.reset();
    }
  }

  @HostListener('document:keydown.escape')
  reset(): void {
    this.payment.set(null);
    this.model = {};
    this.locked.clear();
    this.invoiceReservation.set(null);
    this.calc.set(null);
    this.errorMessage.set(null);
    this.blockedByDeceased.set(false);
    this.savedNoticeOpen.set(false);
    this.fieldCache.clear();
    this.prefillAgency();
    this.reserveInvoiceNumber();
    this.loadAnnouncementInfo();
    this.tick.update((n) => n + 1);
    this.focusField(FOCUS_ORDER[0]);
  }

  /** Simulación sin cédula: Cédula queda en blanco y se sigue con el primer dato de la compra. */
  private skipSeller(): void {
    this.locked.add('idPart1');
    this.tick.update((n) => n + 1);
    this.advanceFocus('idPart1');
  }

  protected override hasUnsavedInput(): boolean {
    return !this.simulation && EDITABLE.some((k) => (this.model[k] ?? '').trim() !== '');
  }


  private canPrint(): boolean {
    return (
      !this.simulation &&
      !!this.payment() &&
      !!this.announcementInfo() &&
      !!this.invoiceReservation() &&
      !!this.calc() &&
      this.locked.has('otherDiscounts') &&
      REQUIRED.every((k) => (this.model[k] ?? '').trim() !== '')
    );
  }

  private buildContent(base: GreenCoffeeContent): PurchaseFormContent {
    const bmap = purchaseFieldMap(base);

    const info = this.announcementInfo();
    const inv = this.invoiceReservation();
    const c = this.calc();

    const computedValues: Record<string, string | number> = {
      agency: this.authService.agencyName() ?? '',
      date: this.today,
      announcement: announcementDisplay(info?.announcementNumber),
      announcementDate: info?.announcementDate ?? '',
      productCode: info?.productCode ?? '',
      fund: 'RP',
      invoicePrefix: inv?.prefix ?? '',
      invoiceNumber: inv?.invoiceNumber ?? '',
      basePriceLoad: c ? c.basePriceLoad : (info?.basePriceLoad ?? ''),
      special: 'CV',
      healthyStoredPrice: info?.healthyUnitPrice ?? '',
      defectStoredPrice: info?.defectiveUnitPrice ?? '',
      bonus: info?.bonus ?? '',
      costs: info?.costs ?? '',
      totalStoredWeight: info?.sample?.totalStoredWeight ?? '',
      wastePercentage: info?.sample?.wastePercentage ?? '',
      totalHuskWeight: info?.sample?.huskWeight ?? '',
      huskPercentage: info?.sample?.huskPercentage ?? '',
      healthyStoredWeight: info?.sample?.healthyStoredWeight ?? '',
      factor: info?.sample?.factor ?? '',
      greenKg: c ? c.greenKg : '',
      netKg: c ? c.netKg : '',
    };

    const { field, row } = fieldRows(bmap, READONLY, FOCUS_ORDER, this, computedValues, c);

    return {
      ...base,
      topFields: row(base.topFields)!,
      identificationFields: row(base.identificationFields)!,
      federationFields: row(base.federationFields),
      contactFields: row(base.contactFields),
      qualityFields: row(base.qualityFields),
      weightFields: row(base.weightFields),
      netWeightFields: row(base.netWeightFields),
      priceFields: row(base.priceFields),
      ...settlementRows(base, field),
      discountField: base.discountField ? field(base.discountField.key) : undefined,
      paymentNetToPay: this.calc()?.netToPay ?? null,
      reprintButtonLabel: this.canPrint() ? 'Imprimir' : undefined,
    };
  }

  /** Salto de foco del formulario (form-focus): mismo orden de siempre. */
  private readonly focusField = (key: string) => focusField(this.elementRef.nativeElement, key);
  private readonly advanceFocus = (afterKey: string) => advanceFocus(this.elementRef.nativeElement, FOCUS_ORDER, afterKey);
}
