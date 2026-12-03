import { InjectionToken, Signal, effect, inject, untracked } from '@angular/core';
import { Observable, map } from 'rxjs';

import { PurchaseSimulationResponse, SellerKind, SimulationKind } from '../purchase-simulator/purchase-simulator.model';
import { PurchaseSimulatorService } from '../purchase-simulator/purchase-simulator.service';
import { UnsavedCloseForm } from './unsaved-close';

/**
 * Modo simulación de las pantallas de compra (pedido del área, 3-dic). Lo provee el Simulador de compra; en las
 * pantallas reales vale null. Es un token y no un input porque la pantalla pide el consecutivo en su constructor,
 * antes de que lleguen los inputs.
 */
export interface PurchaseSimulation {
  /** Tipo de vendedor elegido arriba; se usa cuando no se escribe cédula. */
  readonly sellerKind: Signal<SellerKind | null>;
}

export const PURCHASE_SIMULATION = new InjectionToken<PurchaseSimulation | null>('PURCHASE_SIMULATION', {
  factory: () => null,
});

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

  /** Vista previa del cálculo de la pantalla; en la simulación también se repite al cambiar el tipo de vendedor. */
  protected abstract recalculate(): void;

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

  /** Los requeridos de la pantalla, sin los del vendedor cuando se simula. */
  protected required(required: readonly string[]): readonly string[] {
    return this.simulation ? required.filter((k) => !SELLER_KEYS.includes(k)) : required;
  }

  /** Un campo confirmado bloquea y avanza; Cédula solo al encontrar el vendedor, o en blanco si se simula. */
  protected advances(key: string, value: string): boolean {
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
