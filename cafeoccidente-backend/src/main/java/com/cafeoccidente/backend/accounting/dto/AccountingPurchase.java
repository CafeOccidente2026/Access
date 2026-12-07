package com.cafeoccidente.backend.accounting.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Una compra por contabilizar, con lo que lee el Access central de COMPRAS (Consulta4 a Consulta15). green = cafe
 * verde (Kilos_Verdes > 0 en Access, compras_cafe_verde en la web): lleva las cuentas CV aunque sea de LF.
 * cityCode = terceros.ciudad del vendedor (Asociados.Ciu); registrarIdNumber = cedula de quien registro (Fiel).
 */
public record AccountingPurchase(
        Long agencyId,
        LocalDate purchaseDate,
        int invoiceNumber,
        String fundCode,
        boolean green,
        String productCode,
        String specialType,
        String sellerIdNumber,
        String registrarIdNumber,
        String cityCode,
        BigDecimal netKg,
        BigDecimal inventoryValue,
        BigDecimal memberContribution,
        BigDecimal coopDiscount,
        BigDecimal withholding,
        BigDecimal financialDiscount,
        BigDecimal otherDiscounts,
        BigDecimal netPayable,
        BigDecimal withholdingPercentage) {

    /** RP, LF o CV: el tipo de lineas que lleva (cuentas_contabilizado.tipo). */
    public String accountType() {
        return green ? "CV" : fundCode;
    }
}
