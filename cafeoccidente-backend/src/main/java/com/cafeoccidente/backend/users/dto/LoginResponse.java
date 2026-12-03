package com.cafeoccidente.backend.users.dto;

import com.cafeoccidente.backend.permissions.entity.Screen;
import java.util.List;

/**
 * Sesion abierta. Si el usuario tiene varias agencias y aun no escogio (3-dic), no hay token: {@code agencies} trae las
 * suyas para preguntar "¿En que agencia trabaja hoy?" y el login se repite con la escogida.
 */
public record LoginResponse(
        String token, String username, String roleName, Long agencyId, String agencyName, List<Screen> screens,
        List<AgencyOption> agencies) {
}
