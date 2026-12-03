package com.cafeoccidente.backend.users.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.List;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** HU-08: alta de usuario (RF-07). La cedula es la del fiel de compra y tambien queda en terceros. */
public record UserRequest(
        @NotBlank String username,
        @NotBlank
                @Size(max = 30)
                @Pattern(regexp = "\\d+", message = "La cedula solo acepta numeros")
                String idNumber,
        @NotBlank
                @Pattern(
                        regexp = UserRequest.PASSWORD_PATTERN,
                        message = UserRequest.PASSWORD_MESSAGE)
                String password,
        @NotNull Long roleId,
        @NotNull Long agencyId,
        /** Otras agencias en que puede trabajar (3-dic); la asignada siempre queda. Se ignoran para el Administrador. */
        List<Long> allowedAgencyIds) {

    /** RN-07.1 con el minimo subido a 10 (pedido del area, 3-dic): letras y numeros. Las claves ya guardadas siguen sirviendo. */
    public static final String PASSWORD_PATTERN = "^(?=.*[A-Za-z])(?=.*\\d).{10,}$";
    public static final String PASSWORD_MESSAGE = "La contrasena debe tener minimo 10 caracteres y combinar letras y numeros";
}
