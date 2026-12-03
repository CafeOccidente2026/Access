package com.cafeoccidente.backend.users.dto;

import jakarta.validation.constraints.NotBlank;

/** {@code agencyId}: la agencia escogida, si el usuario tiene varias (3-dic); null la primera vez. */
public record LoginRequest(@NotBlank String username, @NotBlank String password, Long agencyId) {
}
