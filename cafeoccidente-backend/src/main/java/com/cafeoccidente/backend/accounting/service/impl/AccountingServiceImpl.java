package com.cafeoccidente.backend.accounting.service.impl;

import com.cafeoccidente.backend.accounting.dto.AccountingAccountRequest;
import com.cafeoccidente.backend.accounting.dto.AccountingAccountResponse;
import com.cafeoccidente.backend.accounting.dto.AccountingBatchResponse;
import com.cafeoccidente.backend.accounting.dto.AccountingFile;
import com.cafeoccidente.backend.accounting.dto.AccountingGenerateResponse;
import com.cafeoccidente.backend.accounting.dto.AccountingLine;
import com.cafeoccidente.backend.accounting.dto.AccountingPurchase;
import com.cafeoccidente.backend.accounting.dto.AccountingSummaryRow;
import com.cafeoccidente.backend.accounting.dto.AgencyAccountingCodeRequest;
import com.cafeoccidente.backend.accounting.dto.AgencyAccountingCodeResponse;
import com.cafeoccidente.backend.accounting.dto.PendingPurchase;
import com.cafeoccidente.backend.accounting.entity.AccountingAccount;
import com.cafeoccidente.backend.accounting.entity.AccountingBatch;
import com.cafeoccidente.backend.accounting.entity.AgencyAccountingCode;
import com.cafeoccidente.backend.accounting.mapper.AccountingMapper;
import com.cafeoccidente.backend.accounting.repository.AccountingAccountRepository;
import com.cafeoccidente.backend.accounting.repository.AccountingBatchRepository;
import com.cafeoccidente.backend.accounting.repository.AccountingPurchaseRepository;
import com.cafeoccidente.backend.accounting.repository.AgencyAccountingCodeRepository;
import com.cafeoccidente.backend.accounting.service.AccountingLinesBuilder;
import com.cafeoccidente.backend.accounting.service.AccountingService;
import com.cafeoccidente.backend.accounting.service.AccountingWorkbookWriter;
import com.cafeoccidente.backend.common.exception.BusinessRuleException;
import com.cafeoccidente.backend.common.exception.ResourceNotFoundException;
import com.cafeoccidente.backend.common.security.SecurityUtils;
import com.cafeoccidente.backend.history.service.ChangeHistoryService;
import com.cafeoccidente.backend.history.service.ChangeHistoryService.Action;
import com.cafeoccidente.backend.history.service.ChangeHistoryService.Entity;
import com.cafeoccidente.backend.purchases.shared.entity.Agency;
import com.cafeoccidente.backend.purchases.shared.repository.AgencyRepository;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountingServiceImpl implements AccountingService {

    static final String NOTHING_PENDING = "No hay compras nuevas por contabilizar";
    private static final String NOTHING_DONE = " No se contabilizó nada.";

    private final AccountingPurchaseRepository purchases;
    private final AccountingAccountRepository accounts;
    private final AgencyAccountingCodeRepository codes;
    private final AccountingBatchRepository batches;
    private final AgencyRepository agencies;
    private final SecurityUtils securityUtils;
    private final ChangeHistoryService history;

    public AccountingServiceImpl(AccountingPurchaseRepository purchases, AccountingAccountRepository accounts,
            AgencyAccountingCodeRepository codes, AccountingBatchRepository batches, AgencyRepository agencies,
            SecurityUtils securityUtils, ChangeHistoryService history) {
        this.purchases = purchases;
        this.accounts = accounts;
        this.codes = codes;
        this.batches = batches;
        this.agencies = agencies;
        this.securityUtils = securityUtils;
        this.history = history;
    }

    @Override
    public List<AccountingSummaryRow> summary() {
        return purchases.summary();
    }

    /**
     * Como Comando18 + macro Contabilizado del central: todo lo que esta en 0 (sin rango de fechas). Las anuladas en 0
     * se marcan sin lineas (eliminaceros). Una agencia sin sus codigos contables completos se deja por fuera: sus
     * compras siguen en 0 y salen en el aviso; las demas se contabilizan (pedido del area, 7-dic). Un contabilizado a
     * la vez y con las compras bloqueadas: dos clics, dos pestanas o una anulacion al mismo tiempo no contabilizan dos
     * veces lo mismo.
     */
    @Override
    @Transactional
    public AccountingGenerateResponse generate() {
        purchases.lockAccounting();
        List<PendingPurchase> allPending = purchases.lockPending();
        Map<Long, AgencyAccountingCode> agencyCodes = codes.findAllById(
                        allPending.stream().map(p -> p.purchase().agencyId()).collect(Collectors.toSet())).stream()
                .filter(AgencyAccountingCode::isComplete)
                .collect(Collectors.toMap(AgencyAccountingCode::getAgencyId, Function.identity()));
        List<PendingPurchase> pending = allPending.stream()
                .filter(p -> agencyCodes.containsKey(p.purchase().agencyId())).toList();
        String warning = withoutCodesWarning(allPending.stream()
                .filter(p -> !p.annulled() && !agencyCodes.containsKey(p.purchase().agencyId())).toList());
        List<PendingPurchase> valid = pending.stream().filter(p -> !p.annulled()).toList();
        if (valid.isEmpty()) {
            throw new BusinessRuleException(warning == null ? NOTHING_PENDING : warning);
        }
        List<AccountingAccount> lineAccounts = accounts.findAll();
        validate(valid, lineAccounts);

        List<AccountingPurchase> data = valid.stream().map(PendingPurchase::purchase).toList();
        List<AccountingLine> plano = AccountingLinesBuilder.build(AccountingFile.PLANO, data, lineAccounts, agencyCodes);
        List<AccountingLine> ds = AccountingLinesBuilder.build(AccountingFile.DS, data, lineAccounts, agencyCodes);

        AccountingBatch batch = new AccountingBatch();
        batch.setCreatedAt(Instant.now());
        batch.setCreatedByUserId(securityUtils.getCurrentUserId());
        batch.setPurchases(valid.size());
        batch.setPlanoLines(plano.size());
        batch.setDsLines(ds.size());
        batch.setFile(AccountingWorkbookWriter.zip(AccountingWorkbookWriter.workbook(AccountingFile.PLANO, plano),
                AccountingWorkbookWriter.workbook(AccountingFile.DS, ds)));
        AccountingBatch saved = batches.save(batch);
        int marked = purchases.markAccounted(pending);
        if (marked != pending.size()) {
            throw new IllegalStateException("Se marcaron " + marked + " de " + pending.size() + " compras");
        }
        history.record(Entity.CONTABILIZADO, saved.getId(), Action.CREAR, null, null, Map.of(
                "purchases", String.valueOf(valid.size()), "annulled", String.valueOf(pending.size() - valid.size()),
                "planoLines", String.valueOf(plano.size()), "dsLines", String.valueOf(ds.size())));
        AccountingBatchResponse response = batches.findLatest().stream().filter(b -> b.id().equals(saved.getId()))
                .findFirst().orElseThrow();
        return new AccountingGenerateResponse(response, warning);
    }

    /** "Buesaco 2 (3 compras), ..." de las agencias sin codigos completos; null si no hay. */
    private static String withoutCodesWarning(List<PendingPurchase> skipped) {
        if (skipped.isEmpty()) {
            return null;
        }
        Map<String, Long> byAgency = skipped.stream()
                .collect(Collectors.groupingBy(PendingPurchase::agencyName, TreeMap::new, Collectors.counting()));
        String agencies = byAgency.entrySet().stream()
                .map(e -> e.getKey() + " (" + e.getValue() + (e.getValue() == 1 ? " compra)" : " compras)"))
                .collect(Collectors.joining(", "));
        return "No se contabilizaron las compras de: " + agencies
                + ": faltan sus códigos contables (Contabilizado, Códigos por agencia).";
    }

    /** Lo que falta en las agencias con codigos, en un solo aviso; con algo pendiente no se genera ni se marca nada. */
    private static void validate(List<PendingPurchase> valid, List<AccountingAccount> lineAccounts) {
        Set<String> withoutRegistrar = new LinkedHashSet<>();
        Set<String> withoutPercentage = new TreeSet<>();
        Set<String> withoutProduct = new LinkedHashSet<>();
        Set<String> withoutAccounts = new TreeSet<>();
        Set<String> types = lineAccounts.stream().map(a -> a.getFile() + "|" + a.getType()).collect(Collectors.toSet());
        for (PendingPurchase p : valid) {
            AccountingPurchase purchase = p.purchase();
            String invoice = "factura " + purchase.invoiceNumber() + " de " + p.agencyName();
            if (isBlank(purchase.registrarIdNumber())) {
                withoutRegistrar.add(invoice + " (usuario " + p.registrarUsername() + ")");
            }
            if (purchase.withholding() != null && purchase.withholding().signum() != 0
                    && (purchase.withholdingPercentage() == null || purchase.withholdingPercentage().signum() == 0)) {
                withoutPercentage.add(p.agencyName());
            }
            if (isBlank(purchase.productCode())) {
                withoutProduct.add(invoice);
            }
            for (AccountingFile file : AccountingFile.values()) {
                if (!types.contains(file.name() + "|" + purchase.accountType())) {
                    withoutAccounts.add(file.sheetName() + " " + purchase.accountType());
                }
            }
        }
        List<String> problems = new ArrayList<>();
        add(problems, withoutRegistrar, "Falta la cédula de quien registró: %s (póngala en Usuarios).");
        add(problems, withoutPercentage, "Falta el porcentaje de retención del Registro de Control de: %s.");
        add(problems, withoutProduct, "Falta el producto de: %s.");
        add(problems, withoutAccounts, "Faltan las cuentas de: %s (Contabilizado, Cuentas).");
        if (!problems.isEmpty()) {
            throw new BusinessRuleException(String.join(" ", problems) + NOTHING_DONE);
        }
    }

    private static void add(List<String> problems, Set<String> items, String format) {
        if (!items.isEmpty()) {
            problems.add(String.format(format, String.join(", ", items)));
        }
    }

    private static boolean isBlank(String text) {
        return text == null || text.isBlank();
    }

    @Override
    public List<AccountingBatchResponse> batches() {
        return batches.findLatest();
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] file(Long batchId) {
        return batches.findById(batchId).map(AccountingBatch::getFile)
                .orElseThrow(() -> new ResourceNotFoundException("No existe ese contabilizado"));
    }

    @Override
    public List<AccountingAccountResponse> accounts() {
        return accounts.findAllByOrderByFileDescTypeAscSequenceAsc().stream().map(AccountingMapper::toResponse).toList();
    }

    @Override
    @Transactional
    public AccountingAccountResponse updateAccount(Long id, AccountingAccountRequest request) {
        AccountingAccount account = accounts.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe esa cuenta"));
        Map<String, String> before = AccountingMapper.snapshot(account);
        account.setConcept(request.concept());
        account.setDescription(request.description().trim());
        account.setAccount(request.account());
        account.setDebitCredit(request.debitCredit());
        account.setPaymentForm(request.paymentForm().trim());
        AccountingAccount saved = accounts.save(account);
        history.record(Entity.PARAMETRO_CONTABLE, id, Action.MODIFICAR, null, before, AccountingMapper.snapshot(saved));
        return AccountingMapper.toResponse(saved);
    }

    @Override
    public List<AgencyAccountingCodeResponse> agencyCodes() {
        Map<Long, AgencyAccountingCode> byAgency = codes.findAll().stream()
                .collect(Collectors.toMap(AgencyAccountingCode::getAgencyId, Function.identity()));
        return agencies.findByActiveTrue().stream().sorted(Comparator.comparing(Agency::getName))
                .map(a -> AccountingMapper.toResponse(a, byAgency.get(a.getId()))).toList();
    }

    @Override
    @Transactional
    public AgencyAccountingCodeResponse updateAgencyCode(Long agencyId, AgencyAccountingCodeRequest request) {
        Agency agency = agencies.findById(agencyId)
                .orElseThrow(() -> new ResourceNotFoundException("Agencia no encontrada"));
        AgencyAccountingCode code = codes.findById(agencyId).orElseGet(() -> {
            AgencyAccountingCode created = new AgencyAccountingCode();
            created.setAgencyId(agencyId);
            return created;
        });
        Map<String, String> before = AccountingMapper.snapshot(code);
        code.setFileAgencyName(request.fileAgencyName().trim());
        code.setCostCenter(request.costCenter());
        code.setSubCostCenter(request.subCostCenter());
        code.setSellerCode(request.sellerCode());
        code.setCityCode(request.cityCode());
        code.setWarehouseCode(request.warehouseCode());
        code.setVoucherType(request.voucherType().trim());
        code.setVoucherCode(request.voucherCode());
        code.setSupportVoucherCode(request.supportVoucherCode());
        code.setSequenceSixAccount(isBlank(request.sequenceSixAccount()) ? null : request.sequenceSixAccount().trim());
        code.setSequenceSixDescription(isBlank(request.sequenceSixDescription()) ? null
                : request.sequenceSixDescription().trim());
        AgencyAccountingCode saved = codes.save(code);
        history.record(Entity.PARAMETRO_CONTABLE, agencyId, Action.MODIFICAR, agencyId, before,
                AccountingMapper.snapshot(saved));
        return AccountingMapper.toResponse(agency, saved);
    }
}
