package com.cafeoccidente.backend.accounting.dto;

/** Los dos archivos del contabilizado: ArchPlano (contable) y ArchPlanoDS (documento soporte). */
public enum AccountingFile {
    PLANO("ArchPlano"),
    DS("ArchPlanoDS");

    private final String sheetName;

    AccountingFile(String sheetName) {
        this.sheetName = sheetName;
    }

    /** Nombre de la hoja y del archivo, como los exporta Access (OutputTo). */
    public String sheetName() {
        return sheetName;
    }
}
