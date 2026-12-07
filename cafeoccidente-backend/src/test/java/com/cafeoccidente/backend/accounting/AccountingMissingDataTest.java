package com.cafeoccidente.backend.accounting;

import static org.assertj.core.api.Assertions.assertThat;

import com.cafeoccidente.backend.accounting.dto.AccountingPurchase;
import com.cafeoccidente.backend.accounting.dto.PendingPurchase;
import com.cafeoccidente.backend.accounting.service.AccountingMissingData;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** Lo que le falta a cada agencia (sin base): producto y cuentas, que la base no deja faltar hoy, tambien se avisan. */
class AccountingMissingDataTest {

    private static final Set<String> ALL_TYPES = Set.of("PLANO|RP", "DS|RP", "PLANO|LF", "DS|LF", "PLANO|CV", "DS|CV");

    private static PendingPurchase purchase(long agency, String name, int invoice, String product, boolean green,
            String registrar) {
        AccountingPurchase p = new AccountingPurchase(agency, LocalDate.of(2026, 12, 5), invoice, "RP", green, product,
                "RN", "98346070", registrar, "7", BigDecimal.ONE, BigDecimal.TEN, BigDecimal.ZERO, BigDecimal.ZERO,
                BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.TEN, new BigDecimal("0.5"));
        return new PendingPurchase("compras_cafe_seco", (long) invoice, false, "fiel_" + agency, name, p);
    }

    @Test
    void anAgencyWithEverythingHasNoReasons() {
        List<PendingPurchase> valid = List.of(purchase(4, "El Tambo", 1, "0110002000002", false, "1"));

        assertThat(AccountingMissingData.reasons(valid, Set.of(4L), ALL_TYPES)).isEmpty();
        assertThat(AccountingMissingData.warning(Map.of(), valid)).isNull();
    }

    @Test
    void withoutProductOrAccountsOnlyThatAgencyIsLeftOut() {
        List<PendingPurchase> valid = List.of(
                purchase(4, "El Tambo", 1, "0110002000002", false, "1"),
                purchase(1, "Buesaco 1", 2, null, false, "1"),
                purchase(1, "Buesaco 1", 3, " ", false, "1"),
                purchase(18, "Yacuanquer", 4, "0110002000004", true, "1"));

        Map<Long, List<String>> reasons = AccountingMissingData.reasons(valid, Set.of(1L, 4L, 18L),
                Set.of("PLANO|RP", "DS|RP"));

        assertThat(reasons).containsOnlyKeys(1L, 18L);
        assertThat(AccountingMissingData.warning(reasons, valid)).isEqualTo("No se contabilizaron las compras de:"
                + " Buesaco 1 (2 compras): falta el producto en 2 compras (facturas 2, 3). Yacuanquer (1 compra):"
                + " faltan las cuentas de ArchPlano CV, ArchPlanoDS CV (Contabilizado, Cuentas).");
    }

    @Test
    void severalUsersWithoutIdNumberAreListedOnce() {
        List<PendingPurchase> valid = List.of(purchase(1, "Buesaco 1", 1, "0110002000002", false, null),
                purchase(1, "Buesaco 1", 2, "0110002000002", false, ""));

        assertThat(AccountingMissingData.reasons(valid, Set.of(1L), ALL_TYPES).get(1L)).containsExactly(
                "falta la cédula de quien registró en 2 compras (usuario fiel_1; póngala en Usuarios)");
    }
}
