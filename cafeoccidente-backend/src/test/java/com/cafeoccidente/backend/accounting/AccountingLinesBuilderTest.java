package com.cafeoccidente.backend.accounting;

import static org.assertj.core.api.Assertions.assertThat;

import com.cafeoccidente.backend.accounting.dto.AccountingFile;
import com.cafeoccidente.backend.accounting.dto.AccountingLine;
import com.cafeoccidente.backend.accounting.dto.AccountingPurchase;
import com.cafeoccidente.backend.accounting.entity.AccountingAccount;
import com.cafeoccidente.backend.accounting.entity.AgencyAccountingCode;
import com.cafeoccidente.backend.accounting.service.AccountingLinesBuilder;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * Las lineas de ArchPlano y ArchPlanoDS con las reglas del Access central (Form_MENUS COMPRAS.Comando18): una linea
 * por cuenta, sin las de valor 0 (eliminaceros), con los codigos de la agencia. Cuentas: las de V41.
 */
class AccountingLinesBuilderTest {

    private static final long YA = 18L;
    private static final long B2 = 22L;

    private static AccountingAccount account(String file, String type, int seq, String concept, String description,
            String number, String dc, String payment, String idNumber, String costCenter, boolean withProduct) {
        AccountingAccount a = new AccountingAccount();
        a.setFile(file);
        a.setType(type);
        a.setSequence((short) seq);
        a.setConcept(concept);
        a.setDescription(description);
        a.setAccount(number);
        a.setDebitCredit(dc);
        a.setPaymentForm(payment);
        a.setIdNumberSource(idNumber);
        a.setCostCenterSource(costCenter);
        a.setWithProduct(withProduct);
        return a;
    }

    /** Las de V41: 7 lineas de ArchPlano y 2 de DS por tipo. */
    static List<AccountingAccount> accounts() {
        List<AccountingAccount> list = new ArrayList<>();
        for (String t : List.of("RP", "LF", "CV")) {
            boolean lf = t.equals("LF");
            list.add(account("PLANO", t, 1, "VR_INVENTARIO", "CTA POR PAGAR DCTO SOPORTE", "2420051600", "D", "",
                    "VENDEDOR", "AGENCIA", true));
            list.add(account("PLANO", t, 2, "APORTE_SOCIO", "APORTE SOCIO POR COMPRA CAFE", "3105050100", "C", "",
                    "VENDEDOR", "CIUDAD", false));
            list.add(account("PLANO", t, 3, "DESCUENTO_COOP", "DESCUENTO COOPERATIVO P/COMPRA CAFE", "4230950100", "C",
                    "", "VENDEDOR", "AGENCIA", false));
            list.add(account("PLANO", t, 4, "RETEFUENTE", "RETEFUENTE P/COMPRA CAFE", "2445400200", "C", "",
                    "VENDEDOR", "AGENCIA", false));
            list.add(account("PLANO", t, 5, "DESCUENTO_FRO", "DCTO FINANCIERO P/COMPRA CAFE", "4240900800", "C", "",
                    "VENDEDOR", "AGENCIA", false));
            list.add(account("PLANO", t, 6, "NETO_A_PAGAR", lf ? "COMPRA CAFE LFTO" : "COMPRA CAFE RP",
                    lf ? "1630152000" : "1630151500", "C", "VALIDA", "REGISTRO", "AGENCIA", false));
            list.add(account("PLANO", t, 7, "OTROS_DESCUENTOS", "ABONO CREDITOS CUENTA PUENTE", "1630951000", "C", "",
                    "VENDEDOR", "AGENCIA", false));
            list.add(account("DS", t, 1, "VR_INVENTARIO", "COMPRA CAFE", lf ? "1305142000" : "1305142500", "D", "0",
                    "VENDEDOR", "AGENCIA", true));
            list.add(account("DS", t, 2, "VR_INVENTARIO", "CTA POR PAGAR DCTO SOPORTE", "2420051600", "C", "112",
                    "VENDEDOR", "AGENCIA", false));
        }
        return list;
    }

    private static AgencyAccountingCode code(String name, Integer costCenter) {
        AgencyAccountingCode c = new AgencyAccountingCode();
        c.setFileAgencyName(name);
        c.setCostCenter(costCenter);
        c.setSubCostCenter(202);
        c.setSellerCode(1);
        c.setCityCode(costCenter);
        c.setWarehouseCode(2602);
        c.setVoucherType("P");
        c.setVoucherCode(36);
        c.setSupportVoucherCode(126);
        return c;
    }

    private static Map<Long, AgencyAccountingCode> codes() {
        AgencyAccountingCode b2 = code("BUESACO2 OCCIDENTE", 30);
        b2.setSequenceSixAccount("1630950700");
        b2.setSequenceSixDescription("COMPRA CAFE");
        return Map.of(YA, code("YACUANQUER", 26), B2, b2);
    }

    private static BigDecimal d(String v) {
        return new BigDecimal(v);
    }

    /** Factura 51930 de Yacuanquer, RP, con todo (aporte, coop, retencion, financiero y otros). */
    private static AccountingPurchase purchase(long agency, int invoice, String fund, boolean green) {
        return new AccountingPurchase(agency, LocalDate.of(2026, 12, 5), invoice, fund, green, "0110002000002", "RN",
                "98346070", "1087959282", "7", d("310.5"), d("12186476"), d("243730"), d("97492"), d("60932"),
                d("9000"), d("1500"), d("11773822"), d("0.5"));
    }

    @Test
    void anRpPurchaseGivesSevenLinesThatBalance() {
        List<AccountingLine> lines = AccountingLinesBuilder.build(AccountingFile.PLANO,
                List.of(purchase(YA, 51930, "RP", false)), accounts(), codes());

        assertThat(lines).extracting(AccountingLine::sequence).containsExactly(1, 2, 3, 4, 5, 6, 7);
        assertThat(lines).extracting(AccountingLine::value).containsExactly(d("12186476"), d("243730"), d("97492"),
                d("60932"), d("9000"), d("11773822"), d("1500"));
        AccountingLine first = lines.get(0);
        assertThat(first.agency()).isEqualTo("YACUANQUER");
        assertThat(first.productCode()).isEqualTo("0110002000002");
        assertThat(List.of(first.productLine(), first.productGroup(), first.product())).containsExactly(11, 2, 2);
        assertThat(first.netKg()).isEqualByComparingTo("310.5");
        assertThat(first.idNumber()).isEqualTo("98346070");
        assertThat(first.voucherCode()).isEqualTo(36);
        // Solo la linea del producto lleva codigo y kilos.
        assertThat(lines.get(1).productCode()).isEqualTo("0");
        assertThat(lines.get(1).productLine()).isNull();
        assertThat(lines.get(1).netKg()).isEqualByComparingTo("0");
        // Sec 2: centro de costo = ciudad del tercero; las demas, el de la agencia.
        assertThat(lines.get(1).costCenter()).isEqualTo(7);
        assertThat(lines.get(2).costCenter()).isEqualTo(26);
        // Sec 4: base = retencion x 100 / porcentaje del Registro de Control.
        assertThat(lines.get(3).base()).isEqualByComparingTo("12186400");
        assertThat(lines.get(0).base()).isEqualByComparingTo("0");
        // Sec 6: cedula de quien registro y forma de pago VALIDA.
        assertThat(lines.get(5).idNumber()).isEqualTo("1087959282");
        assertThat(lines.get(5).paymentForm()).isEqualTo("VALIDA");
        assertThat(lines.get(5).account()).isEqualTo("1630151500");
        assertThat(lines.get(4).paymentForm()).isEmpty();
        // Debitos = creditos.
        BigDecimal debit = lines.stream().filter(l -> l.debitCredit().equals("D")).map(AccountingLine::value)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal credit = lines.stream().filter(l -> l.debitCredit().equals("C")).map(AccountingLine::value)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        assertThat(credit).isEqualByComparingTo(debit);
    }

    @Test
    void linesWithValueZeroAreLeftOutLikeEliminaceros() {
        AccountingPurchase p = purchase(YA, 1, "RP", false);
        AccountingPurchase noDiscounts = new AccountingPurchase(p.agencyId(), p.purchaseDate(), 2, "RP", false,
                p.productCode(), p.specialType(), p.sellerIdNumber(), p.registrarIdNumber(), p.cityCode(), p.netKg(),
                d("1000"), d("20"), BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, null, d("980"), d("0.5"));

        assertThat(AccountingLinesBuilder.build(AccountingFile.PLANO, List.of(noDiscounts), accounts(), codes()))
                .extracting(AccountingLine::sequence).containsExactly(1, 2, 6);
    }

    @Test
    void anAnnulledPurchaseInZerosGivesNoLines() {
        AccountingPurchase annulled = new AccountingPurchase(YA, LocalDate.of(2026, 12, 5), 3, "RP", false,
                "0110002000002", "RN", "1", "2", "7", BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO,
                BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, d("0.5"));

        assertThat(AccountingLinesBuilder.build(AccountingFile.PLANO, List.of(annulled), accounts(), codes())).isEmpty();
        assertThat(AccountingLinesBuilder.build(AccountingFile.DS, List.of(annulled), accounts(), codes())).isEmpty();
    }

    @Test
    void lfUsesItsOwnSequenceSixAndDsAccount() {
        List<AccountingLine> plano = AccountingLinesBuilder.build(AccountingFile.PLANO,
                List.of(purchase(YA, 4, "LF", false)), accounts(), codes());
        List<AccountingLine> ds = AccountingLinesBuilder.build(AccountingFile.DS,
                List.of(purchase(YA, 4, "LF", false)), accounts(), codes());

        assertThat(plano.get(5).account()).isEqualTo("1630152000");
        assertThat(plano.get(5).description()).isEqualTo("COMPRA CAFE LFTO");
        assertThat(ds).extracting(AccountingLine::account).containsExactly("1305142000", "2420051600");
    }

    @Test
    void greenCoffeeOfLfTakesTheCvAccountsAsAccess() {
        List<AccountingLine> plano = AccountingLinesBuilder.build(AccountingFile.PLANO,
                List.of(purchase(YA, 5, "LF", true)), accounts(), codes());
        List<AccountingLine> ds = AccountingLinesBuilder.build(AccountingFile.DS,
                List.of(purchase(YA, 5, "LF", true)), accounts(), codes());

        assertThat(plano.get(5).account()).isEqualTo("1630151500");
        assertThat(ds).extracting(AccountingLine::account).containsExactly("1305142500", "2420051600");
    }

    @Test
    void theDsHasTwoLinesWithTheInventoryValueAndTheDsVoucherCode() {
        List<AccountingLine> ds = AccountingLinesBuilder.build(AccountingFile.DS,
                List.of(purchase(YA, 6, "RP", false)), accounts(), codes());

        assertThat(ds).extracting(AccountingLine::value).containsExactly(d("12186476"), d("12186476"));
        assertThat(ds).extracting(AccountingLine::paymentForm).containsExactly("0", "112");
        assertThat(ds).extracting(AccountingLine::voucherCode).containsOnly(126);
        assertThat(ds).extracting(AccountingLine::idNumber).containsOnly("98346070");
        assertThat(ds.get(0).netKg()).isEqualByComparingTo("310.5");
        assertThat(ds.get(1).productCode()).isEqualTo("0");
    }

    @Test
    void buesacoTwoChangesOnlyTheSequenceSixOfArchPlano() {
        List<AccountingLine> plano = AccountingLinesBuilder.build(AccountingFile.PLANO,
                List.of(purchase(B2, 7, "LF", false)), accounts(), codes());

        assertThat(plano.get(5).account()).isEqualTo("1630950700");
        assertThat(plano.get(5).description()).isEqualTo("COMPRA CAFE");
        assertThat(plano.get(0).account()).isEqualTo("2420051600");
    }

    @Test
    void aSellerWithoutANumericCityGoesWithTheCostCenterEmptyAsAccess() {
        AccountingPurchase p = purchase(YA, 8, "RP", false);
        AccountingPurchase noCity = new AccountingPurchase(p.agencyId(), p.purchaseDate(), 8, "RP", false,
                p.productCode(), p.specialType(), p.sellerIdNumber(), p.registrarIdNumber(), null, p.netKg(),
                p.inventoryValue(), p.memberContribution(), p.coopDiscount(), p.withholding(), p.financialDiscount(),
                p.otherDiscounts(), p.netPayable(), p.withholdingPercentage());

        assertThat(AccountingLinesBuilder.build(AccountingFile.PLANO, List.of(noCity), accounts(), codes()).get(1)
                .costCenter()).isNull();
    }

    @Test
    void theBaseIsRoundedToThePesoHalfUp() {
        AccountingPurchase p = purchase(YA, 9, "RP", false);
        AccountingPurchase oddPercentage = new AccountingPurchase(p.agencyId(), p.purchaseDate(), 9, "RP", false,
                p.productCode(), p.specialType(), p.sellerIdNumber(), p.registrarIdNumber(), p.cityCode(), p.netKg(),
                p.inventoryValue(), p.memberContribution(), p.coopDiscount(), d("100"), p.financialDiscount(),
                p.otherDiscounts(), p.netPayable(), d("3"));

        assertThat(AccountingLinesBuilder.build(AccountingFile.PLANO, List.of(oddPercentage), accounts(), codes())
                .get(3).base()).isEqualByComparingTo("3333");
    }

    @Test
    void linesAreOrderedByAgencyDateInvoiceAndSequence() {
        AccountingPurchase later = purchase(YA, 20, "RP", false);
        AccountingPurchase earlier = new AccountingPurchase(YA, LocalDate.of(2026, 12, 4), 30, "RP", false,
                later.productCode(), "RN", "1", "2", "7", d("1"), d("100"), BigDecimal.ZERO, BigDecimal.ZERO,
                BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, d("100"), d("0.5"));
        AccountingPurchase otherAgency = purchase(B2, 1, "RP", false);

        List<AccountingLine> lines = AccountingLinesBuilder.build(AccountingFile.DS,
                List.of(later, otherAgency, earlier), accounts(), codes());

        assertThat(lines).extracting(l -> l.agency() + "|" + l.invoiceNumber() + "|" + l.sequence()).containsExactly(
                "BUESACO2 OCCIDENTE|1|1", "BUESACO2 OCCIDENTE|1|2", "YACUANQUER|30|1", "YACUANQUER|30|2",
                "YACUANQUER|20|1", "YACUANQUER|20|2");
    }
}
