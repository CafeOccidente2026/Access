package com.cafeoccidente.backend.accounting.dto;

/**
 * Lo que dejo Generar: el contabilizado y, si hubo agencias sin codigos contables completos, el aviso con las que se
 * quedaron por contabilizar (sus compras siguen en 0); null si no hubo.
 */
public record AccountingGenerateResponse(AccountingBatchResponse batch, String warning) {
}
