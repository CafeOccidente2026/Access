import { PurchasePayment } from './payment-method.model';

/** Autocompletado al iniciar el formulario (Especial "PASILLA" / Fondo "RP" fijos en la practica). */
export interface HuskAnnouncementInfo {
  readonly fundId: number;
  readonly productCode: string;
  readonly announcementNumber: string;
  readonly announcementDate: string;
  readonly basePriceDryLoad: number;
  readonly pointPrice: number;
  readonly costs: number;
  /** Tamaño de la muestra del Registro de Control: Peso Almendra no lo puede pasar (hallazgo #10). */
  readonly sampleSize?: number | null;
}

/** Proxima factura del punto (Q7: consecutivo compartido con seco y verde); la asigna el servidor al guardar. */
export interface HuskNextInvoiceNumber {
  readonly invoiceNumber: number;
  readonly prefix: string;
  readonly warning: string | null;
}

/** Resultado de la cascada completa de calculo (mismo shape que al guardar, sin persistir). */
export interface HuskPurchaseCalculation {
  readonly netKg: number;
  readonly almondPercentage: number;
  readonly unitPrice: number;
  readonly grossValue: number;
  readonly inventoryValue: number;
  readonly associateContribution: number;
  readonly cooperativeDiscount: number;
  readonly withholding: number;
  readonly netToPay: number;
}

/** Campos de entrada manual del formulario Compra Pasilla (PASILLA). */
/** Solo lo que digita el cajero: precios, costos, factura y vendedor los pone el servidor (6b). */
export interface HuskPurchaseRequest {
  readonly fundId: number;
  readonly idNumber: string;
  readonly address: string;
  readonly cellphone: string;
  readonly almondWeight: number;
  readonly bagsCount: number;
  readonly grossKg: number;
  readonly tareKg: number;
  readonly shrinkageDiscount: number;
  readonly otherDiscounts: number;
  /** FORMAS DE PAGO cuadrado; null en preview (todavia no se lleno). */
  readonly payment: PurchasePayment | null;
  /** Hallazgo #6: el anuncio con que empezó la compra (el que se ve en pantalla). */
  readonly startedAnnouncementNumber?: number;
}

/** Respuesta del backend: incluye todos los campos calculados de la cascada VBA. */
export interface HuskPurchaseResponse {
  readonly id: number;
  readonly purchaseDate: string;
  readonly invoiceNumber: number;
  readonly agencyName: string;
  readonly fundCode: string;
  readonly specialType: string;
  readonly productCode: string | null; // V36: null en una compra anulada de Access sin producto
  readonly announcementNumber: string;
  readonly announcementDate: string;
  readonly basePriceDryLoad: number;
  readonly idNumber: string;
  readonly firstName: string;
  readonly lastName: string;
  readonly growerType: string;
  readonly pointPrice: number;
  readonly costs: number;
  readonly almondWeight: number;
  readonly almondPercentage: number;
  readonly bagsCount: number;
  readonly grossKg: number;
  readonly tareKg: number;
  readonly netKg: number;
  readonly unitPrice: number;
  readonly grossValue: number;
  readonly inventoryValue: number;
  readonly associateContribution: number;
  readonly cooperativeDiscount: number;
  readonly withholding: number;
  readonly shrinkageDiscount: number;
  readonly otherDiscounts: number;
  readonly netToPay: number;
  readonly address: string;
  readonly cellphone: string;
  readonly paymentMethod: string;
  /** Pie de factura: ControlRecord vivo de la agencia (igual que Cafe Seco). */
  readonly purchasePoint: string;
  readonly prefix: string;
  readonly dianResolution: string;
  readonly resolutionDate: string;
  readonly resolutionFrom: number;
  readonly resolutionTo: number;
  readonly validity: number;
}
