import { InjectionToken, Signal, effect, untracked } from '@angular/core';
import { Observable, map } from 'rxjs';

import { PurchaseSimulationResponse, SellerKind, SimulationKind } from '../purchase-simulator/purchase-simulator.model';
import { PurchaseSimulatorService } from '../purchase-simulator/purchase-simulator.service';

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

/** Los requeridos de la pantalla, sin los del vendedor cuando se simula. */
export function requiredKeys(simulation: PurchaseSimulation | null, required: readonly string[]): readonly string[] {
  return simulation ? required.filter((k) => !SELLER_KEYS.includes(k)) : required;
}

const FORM_KEY = { DRY: 'dryCoffee', HUSK: 'husk', GREEN: 'greenCoffee' } as const;

/** El mismo cálculo de la vista previa, pedido a /api/purchases/simulation. */
export function simulate<K extends SimulationKind>(
  service: PurchaseSimulatorService,
  simulation: PurchaseSimulation,
  kind: K,
  idNumber: string | undefined,
  form: object,
): Observable<NonNullable<PurchaseSimulationResponse[(typeof FORM_KEY)[K]]>> {
  const id = (idNumber ?? '').trim() || null;
  return service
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

/**
 * Sin cédula, el Tipo (S/C) sale del tipo de vendedor elegido arriba, y al cambiarlo se vuelve a simular. Se llama
 * en el constructor de la pantalla.
 */
export function followSellerKind(simulation: PurchaseSimulation | null, model: () => Record<string, string>, recalculate: () => void): void {
  if (!simulation) {
    return;
  }
  effect(() => {
    const kind = simulation.sellerKind();
    untracked(() => {
      const current = model();
      if ((current['idPart1'] ?? '').trim() === '' && kind) {
        current['idType'] = kind === 'ASOCIADO' ? 'S' : 'C';
      }
      recalculate();
    });
  });
}
