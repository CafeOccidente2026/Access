package com.cafeoccidente.backend.accounting.dto;

import java.math.BigDecimal;

/** Reporte por punto y fondo (RP, LF): compras validas contabilizadas y por contabilizar, cantidad y Vr. Inventario. */
public record AccountingSummaryRow(Long agencyId, String agencyName, String fundCode, long accountedCount,
        BigDecimal accountedValue, long pendingCount, BigDecimal pendingValue) {
}
