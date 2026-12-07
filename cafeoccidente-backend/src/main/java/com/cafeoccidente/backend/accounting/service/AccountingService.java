package com.cafeoccidente.backend.accounting.service;

import com.cafeoccidente.backend.accounting.dto.AccountingAccountRequest;
import com.cafeoccidente.backend.accounting.dto.AccountingAccountResponse;
import com.cafeoccidente.backend.accounting.dto.AccountingBatchResponse;
import com.cafeoccidente.backend.accounting.dto.AccountingGenerateResponse;
import com.cafeoccidente.backend.accounting.dto.AccountingSummaryRow;
import com.cafeoccidente.backend.accounting.dto.AgencyAccountingCodeRequest;
import com.cafeoccidente.backend.accounting.dto.AgencyAccountingCodeResponse;
import java.util.List;

/** RF-29 Contabilizado (solo Administrador): reporte, generar el .zip y marcar, y sus parametros. */
public interface AccountingService {

    List<AccountingSummaryRow> summary();

    /**
     * Toma todo lo que esta en 0, arma ArchPlano y ArchPlanoDS, guarda el .zip y lo marca en 1. Las agencias sin sus
     * codigos contables completos quedan fuera (en 0) y salen en el aviso.
     */
    AccountingGenerateResponse generate();

    List<AccountingBatchResponse> batches();

    byte[] file(Long batchId);

    List<AccountingAccountResponse> accounts();

    AccountingAccountResponse updateAccount(Long id, AccountingAccountRequest request);

    List<AgencyAccountingCodeResponse> agencyCodes();

    AgencyAccountingCodeResponse updateAgencyCode(Long agencyId, AgencyAccountingCodeRequest request);
}
