package com.cafeoccidente.backend.common.config;

import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Solo pruebas (7-dic, V40): las agencias de la semilla no tienen remisiones de Access, asi que V40 no les pone
 * prefijo_punto y sin el no se numeran remisiones ni anuncios. Aqui reciben el de su Registro de Control sin el "SD"
 * (SDBU -> BU). La app nunca adivina el prefijo: esto no esta en el codigo de produccion.
 */
public class TestPointPrefixes implements ApplicationListener<ApplicationStartedEvent> {

    @Override
    public void onApplicationEvent(ApplicationStartedEvent event) {
        // Las pruebas web (@WebMvcTest) no tienen base de datos.
        event.getApplicationContext().getBeanProvider(JdbcTemplate.class).ifAvailable(jdbc -> jdbc.update("UPDATE agencias a"
                + " SET prefijo_punto = substring(r.prefijo FROM 3) FROM registros_control r"
                + " WHERE r.agencia_id = a.id AND r.activo AND a.prefijo_punto IS NULL AND r.prefijo ~ '^SD[A-Z]{1,5}$'"));
    }
}
