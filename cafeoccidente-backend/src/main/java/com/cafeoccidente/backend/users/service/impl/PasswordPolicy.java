package com.cafeoccidente.backend.users.service.impl;

import com.cafeoccidente.backend.common.exception.BusinessRuleException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Reglas de la clave nueva que no caben en el patron del DTO (pedido del area, 3-dic): no puede ser el nombre de usuario
 * ni la cedula, ni la clave anterior del mismo usuario. Nunca se compara con las claves de otros usuarios: eso revelaria
 * que alguien la usa.
 */
@Component
public class PasswordPolicy {

    static final String SAME_AS_IDENTITY = "La contrasena no puede ser el nombre de usuario ni la cedula";
    static final String SAME_AS_PREVIOUS = "La nueva contrasena no puede ser igual a la anterior";

    private final PasswordEncoder passwordEncoder;

    public PasswordPolicy(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    /** {@code currentHash} nulo al crear el usuario. */
    public void check(String password, String username, String idNumber, String currentHash) {
        if (password.equalsIgnoreCase(username) || password.equals(idNumber)) {
            throw new BusinessRuleException(SAME_AS_IDENTITY);
        }
        if (currentHash != null && passwordEncoder.matches(password, currentHash)) {
            throw new BusinessRuleException(SAME_AS_PREVIOUS);
        }
    }
}
