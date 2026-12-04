package com.cafeoccidente.backend.users.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * Edicion de un usuario por el Administrador (pedido del area, 3-dic): todos sus datos. La cedula vacia deja la que
 * tiene (los creados antes de V7 no tienen). Los nombres son los del tercero de su cedula (RN-07.5): si firstName
 * llega nulo no se tocan. La contrasena vacia no se cambia.
 */
public record UserUpdateRequest(
        @NotBlank @Size(max = 100) String username,
        @Size(max = 30) @Pattern(regexp = "^$|\\d+", message = "La cedula solo acepta numeros") String idNumber,
        @Size(max = 100) String firstName,
        @Size(max = 100) String secondName,
        @Size(max = 100) String lastName,
        @Size(max = 100) String secondLastName,
        @NotNull Long roleId,
        @NotNull Long agencyId,
        @NotNull Boolean active,
        @Pattern(regexp = "^$|" + UserRequest.PASSWORD_PATTERN, message = UserRequest.PASSWORD_MESSAGE)
                String password,
        /** Otras agencias en que puede trabajar (3-dic); null las deja como estan. */
        List<Long> allowedAgencyIds) {
}
