package com.cafeoccidente.backend.accounting.service;

import com.cafeoccidente.backend.accounting.dto.AccountingFile;
import com.cafeoccidente.backend.accounting.dto.AccountingLine;
import com.cafeoccidente.backend.accounting.dto.AccountingPurchase;
import com.cafeoccidente.backend.accounting.entity.AccountingAccount;
import com.cafeoccidente.backend.accounting.entity.AgencyAccountingCode;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Lineas de ArchPlano y ArchPlanoDS como el Access central (CENTRAL2026, Form_MENUS COMPRAS.Comando18): cada compra
 * da una linea por cuenta de su tipo (RP, LF o CV), con el valor de su concepto; las de valor 0 no salen
 * (eliminaceros), asi que una anulada (en ceros) no da lineas. Sin estado: solo transforma.
 */
public final class AccountingLinesBuilder {

    private static final Comparator<AccountingLine> ORDER = Comparator.comparing(AccountingLine::agency)
            .thenComparing(AccountingLine::date)
            .thenComparingInt(AccountingLine::invoiceNumber)
            .thenComparingInt(AccountingLine::sequence);

    private AccountingLinesBuilder() {
    }

    /** codes: los de cada agencia de las compras (completos: lo valida quien llama). */
    public static List<AccountingLine> build(AccountingFile file, List<AccountingPurchase> purchases,
            List<AccountingAccount> accounts, Map<Long, AgencyAccountingCode> codes) {
        Map<String, List<AccountingAccount>> byType = accounts.stream()
                .filter(a -> a.getFile().equals(file.name()))
                .sorted(Comparator.comparing(AccountingAccount::getSequence))
                .collect(Collectors.groupingBy(AccountingAccount::getType));
        List<AccountingLine> lines = new ArrayList<>();
        for (AccountingPurchase purchase : purchases) {
            AgencyAccountingCode code = codes.get(purchase.agencyId());
            for (AccountingAccount account : byType.getOrDefault(purchase.accountType(), List.of())) {
                BigDecimal value = AccountingConcept.valueOf(account.getConcept()).valueOf(purchase);
                if (value.signum() != 0) {
                    lines.add(line(file, purchase, account, code, value));
                }
            }
        }
        lines.sort(ORDER);
        return lines;
    }

    private static AccountingLine line(AccountingFile file, AccountingPurchase p, AccountingAccount account,
            AgencyAccountingCode code, BigDecimal value) {
        boolean product = account.isWithProduct();
        String productCode = p.productCode();
        boolean sequenceSix = file == AccountingFile.PLANO && account.getSequence() == 6
                && code.getSequenceSixAccount() != null && !code.getSequenceSixAccount().isBlank();
        return new AccountingLine(
                account.getSequence(),
                code.getFileAgencyName(),
                p.purchaseDate(),
                product ? productCode : "0",
                product ? part(productCode, 0, 3) : null,
                product ? part(productCode, 3, 7) : null,
                product ? part(productCode, 7, productCode.length()) : null,
                p.invoiceNumber(),
                p.specialType(),
                "REGISTRO".equals(account.getIdNumberSource()) ? p.registrarIdNumber() : p.sellerIdNumber(),
                product && p.netKg() != null ? p.netKg() : BigDecimal.ZERO,
                value,
                AccountingConcept.RETEFUENTE.name().equals(account.getConcept()) ? base(value, p) : BigDecimal.ZERO,
                "CIUDAD".equals(account.getCostCenterSource()) ? number(p.cityCode()) : code.getCostCenter(),
                code.getSubCostCenter(),
                sequenceSix ? code.getSequenceSixDescription() : account.getDescription(),
                code.getSellerCode(),
                code.getCityCode(),
                code.getWarehouseCode(),
                sequenceSix ? code.getSequenceSixAccount() : account.getAccount(),
                account.getDebitCredit(),
                code.getVoucherType(),
                file == AccountingFile.DS ? code.getSupportVoucherCode() : code.getVoucherCode(),
                account.getPaymentForm());
    }

    /** Consulta7: base = Retefuente x 100 / porcentaje (del Registro de Control; Access tenia 0,5 fijo), al peso. */
    private static BigDecimal base(BigDecimal withholding, AccountingPurchase p) {
        return withholding.multiply(BigDecimal.valueOf(100))
                .divide(p.withholdingPercentage(), 0, RoundingMode.HALF_UP);
    }

    /** PRODUCTO de Access: Linea, Grupo y Producto son el codigo partido en 3, 4 y 6 cifras (0110002000002). */
    private static Integer part(String code, int from, int to) {
        return code == null || code.length() < to ? null : Integer.valueOf(code.substring(from, to));
    }

    /** Asociados.Ciu: un numero; vacio (o no numerico) va vacio, como Access. */
    private static Integer number(String text) {
        return text != null && text.trim().matches("\\d{1,9}") ? Integer.valueOf(text.trim()) : null;
    }
}
