import { InjectionToken, Signal } from '@angular/core';

/** Tipo de vendedor del simulador cuando no se escribe cédula: lo que en TERCEROS deciden el tipo (S/C) y la asociación. */
export type SellerKind = 'ASOCIADO' | 'NO_ASOCIADO' | 'ASOCIACION';

/**
 * Modo simulación de las pantallas de compra (pedido del área, 3-dic). Lo provee el Simulador de compra a la pantalla
 * de compra que muestra y a todo lo que lleva dentro; en las compras reales vale null. Es un token y no un input porque
 * la pantalla pide el consecutivo en su constructor, antes de que lleguen los inputs.
 */
export interface PurchaseSimulation {
  /** Tipo de vendedor elegido arriba; se usa cuando no se escribe cédula. */
  readonly sellerKind: Signal<SellerKind | null>;
}

export const PURCHASE_SIMULATION = new InjectionToken<PurchaseSimulation | null>('PURCHASE_SIMULATION', {
  factory: () => null,
});
