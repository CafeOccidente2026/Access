package com.cafeoccidente.backend.accounting;

import static org.assertj.core.api.Assertions.assertThat;

import com.cafeoccidente.backend.accounting.dto.AccountingFile;
import com.cafeoccidente.backend.accounting.dto.AccountingPurchase;
import com.cafeoccidente.backend.accounting.entity.AgencyAccountingCode;
import com.cafeoccidente.backend.accounting.repository.AccountingAccountRepository;
import com.cafeoccidente.backend.accounting.repository.AgencyAccountingCodeRepository;
import com.cafeoccidente.backend.accounting.service.AccountingLinesBuilder;
import com.cafeoccidente.backend.accounting.service.AccountingWorkbookWriter;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.dhatim.fastexcel.reader.Cell;
import org.dhatim.fastexcel.reader.CellType;
import org.dhatim.fastexcel.reader.ReadableWorkbook;
import org.dhatim.fastexcel.reader.Row;
import org.dhatim.fastexcel.reader.Sheet;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Prueba de aceptacion de RF-29 (7-dic): con las compras del Access central (compras_central.csv), la web arma
 * ArchPlano.xlsx y ArchPlanoDS.xlsx iguales a los que genero Access, celda por celda (valor y tipo), comparando por
 * (Agencia, Factura, Secuencia), con las cuentas y codigos de V41. Dos juegos de ejemplos: 4 al 6-dic (251 compras de
 * seco y pasilla RP, 3 anuladas) y 13 al 19-jun (143 de cafe verde). Datos reales: las carpetas estan fuera del
 * repositorio (CONTABILIZADO_PRUEBA); sin ellas la prueba se salta (CI).
 * La retencion usa el 0,5 que tiene fijo el central (asi se generaron los ejemplos); la web lo toma del Registro de
 * Control. La ciudad del tercero sale de los Asociados de los puntos (terceros.ciudad); las compras de un vendedor sin
 * ciudad conocida no se comparan en el CCosto de su Secuencia 2 y se listan.
 */
@SpringBootTest
class AccountingAcceptanceTest {

    private static final Path ROOT = Path.of(System.getenv().getOrDefault("CONTABILIZADO_PRUEBA",
            "C:/Users/Usuario/Documents/contabilizado"));

    @Autowired
    private AccountingAccountRepository accounts;
    @Autowired
    private AgencyAccountingCodeRepository codes;

    @ParameterizedTest
    @CsvSource({"prueba-aceptacion, 251", "cafe-verde, 143"})
    void theFilesAreTheSameAsAccess(String example, int purchaseCount) throws IOException {
        Path folder = ROOT.resolve(example);
        Path csv = folder.resolve("compras_central.csv");
        Assumptions.assumeTrue(Files.exists(csv), "Sin los datos del central en " + folder + ": se salta");
        Map<String, AgencyAccountingCode> byName = codes.findAll().stream()
                .filter(c -> c.getFileAgencyName() != null)
                .collect(Collectors.toMap(AgencyAccountingCode::getFileAgencyName, Function.identity()));
        Map<Long, AgencyAccountingCode> byId = codes.findAll().stream()
                .collect(Collectors.toMap(AgencyAccountingCode::getAgencyId, Function.identity()));
        List<String> withoutCity = new ArrayList<>();
        List<AccountingPurchase> purchases = readPurchases(csv, byName, withoutCity);
        assertThat(purchases).hasSize(purchaseCount);

        List<String> problems = new ArrayList<>();
        for (AccountingFile file : AccountingFile.values()) {
            byte[] generated = AccountingWorkbookWriter.workbook(file,
                    AccountingLinesBuilder.build(file, purchases, accounts.findAll(), byId));
            Map<String, Map<String, String>> expected;
            try (InputStream access = Files.newInputStream(folder.resolve(file.sheetName() + ".xlsx"))) {
                expected = read(access, file, problems);
            }
            Map<String, Map<String, String>> actual = read(new ByteArrayInputStream(generated), file, problems);
            compare(file, expected, actual, withoutCity, problems);
        }
        System.out.println("Vendedores sin ciudad conocida (CCosto de la Sec 2 no comparado): " + withoutCity);
        assertThat(problems).as(String.join("\n", problems)).isEmpty();
    }

    private static List<AccountingPurchase> readPurchases(Path csv, Map<String, AgencyAccountingCode> byName,
            List<String> withoutCity) throws IOException {
        List<String> lines = Files.readAllLines(csv, StandardCharsets.UTF_8);
        List<String> header = List.of(lines.get(0).split(","));
        List<AccountingPurchase> purchases = new ArrayList<>();
        for (String line : lines.subList(1, lines.size())) {
            String[] v = line.split(",", -1);
            Map<String, String> r = new LinkedHashMap<>();
            for (int i = 0; i < header.size(); i++) {
                r.put(header.get(i), v[i]);
            }
            if (r.get("ciudad_tercero").isBlank()) {
                withoutCity.add("S:" + r.get("agencia") + "|S:" + r.get("factura"));
            }
            purchases.add(new AccountingPurchase(byName.get(r.get("agencia")).getAgencyId(),
                    LocalDate.parse(r.get("fecha_compra")), Integer.parseInt(r.get("factura")), r.get("fondo"),
                    dec(r.get("kilos_verdes")).signum() > 0, r.get("cod_prod"), r.get("especial"), r.get("cedula"),
                    r.get("fiel"), r.get("ciudad_tercero"), kilos(r.get("kilos_netos")), dec(r.get("vr_inventario")),
                    dec(r.get("aporte_socio")), dec(r.get("descuento_coop")), dec(r.get("retefuente")),
                    dec(r.get("descuento_fro")), dec(r.get("otrosdescuentos")), dec(r.get("neto_a_pagar")),
                    new BigDecimal("0.5")));
        }
        return purchases;
    }

    /** Access guarda los kilos en Double (868.4000000000001); la web, con 2 decimales (Q3). */
    private static BigDecimal kilos(String v) {
        return dec(v).setScale(2, java.math.RoundingMode.HALF_UP);
    }

    private static BigDecimal dec(String v) {
        return v == null || v.isBlank() ? BigDecimal.ZERO : new BigDecimal(v);
    }

    /** (Agencia|Factura|Secuencia) -> columna -> "N:valor" (numero), "S:texto" o "" (vacia). */
    private static Map<String, Map<String, String>> read(InputStream in, AccountingFile file, List<String> problems)
            throws IOException {
        Map<String, Map<String, String>> rows = new TreeMap<>();
        try (ReadableWorkbook wb = new ReadableWorkbook(in)) {
            Sheet sheet = wb.getFirstSheet();
            if (!sheet.getName().equals(file.sheetName())) {
                problems.add(file + ": la hoja se llama " + sheet.getName());
            }
            List<Row> all = sheet.read();
            List<String> header = new ArrayList<>();
            all.get(0).forEach(c -> header.add(c.getText()));
            for (Row row : all.subList(1, all.size())) {
                Map<String, String> cells = new LinkedHashMap<>();
                for (int i = 0; i < header.size(); i++) {
                    cells.put(header.get(i), text(row.getCellCount() > i ? row.getCell(i) : null));
                }
                String key = cells.get("Agencia") + "|" + cells.get("Factura") + "|" + cells.get("Secuencia");
                if (rows.put(key, cells) != null) {
                    problems.add(file + ": fila repetida " + key);
                }
            }
            rows.put("#encabezado", header.stream().collect(Collectors.toMap(h -> h, h -> h, (a, b) -> a,
                    LinkedHashMap::new)));
        }
        return rows;
    }

    private static String text(Cell cell) {
        if (cell == null || cell.getType() == CellType.EMPTY) {
            return "";
        }
        if (cell.getType() == CellType.NUMBER) {
            return "N:" + cell.asNumber().stripTrailingZeros().toPlainString();
        }
        return "S:" + cell.getText();
    }

    private static void compare(AccountingFile file, Map<String, Map<String, String>> expected,
            Map<String, Map<String, String>> actual, List<String> withoutCity, List<String> problems) {
        if (!List.copyOf(expected.get("#encabezado").keySet()).equals(List.copyOf(actual.get("#encabezado").keySet()))) {
            problems.add(file + ": encabezados distintos " + expected.get("#encabezado").keySet() + " vs "
                    + actual.get("#encabezado").keySet());
        }
        for (String key : expected.keySet()) {
            if (!actual.containsKey(key)) {
                problems.add(file + ": falta la fila " + key);
            }
        }
        for (String key : actual.keySet()) {
            if (!expected.containsKey(key)) {
                problems.add(file + ": sobra la fila " + key);
                continue;
            }
            Map<String, String> e = expected.get(key);
            Map<String, String> a = actual.get(key);
            for (String column : e.keySet()) {
                if (e.get(column).equals(a.get(column))) {
                    continue;
                }
                boolean cityUnknown = column.equals("CCosto") && key.endsWith("|N:2")
                        && withoutCity.contains(key.substring(0, key.length() - "|N:2".length()));
                if (!cityUnknown) {
                    problems.add(file + " " + key + " " + column + ": Access=" + e.get(column) + " web="
                            + a.get(column));
                }
            }
        }
    }
}
