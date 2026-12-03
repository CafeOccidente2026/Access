package com.cafeoccidente.backend.users.dto;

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
        String secondLastName) {
}
