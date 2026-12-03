package com.cafeoccidente.backend.common.security;

import com.cafeoccidente.backend.permissions.entity.Screen;
import com.cafeoccidente.backend.users.entity.User;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

/** Adaptador entre la entidad User y el contrato de Spring Security. */
public class SecurityUser implements UserDetails {

    private final User user;
    private final Set<Screen> screens;
    /** Agencia escogida al iniciar sesion (3-dic); null si usa la asignada o es el Administrador. */
    private final Long sessionAgencyId;

    public SecurityUser(User user) {
        this(user, Set.of());
    }

    /** {@code screens}: los permisos vigentes del usuario (RF-02), leidos en cada request. */
    public SecurityUser(User user, Set<Screen> screens) {
        this(user, screens, null);
    }

    private SecurityUser(User user, Set<Screen> screens, Long sessionAgencyId) {
        this.user = user;
        this.screens = Set.copyOf(screens);
        this.sessionAgencyId = sessionAgencyId;
    }

    /**
     * La sesion con la agencia del token (3-dic), o null si no vale: una agencia que no le permitieron, o ninguna
     * teniendo varias. El Administrador sigue con su boton Agencias y no la lleva.
     */
    public SecurityUser withSessionAgency(Long agencyId) {
        if (isAdmin()) {
            return this;
        }
        Set<Long> allowed = user.allowedAgencyIds();
        if (agencyId != null) {
            return allowed.contains(agencyId) ? new SecurityUser(user, screens, agencyId) : null;
        }
        return allowed.size() == 1 ? this : null;
    }

    public Long getSessionAgencyId() {
        return sessionAgencyId;
    }

    public boolean isAdmin() {
        return Roles.ADMINISTRADOR.equals(user.getRole().getName());
    }

    public Long getUserId() {
        return user.getId();
    }

    /** El usuario tal como se leyo de la BD en este request (rol, agencia asignada y ultima agencia). */
    public User getUser() {
        return user;
    }

    public Set<Screen> getScreens() {
        return screens;
    }

    /** ROLE_<rol> mas SCREEN_<pantalla> por cada permiso vigente (Roles.ANNUL, etc.). */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        List<GrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_" + user.getRole().getName()));
        screens.forEach(screen -> authorities.add(new SimpleGrantedAuthority(Screen.AUTHORITY_PREFIX + screen.name())));
        return authorities;
    }

    @Override
    public String getPassword() {
        return user.getPasswordHash();
    }

    @Override
    public String getUsername() {
        return user.getUsername();
    }

    @Override
    public boolean isEnabled() {
        return user.isActive();
    }
}
