package com.cafeoccidente.backend.users.dto;

import java.util.List;

/** Los nombres vienen del tercero de su cedula (RN-07.5); nulos si no tiene. */
public record UserResponse(
        Long id,
        String username,
        String idNumber,
        boolean active,
        Long roleId,
        String roleName,
        Long agencyId,
        String agencyName,
        String firstName,
        String secondName,
        String lastName,
        String secondLastName,
        /** Agencias en que puede trabajar (3-dic), con la asignada; los nombres van al historial. */
        List<Long> allowedAgencyIds,
        String allowedAgencies) {
}
