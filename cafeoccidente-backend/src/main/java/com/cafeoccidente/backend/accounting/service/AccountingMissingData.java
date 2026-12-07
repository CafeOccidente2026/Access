package com.cafeoccidente.backend.accounting.service;

import com.cafeoccidente.backend.accounting.dto.AccountingFile;
import com.cafeoccidente.backend.accounting.dto.AccountingPurchase;
import com.cafeoccidente.backend.accounting.dto.PendingPurchase;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * Lo que le falta a cada agencia para contabilizarse (pedido del area, 7-dic): una agencia con algo faltante queda
 * fuera (sus compras siguen en 0) y sale en el aviso con el motivo y cuantas compras; las demas se contabilizan.
 * Solo miran las compras validas: una agencia que solo tiene anuladas en 0 no necesita nada (se marcan sin lineas).
 */
public final class AccountingMissingData {

    private AccountingMissingData() {
    }

    /**
     * agencyId -> motivos, en orden fijo. completeCodes: agencias con todos sus codigos; types: "PLANO|RP"... de las
     * cuentas configuradas.
     */
    public static Map<Long, List<String>> reasons(List<PendingPurchase> valid, Set<Long> completeCodes,
            Set<String> types) {
        Map<Long, List<PendingPurchase>> byAgency = valid.stream()
                .collect(Collectors.groupingBy(p -> p.purchase().agencyId(), LinkedHashMap::new, Collectors.toList()));
        Map<Long, List<String>> result = new LinkedHashMap<>();
        byAgency.forEach((agency, list) -> {
            List<String> reasons = new ArrayList<>();
            if (!completeCodes.contains(agency)) {
                reasons.add("faltan sus códigos contables (Contabilizado, Códigos por agencia)");
            }
            AccountingPurchase first = list.get(0).purchase();
            if (first.withholdingPercentage() == null || first.withholdingPercentage().signum() <= 0) {
                reasons.add("falta el porcentaje de retención en su Registro de Control");
            }
            List<PendingPurchase> noRegistrar = list.stream().filter(p -> isBlank(p.purchase().registrarIdNumber()))
                    .toList();
            if (!noRegistrar.isEmpty()) {
                reasons.add("falta la cédula de quien registró en " + purchases(noRegistrar.size()) + " (usuario "
                        + noRegistrar.stream().map(PendingPurchase::registrarUsername)
                                .collect(Collectors.toCollection(TreeSet::new)).stream()
                                .collect(Collectors.joining(", ")) + "; póngala en Usuarios)");
            }
            List<PendingPurchase> noProduct = list.stream().filter(p -> isBlank(p.purchase().productCode())).toList();
            if (!noProduct.isEmpty()) {
                reasons.add("falta el producto en " + purchases(noProduct.size()) + " ("
                        + (noProduct.size() == 1 ? "factura " : "facturas ")
                        + noProduct.stream().map(p -> String.valueOf(p.purchase().invoiceNumber()))
                                .collect(Collectors.joining(", ")) + ")");
            }
            Set<String> noAccounts = new TreeSet<>();
            for (PendingPurchase p : list) {
                for (AccountingFile file : AccountingFile.values()) {
                    if (!types.contains(file.name() + "|" + p.purchase().accountType())) {
                        noAccounts.add(file.sheetName() + " " + p.purchase().accountType());
                    }
                }
            }
            if (!noAccounts.isEmpty()) {
                reasons.add("faltan las cuentas de " + String.join(", ", noAccounts) + " (Contabilizado, Cuentas)");
            }
            if (!reasons.isEmpty()) {
                result.put(agency, reasons);
            }
        });
        return result;
    }

    /** "No se contabilizaron las compras de: Buesaco 2 (3 compras): motivo; motivo. Otra (1 compra): motivo." */
    public static String warning(Map<Long, List<String>> reasons, List<PendingPurchase> valid) {
        if (reasons.isEmpty()) {
            return null;
        }
        Map<String, String> byName = new TreeMap<>();
        reasons.forEach((agency, list) -> {
            List<PendingPurchase> own = valid.stream().filter(p -> p.purchase().agencyId().equals(agency)).toList();
            byName.put(own.get(0).agencyName(), own.get(0).agencyName() + " (" + purchases(own.size()) + "): "
                    + String.join("; ", list) + ".");
        });
        return "No se contabilizaron las compras de: " + String.join(" ", byName.values());
    }

    private static String purchases(long n) {
        return n + (n == 1 ? " compra" : " compras");
    }

    private static boolean isBlank(String text) {
        return text == null || text.isBlank();
    }
}
