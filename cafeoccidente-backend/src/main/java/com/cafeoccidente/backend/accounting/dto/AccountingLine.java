package com.cafeoccidente.backend.accounting.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Una fila de ArchPlano o ArchPlanoDS (COMPRASCONTAB del Access central). productCode "0" y linea, grupo y producto
 * vacios en las filas sin producto; ccosto vacio si el tercero no tiene ciudad (como Access con Asociados.Ciu vacio).
 */
public record AccountingLine(
        int sequence,
        String agency,
        LocalDate date,
        String productCode,
        Integer productLine,
        Integer productGroup,
        Integer product,
        int invoiceNumber,
        String specialType,
        String idNumber,
        BigDecimal netKg,
        BigDecimal value,
        BigDecimal base,
        Integer costCenter,
        Integer subCostCenter,
        String description,
        Integer sellerCode,
        Integer cityCode,
        Integer warehouseCode,
        String account,
        String debitCredit,
        String voucherType,
        Integer voucherCode,
        String paymentForm) {
}
