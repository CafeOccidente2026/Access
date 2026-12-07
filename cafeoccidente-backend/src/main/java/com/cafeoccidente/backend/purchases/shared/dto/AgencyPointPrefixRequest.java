package com.cafeoccidente.backend.purchases.shared.dto;

import jakarta.validation.constraints.NotBlank;

/** 7-dic: el Administrador pone o cambia el prefijo del punto de una agencia (YA, PÑ, STM). */
public record AgencyPointPrefixRequest(@NotBlank String pointPrefix) {
}
