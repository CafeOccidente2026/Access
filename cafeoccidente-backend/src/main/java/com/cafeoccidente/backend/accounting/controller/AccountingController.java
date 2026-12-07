package com.cafeoccidente.backend.accounting.controller;

import com.cafeoccidente.backend.accounting.dto.AccountingAccountRequest;
import com.cafeoccidente.backend.accounting.dto.AccountingAccountResponse;
import com.cafeoccidente.backend.accounting.dto.AccountingBatchResponse;
import com.cafeoccidente.backend.accounting.dto.AccountingGenerateResponse;
import com.cafeoccidente.backend.accounting.dto.AccountingSummaryRow;
import com.cafeoccidente.backend.accounting.dto.AgencyAccountingCodeRequest;
import com.cafeoccidente.backend.accounting.dto.AgencyAccountingCodeResponse;
import com.cafeoccidente.backend.accounting.service.AccountingService;
import com.cafeoccidente.backend.common.security.Roles;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** RF-29 Contabilizado: solo el Administrador (pedido del area, 7-dic). */
@RestController
@RequestMapping("/api/accounting")
@PreAuthorize(Roles.ADMIN)
public class AccountingController {

    private final AccountingService service;

    public AccountingController(AccountingService service) {
        this.service = service;
    }

    @GetMapping("/summary")
    public List<AccountingSummaryRow> summary() {
        return service.summary();
    }

    @PostMapping("/batches")
    @ResponseStatus(HttpStatus.CREATED)
    public AccountingGenerateResponse generate() {
        return service.generate();
    }

    @GetMapping("/batches")
    public List<AccountingBatchResponse> batches() {
        return service.batches();
    }

    @GetMapping("/batches/{id}/file")
    public ResponseEntity<byte[]> file(@PathVariable Long id) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename("Contabilizado-" + id + ".zip").build().toString())
                .contentType(MediaType.parseMediaType("application/zip"))
                .body(service.file(id));
    }

    @GetMapping("/accounts")
    public List<AccountingAccountResponse> accounts() {
        return service.accounts();
    }

    @PutMapping("/accounts/{id}")
    public AccountingAccountResponse updateAccount(@PathVariable Long id,
            @Valid @RequestBody AccountingAccountRequest request) {
        return service.updateAccount(id, request);
    }

    @GetMapping("/agency-codes")
    public List<AgencyAccountingCodeResponse> agencyCodes() {
        return service.agencyCodes();
    }

    @PutMapping("/agency-codes/{agencyId}")
    public AgencyAccountingCodeResponse updateAgencyCode(@PathVariable Long agencyId,
            @Valid @RequestBody AgencyAccountingCodeRequest request) {
        return service.updateAgencyCode(agencyId, request);
    }
}
