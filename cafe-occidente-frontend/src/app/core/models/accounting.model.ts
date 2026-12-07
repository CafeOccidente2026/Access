/** RF-29 Contabilizado: reporte por punto y fondo (Vr. Inventario de las compras validas). */
export interface AccountingSummaryRow {
  readonly agencyId: number;
  readonly agencyName: string;
  readonly fundCode: string;
  readonly accountedCount: number;
  readonly accountedValue: number;
  readonly pendingCount: number;
  readonly pendingValue: number;
}

/** Un contabilizado generado; su .zip se vuelve a bajar con su id. */
export interface AccountingBatch {
  readonly id: number;
  readonly createdAt: string;
  readonly createdBy: string;
  readonly purchases: number;
  readonly planoLines: number;
  readonly dsLines: number;
}

/** Lo que dejo Generar; warning: agencias sin codigos contables que quedaron por contabilizar (null si no hubo). */
export interface AccountingGenerateResult {
  readonly batch: AccountingBatch;
  readonly warning: string | null;
}

/** Una linea de ArchPlano o ArchPlanoDS para un tipo de compra (RP, LF o CV). */
export interface AccountingAccount {
  readonly id: number;
  readonly file: string;
  readonly type: string;
  readonly sequence: number;
  readonly concept: string;
  readonly description: string;
  readonly account: string;
  readonly debitCredit: string;
  readonly paymentForm: string;
  readonly idNumberSource: string;
  readonly costCenterSource: string;
  readonly withProduct: boolean;
}

export type AccountingAccountRequest = Pick<AccountingAccount, 'concept' | 'description' | 'account' | 'debitCredit' | 'paymentForm'>;

/** Codigos contables de una agencia; complete = se puede contabilizar. */
export interface AgencyAccountingCode {
  readonly agencyId: number;
  readonly agencyName: string;
  readonly fileAgencyName: string | null;
  readonly costCenter: number | null;
  readonly subCostCenter: number | null;
  readonly sellerCode: number | null;
  readonly cityCode: number | null;
  readonly warehouseCode: number | null;
  readonly voucherType: string | null;
  readonly voucherCode: number | null;
  readonly supportVoucherCode: number | null;
  readonly sequenceSixAccount: string | null;
  readonly sequenceSixDescription: string | null;
  readonly complete: boolean;
}

export type AgencyAccountingCodeRequest = Omit<AgencyAccountingCode, 'agencyId' | 'agencyName' | 'complete'>;
