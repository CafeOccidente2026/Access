package com.cafeoccidente.backend.accounting.dto;

import java.time.Instant;

/** Un contabilizado de la lista: el .zip se baja con GET /api/accounting/batches/{id}/file. */
public record AccountingBatchResponse(Long id, Instant createdAt, String createdBy, int purchases, int planoLines,
        int dsLines) {
}
