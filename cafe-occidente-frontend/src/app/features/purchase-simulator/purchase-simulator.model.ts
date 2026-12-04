import { DryCoffeePurchaseCalculation } from '../../core/models/dry-coffee-purchase.model';
import { GreenCoffeePurchaseCalculation } from '../../core/models/green-coffee-purchase.model';
import { HuskPurchaseCalculation } from '../../core/models/husk-purchase.model';
import { SellerKind } from '../../shared/utils/purchase-simulation';

export type SimulationKind = 'DRY' | 'HUSK' | 'GREEN';
export type { SellerKind };

export interface PurchaseSimulatorContent {
  readonly banner: string;
  readonly kindLabel: string;
  readonly kinds: readonly { readonly value: SimulationKind; readonly label: string }[];
  readonly sellerKindLabel: string;
  readonly sellerKinds: readonly { readonly value: SellerKind; readonly label: string }[];
}

export interface PurchaseSimulationRequest {
  readonly kind: SimulationKind;
  readonly idNumber: string | null;
  readonly sellerKind: SellerKind | null;
  readonly dryCoffee: object | null;
  readonly husk: object | null;
  readonly greenCoffee: object | null;
}

export interface PurchaseSimulationResponse {
  readonly kind: SimulationKind;
  readonly sellerName: string;
  readonly dryCoffee: DryCoffeePurchaseCalculation | null;
  readonly husk: HuskPurchaseCalculation | null;
  readonly greenCoffee: GreenCoffeePurchaseCalculation | null;
}
