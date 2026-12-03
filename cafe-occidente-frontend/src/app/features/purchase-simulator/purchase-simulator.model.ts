export type SimulationKind = 'DRY' | 'HUSK' | 'GREEN';
export type SellerKind = 'ASOCIADO' | 'NO_ASOCIADO' | 'ASOCIACION';

export interface SimulatorField {
  readonly key: string;
  readonly label: string;
}

export interface SimulatorResultField {
  readonly key: string;
  readonly label: string;
  readonly decimals: 'currency' | 'count';
}

export interface PurchaseSimulatorContent {
  readonly windowTitle: string;
  readonly banner: string;
  readonly kindLabel: string;
  readonly kinds: readonly { readonly value: SimulationKind; readonly label: string }[];
  readonly fundLabel: string;
  readonly specialLabel: string;
  readonly specials: readonly string[];
  readonly idNumberLabel: string;
  readonly idNumberHint: string;
  readonly sellerKindLabel: string;
  readonly sellerKinds: readonly { readonly value: SellerKind; readonly label: string }[];
  readonly fields: Readonly<Record<SimulationKind, readonly SimulatorField[]>>;
  readonly simulateLabel: string;
  readonly resultTitle: string;
  readonly sellerLabel: string;
  readonly results: readonly SimulatorResultField[];
  readonly errorMessage: string;
}

export interface PurchaseSimulationRequest {
  readonly kind: SimulationKind;
  readonly idNumber: string | null;
  readonly sellerKind: SellerKind | null;
  readonly dryCoffee: Record<string, unknown> | null;
  readonly husk: Record<string, unknown> | null;
  readonly greenCoffee: Record<string, unknown> | null;
}

export interface PurchaseSimulationResponse {
  readonly kind: SimulationKind;
  readonly sellerName: string;
  readonly dryCoffee: Record<string, number> | null;
  readonly husk: Record<string, number> | null;
  readonly greenCoffee: Record<string, number> | null;
}
