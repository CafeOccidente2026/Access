/**
 * Una compra en los reportes de Compras (PurchaseReportRow del backend): seco, verde y pasilla. Lo que
 * no aplica viene en null: greenKg solo en verde; factor es la columna Porc (Factor, o % de almendra
 * en pasilla). Una anulada trae sus valores en 0 y paymentMethod "ANULADA".
 */
export interface PurchaseReportRow {
  readonly module: 'DRY' | 'GREEN' | 'HUSK';
  readonly agencyName: string;
  readonly announcementNumber: string;
  readonly specialType: string;
  readonly productCode: string | null; // V36: null en una compra anulada de Access sin producto
  readonly productName: string | null;
  readonly purchaseDate: string;
  readonly fundCode: string;
  readonly prefix: string | null;
  readonly invoiceNumber: number;
  readonly idNumber: string;
  readonly firstName: string;
  readonly lastName: string | null;
  readonly greenKg: number | null;
  readonly netKg: number;
  readonly factor: number | null;
  readonly unitPrice: number;
  readonly grossValue: number;
  readonly inventoryValue: number;
  readonly associateContribution: number;
  readonly cooperativeDiscount: number;
  readonly freightDiscount: number;
  readonly withholding: number;
  readonly otherDiscounts: number;
  readonly netToPay: number;
  readonly paymentMethod: string;
  readonly status: 'VALIDA' | 'ANULADA';
  /** Fecha del anuncio de la compra (yyyy-MM-dd). */
  readonly announcementDate: string;
  /** Reporte Anuncio (prueba del 19-nov): 1er Nombre y 1er Apellido de Asociados, como Access; null sin tercero. */
  readonly growerFirstName?: string | null;
  readonly growerFirstLastName?: string | null;
  /** Nombre del Fiel del Registro de Control; null si su cédula no está en Asociados. */
  readonly trustedName?: string | null;
}

/** Una persona del informe Saldo Anuncios (HU-35): K Anun, K Entr y Saldo Kg. */
export interface FutureBalanceRow {
  readonly agencyName: string;
  readonly announcementNumber: string;
  readonly announcementDate: string;
  readonly idNumber: string;
  readonly firstName: string;
  readonly lastName: string | null;
  readonly announcedKg: number;
  readonly deliveredKg: number;
  readonly remainingKg: number;
  readonly healthyUnitPrice: number;
  readonly bonus: number;
  readonly specialType: string;
  readonly deliveryDate: string;
}
