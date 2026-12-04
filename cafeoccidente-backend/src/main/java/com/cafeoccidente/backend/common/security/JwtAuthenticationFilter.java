package com.cafeoccidente.backend.common.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/** Filtro que intercepta cada request para validar el JWT y poblar el SecurityContext. */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    public JwtAuthenticationFilter(JwtService jwtService, UserDetailsService userDetailsService) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            UserDetails userDetails = jwtService.isValid(token) && SecurityContextHolder.getContext().getAuthentication() == null
                    ? findEnabledUser(jwtService.extractUsername(token), jwtService.extractTokenVersion(token),
                            jwtService.extractAgencyId(token))
                    : null;
            // Usuario borrado, desactivado o con la sesion cerrada (S6): el request sigue sin sesion (el login entra;
            // lo demas, 401).
            if (userDetails != null) {
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        }
        filterChain.doFilter(request, response);
    }

    /**
     * El usuario del token si sigue existiendo, activo y con la misma version de sesion (S6); si no, null y el token
     * deja de valer de inmediato.
     */
    private UserDetails findEnabledUser(String username, Integer tokenVersion, Long agencyId) {
        try {
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);
            boolean sameSession = userDetails instanceof SecurityUser user && tokenVersion != null
                    && tokenVersion == user.getUser().getTokenVersion();
            // 3-dic: la agencia del token tiene que estar entre las permitidas; si no, la sesion no vale.
            return userDetails.isEnabled() && sameSession ? ((SecurityUser) userDetails).withSessionAgency(agencyId) : null;
        } catch (UsernameNotFoundException ex) {
            return null;
        }
    }
}
