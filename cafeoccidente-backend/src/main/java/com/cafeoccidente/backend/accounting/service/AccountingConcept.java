package com.cafeoccidente.backend.accounting.service;

import com.cafeoccidente.backend.accounting.dto.AccountingPurchase;
import java.math.BigDecimal;
import java.util.function.Function;

/** De que valor de la compra sale cada linea (cuentas_contabilizado.concepto), como las consultas del central. */
public enum AccountingConcept {
    VR_INVENTARIO(AccountingPurchase::inventoryValue),
    APORTE_SOCIO(AccountingPurchase::memberContribution),
    DESCUENTO_COOP(AccountingPurchase::coopDiscount),
    RETEFUENTE(AccountingPurchase::withholding),
    DESCUENTO_FRO(AccountingPurchase::financialDiscount),
    NETO_A_PAGAR(AccountingPurchase::netPayable),
    OTROS_DESCUENTOS(AccountingPurchase::otherDiscounts);

    private final Function<AccountingPurchase, BigDecimal> value;

    AccountingConcept(Function<AccountingPurchase, BigDecimal> value) {
        this.value = value;
    }

    public BigDecimal valueOf(AccountingPurchase purchase) {
        BigDecimal v = value.apply(purchase);
        return v == null ? BigDecimal.ZERO : v;
    }
}
