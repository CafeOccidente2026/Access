package com.cafeoccidente.backend.users.service.impl;

import com.cafeoccidente.backend.common.security.CurrentAgencyProvider;
import com.cafeoccidente.backend.common.security.JwtService;
import com.cafeoccidente.backend.common.security.LoginThrottle;
import com.cafeoccidente.backend.common.security.SecurityUser;
import com.cafeoccidente.backend.users.dto.LoginRequest;
import com.cafeoccidente.backend.purchases.shared.entity.Agency;
import com.cafeoccidente.backend.permissions.entity.Screen;
import com.cafeoccidente.backend.users.dto.AgencyOption;
import com.cafeoccidente.backend.users.dto.LoginResponse;
import com.cafeoccidente.backend.users.service.AuthService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class AuthServiceImpl implements AuthService {

    static final String NOT_ALLOWED = "No tiene permitido trabajar en esa agencia";

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final LoginThrottle throttle;

    public AuthServiceImpl(AuthenticationManager authenticationManager, JwtService jwtService, LoginThrottle throttle) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.throttle = throttle;
    }

    @Override
    public LoginResponse login(LoginRequest request, String ip) {
        throttle.check(request.username(), ip);
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        } catch (BadCredentialsException e) {
            throttle.failed(request.username(), ip);
            throw e;
        }
        // Un usuario desactivado con la clave correcta no cuenta como fallo (sale por DisabledException).
        throttle.succeeded(request.username());
        SecurityUser user = (SecurityUser) authentication.getPrincipal();
        String roleName = user.getAuthorities().iterator().next().getAuthority().replace("ROLE_", "");
        List<Screen> screens = user.getScreens().stream().sorted().toList();
        if (user.isAdmin()) {
            // RN-05.1.5: el Administrador entra con la ultima agencia que uso y la cambia con su boton Agencias.
            Agency agency = CurrentAgencyProvider.workingAgency(user.getUser());
            return new LoginResponse(jwtService.generateToken(user), user.getUsername(), roleName, agency.getId(),
                    agency.getName(), screens, null);
        }
        // 3-dic: con una agencia entra directo; con varias, escoge en cada inicio de sesion.
        List<Agency> options = activeAllowed(user);
        Agency agency = chosen(options, request.agencyId(), user.getUser().getAgency());
        if (agency == null) {
            return new LoginResponse(null, user.getUsername(), roleName, null, null, List.of(),
                    options.stream().map(a -> new AgencyOption(a.getId(), a.getName())).toList());
        }
        return new LoginResponse(jwtService.generateToken(user, agency.getId()), user.getUsername(), roleName,
                agency.getId(), agency.getName(), screens, null);
    }

    /** Las agencias activas que le permitieron, por nombre (la asignada siempre esta). */
    private static List<Agency> activeAllowed(SecurityUser user) {
        Set<Agency> all = new HashSet<>(user.getUser().getAllowedAgencies());
        all.add(user.getUser().getAgency());
        return all.stream().filter(Agency::isActive).sorted(Comparator.comparing(Agency::getName)).toList();
    }

    /**
     * La agencia de la sesion, o null si hay que preguntar. Una agencia que no le permitieron es 403 aunque se manipule
     * la peticion. Si todas sus agencias estan inactivas, entra con la asignada, como antes.
     */
    private static Agency chosen(List<Agency> options, Long requested, Agency assigned) {
        if (requested != null) {
            return options.stream().filter(a -> a.getId().equals(requested)).findFirst()
                    .orElseThrow(() -> new AccessDeniedException(NOT_ALLOWED));
        }
        if (options.isEmpty()) {
            return assigned;
        }
        return options.size() == 1 ? options.get(0) : null;
    }
}
