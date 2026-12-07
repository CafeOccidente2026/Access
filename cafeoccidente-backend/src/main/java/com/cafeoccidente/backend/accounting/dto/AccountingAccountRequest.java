package com.cafeoccidente.backend.accounting.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Lo que el Administrador cambia de una linea: de que valor sale, descripcion, cuenta, D/C y forma de pago. */
public record AccountingAccountRequest(
        @NotBlank @Pattern(regexp = "VR_INVENTARIO|APORTE_SOCIO|DESCUENTO_COOP|RETEFUENTE|DESCUENTO_FRO|NETO_A_PAGAR"
                + "|OTROS_DESCUENTOS") String concept,
        @NotBlank @Size(max = 60) String description,
        @NotBlank @Pattern(regexp = "\\d{1,20}") String account,
        @NotBlank @Pattern(regexp = "[DC]") String debitCredit,
        @NotNull @Size(max = 10) String paymentForm) {
}
