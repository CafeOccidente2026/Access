package com.cafeoccidente.backend.accounting.dto;

/** Una linea de cuentas_contabilizado para la pantalla de parametros. */
public record AccountingAccountResponse(Long id, String file, String type, int sequence, String concept,
        String description, String account, String debitCredit, String paymentForm, String idNumberSource,
        String costCenterSource, boolean withProduct) {
}
