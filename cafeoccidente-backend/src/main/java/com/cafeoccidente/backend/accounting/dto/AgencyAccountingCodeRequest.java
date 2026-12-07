package com.cafeoccidente.backend.accounting.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/** Codigos de una agencia; cuenta y descripcion de la Secuencia 6 son opcionales (excepcion de Buesaco 2). */
public record AgencyAccountingCodeRequest(
        @NotBlank @Size(max = 60) String fileAgencyName,
        @NotNull @PositiveOrZero Integer costCenter,
        @NotNull @PositiveOrZero Integer subCostCenter,
        @NotNull @PositiveOrZero Integer sellerCode,
        @NotNull @PositiveOrZero Integer cityCode,
        @NotNull @PositiveOrZero Integer warehouseCode,
        @NotBlank @Size(max = 2) String voucherType,
        @NotNull @PositiveOrZero Integer voucherCode,
        @NotNull @PositiveOrZero Integer supportVoucherCode,
        @Pattern(regexp = "\\d{0,20}") String sequenceSixAccount,
        @Size(max = 60) String sequenceSixDescription) {
}
