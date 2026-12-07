package com.cafeoccidente.backend.accounting.dto;

/**
 * Una compra sin contabilizar ya bloqueada: su tabla (para marcarla), si esta anulada (se marca sin lineas), el
 * usuario que la registro (para avisar si no tiene cedula) y los datos de las lineas.
 */
public record PendingPurchase(String table, Long id, boolean annulled, String registrarUsername,
        String agencyName, AccountingPurchase purchase) {
}
