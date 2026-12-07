package com.cafeoccidente.backend.accounting.service;

import com.cafeoccidente.backend.accounting.dto.AccountingFile;
import com.cafeoccidente.backend.accounting.dto.AccountingLine;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import org.dhatim.fastexcel.Workbook;
import org.dhatim.fastexcel.Worksheet;

/**
 * ArchPlano.xlsx y ArchPlanoDS.xlsx con las columnas, nombres, orden y tipos de los que exporta Access (OutputTo
 * ExcelWorkbook): numeros como numero, Mes/dia/fecha/Factura/cuenta como texto, Kilos con #,##0.00.
 */
public final class AccountingWorkbookWriter {

    static final List<String> PLANO_COLUMNS = List.of("Secuencia", "Agencia", "Año", "Mes", "dia", "fecha", "Cod_Prod",
            "Linea", "Grupo", "Producto", "Factura", "Especial", "Cedula", "Kilos_Netos", "Valor", "base", "CCosto",
            "SCCosto", "Descripcion", "CodVend", "CodCiudad", "CodBodega", "cuenta", "DebCred", "TipoComp", "CodComp",
            "Forma_de_Pago");
    private static final List<String> DS_EXTRA = List.of("NumCheq", "DCTO3");
    private static final String KILOS_FORMAT = "#,##0.00";

    private AccountingWorkbookWriter() {
    }

    public static byte[] workbook(AccountingFile file, List<AccountingLine> lines) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        // La hoja se cierra antes que el libro (try-with-resources cierra en orden inverso).
        try (Workbook wb = new Workbook(out, "CafeOccidente", "1.0");
                Worksheet ws = wb.newWorksheet(file.sheetName())) {
            List<String> headers = file == AccountingFile.DS
                    ? Stream.concat(PLANO_COLUMNS.stream(), DS_EXTRA.stream()).toList()
                    : PLANO_COLUMNS;
            for (int c = 0; c < headers.size(); c++) {
                ws.value(0, c, headers.get(c));
                ws.style(0, c).bold().set();
            }
            int r = 1;
            for (AccountingLine l : lines) {
                row(ws, r++, l, file);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return out.toByteArray();
    }

    private static void row(Worksheet ws, int r, AccountingLine l, AccountingFile file) {
        int c = 0;
        ws.value(r, c++, l.sequence());
        ws.value(r, c++, l.agency());
        ws.value(r, c++, l.date().getYear());
        ws.value(r, c++, String.format("%02d", l.date().getMonthValue()));
        ws.value(r, c++, String.format("%02d", l.date().getDayOfMonth()));
        ws.value(r, c++, String.format("%04d%02d%02d", l.date().getYear(), l.date().getMonthValue(),
                l.date().getDayOfMonth()));
        ws.value(r, c++, l.productCode());
        number(ws, r, c++, l.productLine());
        number(ws, r, c++, l.productGroup());
        number(ws, r, c++, l.product());
        ws.value(r, c++, String.valueOf(l.invoiceNumber()));
        ws.value(r, c++, l.specialType());
        idNumber(ws, r, c++, l.idNumber());
        ws.value(r, c, plain(l.netKg()));
        ws.style(r, c++).format(KILOS_FORMAT).set();
        ws.value(r, c++, plain(l.value()));
        ws.value(r, c++, plain(l.base()));
        number(ws, r, c++, l.costCenter());
        number(ws, r, c++, l.subCostCenter());
        ws.value(r, c++, l.description());
        number(ws, r, c++, l.sellerCode());
        number(ws, r, c++, l.cityCode());
        number(ws, r, c++, l.warehouseCode());
        ws.value(r, c++, l.account());
        ws.value(r, c++, l.debitCredit());
        ws.value(r, c++, l.voucherType());
        number(ws, r, c++, l.voucherCode());
        ws.value(r, c++, l.paymentForm());
        if (file == AccountingFile.DS) {
            ws.value(r, c++, 0);
            ws.value(r, c, 0);
        }
    }

    /** Vacio cuando no hay valor (Linea, Grupo y Producto de las lineas sin producto; CCosto sin ciudad). */
    private static void number(Worksheet ws, int r, int c, Integer value) {
        if (value != null) {
            ws.value(r, c, value);
        }
    }

    /** La cedula va como numero (Access la guarda numerica); una con letras o guion, como texto. */
    private static void idNumber(Worksheet ws, int r, int c, String idNumber) {
        if (idNumber == null || idNumber.isBlank()) {
            return;
        }
        String trimmed = idNumber.trim();
        if (trimmed.matches("\\d{1,15}")) {
            ws.value(r, c, Long.valueOf(trimmed));
        } else {
            ws.value(r, c, trimmed);
        }
    }

    private static BigDecimal plain(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value.stripTrailingZeros();
    }

    /** El .zip que baja el Administrador: los dos archivos con los nombres de Access. */
    public static byte[] zip(byte[] plano, byte[] ds) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (ZipOutputStream zip = new ZipOutputStream(out)) {
            entry(zip, AccountingFile.PLANO.sheetName() + ".xlsx", plano);
            entry(zip, AccountingFile.DS.sheetName() + ".xlsx", ds);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return out.toByteArray();
    }

    private static void entry(ZipOutputStream zip, String name, byte[] content) throws IOException {
        zip.putNextEntry(new ZipEntry(name));
        zip.write(content);
        zip.closeEntry();
    }
}
