import { ElementRef, effect, inject, signal, untracked } from '@angular/core';
import { Observable, map } from 'rxjs';

import { PURCHASE_SIMULATION } from '../../shared/utils/purchase-simulation';
import { PurchaseSimulationResponse, SimulationKind } from '../purchase-simulator/purchase-simulator.model';
import { PurchaseSimulatorService } from '../purchase-simulator/purchase-simulator.service';
import { advanceFocus } from './form-focus';
import { UnsavedCloseForm } from './unsaved-close';

export type { PurchaseMessages } from './unsaved-close';

/** Las listas de campos de una pantalla de compra. */
export interface PurchaseFields {
  /** Los que digita el usuario. */
  readonly editable: readonly string[];
  /** Los requeridos para calcular e imprimir. */
  readonly required: readonly string[];
  /** Los que, confirmados en blanco, quedan en 0. */
  readonly zeroIfEmpty: readonly string[];
  /** El orden en que el foco salta de un campo al siguiente. */
  readonly focusOrder: readonly string[];
}

/** Lo del vendedor: en la simulación es opcional (el servidor usa la cédula o el tipo de vendedor). */
const SELLER_KEYS = ['idPart1', 'firstName', 'lastName', 'idType', 'address', 'cellphone'];

const FORM_KEY = { DRY: 'dryCoffee', HUSK: 'husk', GREEN: 'greenCoffee' } as const;

type Calculation<K extends SimulationKind> = NonNullable<PurchaseSimulationResponse[(typeof FORM_KEY)[K]]>;

/**
 * Café seco, pasilla y café verde: la misma pantalla sirve para comprar y para simular. Con el modo simulación no
 * hay consecutivo, ni guardado, ni Imprimir, el vendedor es opcional y el cálculo sale de /api/purchases/simulation.
 */
export abstract class SimulatableForm extends UnsavedCloseForm {
  /** null en la compra real. */
  readonly simulation = inject(PURCHASE_SIMULATION);
  private readonly simulator = inject(PurchaseSimulatorService);
  private readonly host = inject(ElementRef);
  /** Los campos ya confirmados: quedan de solo lectura. */
  readonly locked = new Set<string>();
  /** Se incrementa cuando hay que reconstruir el contenido (confirmar un campo, respuesta del servidor, reinicio). */
  protected readonly tick = signal(0);

  /** Vista previa del cálculo de la pantalla; en la simulación también se repite al cambiar el tipo de vendedor. */
  protected abstract recalculate(): void;
  /** Lo que dispara confirmar un campo (buscar el vendedor, pedir el anuncio, recalcular...). */
  protected abstract runSideEffects(key: string): void;
  /** Las listas de campos de la pantalla. */
  protected abstract readonly fields: PurchaseFields;

  constructor() {
    super();
    const simulation = this.simulation;
    if (simulation) {
      effect(() => {
        const kind = simulation.sellerKind();
        untracked(() => {
          // Sin cédula, el Tipo (S/C) sale del tipo de vendedor elegido arriba.
          if ((this.model['idPart1'] ?? '').trim() === '' && kind) {
            this.model['idType'] = kind === 'ASOCIADO' ? 'S' : 'C';
          }
          this.recalculate();
        });
      });
    }
  }

  /** Lleva el foco al siguiente campo que toca llenar. */
  protected readonly advanceFocus = (afterKey: string) => advanceFocus(this.host.nativeElement, this.fields.focusOrder, afterKey);

  /** Café verde: sin la muestra lista no se digita nada. */
  protected acceptsInput(): boolean {
    return true;
  }

  /**
   * Confirmar un campo (Enter o salir de él): un requerido vacío no avanza; un descuento vacío queda en 0. El campo
   * se bloquea y el foco sigue. Cédula solo se bloquea cuando se encuentra el vendedor (hasta entonces se puede
   * corregir), salvo en la simulación, donde en blanco se salta.
   */
  onFieldCommitted(key: string): void {
    if (!this.acceptsInput() || !this.fields.editable.includes(key)) {
      return;
    }
    const value = (this.model[key] ?? '').trim();
    if (value === '' && this.required(this.fields.required).includes(key)) {
      return;
    }
    if (value === '' && this.fields.zeroIfEmpty.includes(key)) {
      this.model[key] = '0';
    }
    const advances = this.advances(key, value);
    if (advances) {
      this.locked.add(key);
    }
    this.runSideEffects(key);
    this.tick.update((n) => n + 1);
    if (advances) {
      this.advanceFocus(key);
    }
  }

  /** Los requeridos de la pantalla, sin los del vendedor cuando se simula. */
  protected required(required: readonly string[]): readonly string[] {
    return this.simulation ? required.filter((k) => !SELLER_KEYS.includes(k)) : required;
  }

  /** Un campo confirmado bloquea y avanza; Cédula solo al encontrar el vendedor, o en blanco si se simula. */
  private advances(key: string, value: string): boolean {
    return key !== 'idPart1' || (!!this.simulation && value === '');
  }

  /** Hay número de factura, o no hace falta porque se simula. */
  protected hasInvoice(invoiceNumber: number | undefined): boolean {
    return !!invoiceNumber || !!this.simulation;
  }

  /** El cálculo: la vista previa de la compra real, o el mismo cálculo pedido a /api/purchases/simulation. */
  protected calculate<K extends SimulationKind>(kind: K, form: object, preview: () => Observable<Calculation<K>>): Observable<Calculation<K>> {
    const simulation = this.simulation;
    if (!simulation) {
      return preview();
    }
    const id = (this.model['idPart1'] ?? '').trim() || null;
    return this.simulator
      .simulate({
        kind,
        idNumber: id,
        sellerKind: id ? null : simulation.sellerKind(),
        dryCoffee: kind === 'DRY' ? form : null,
        husk: kind === 'HUSK' ? form : null,
        greenCoffee: kind === 'GREEN' ? form : null,
      })
      .pipe(map((response) => response[FORM_KEY[kind]]!));
  }

  /** En la simulación no hay nada que perder: la X y el menú cierran sin preguntar. */
  override onClose(): void {
    if (this.simulation) {
      this.location.back();
      return;
    }
    super.onClose();
  }

  override canDeactivate(): boolean | Promise<boolean> {
    return !!this.simulation || super.canDeactivate();
  }
}
