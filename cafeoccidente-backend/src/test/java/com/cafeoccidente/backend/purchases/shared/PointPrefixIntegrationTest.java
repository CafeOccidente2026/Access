package com.cafeoccidente.backend.purchases.shared;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.cafeoccidente.backend.common.exception.BusinessRuleException;
import com.cafeoccidente.backend.purchases.shared.dto.AgencyPointPrefixRequest;
import com.cafeoccidente.backend.purchases.shared.dto.AgencyResponse;
import com.cafeoccidente.backend.purchases.shared.service.AgencyService;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

/**
 * 7-dic (V40): el prefijo del punto sale de las remisiones de Access (el mas usado, sin importar mayusculas ni el
 * espacio: "pa 2917" es PA) y el Administrador lo puede cambiar en Usuarios > Agencias. Transaccional.
 */
@SpringBootTest
@Transactional
@SuppressWarnings("null")
class PointPrefixIntegrationTest {

    @Autowired
    private JdbcTemplate jdbc;
    @Autowired
    private AgencyService agencies;

    private Long agency;
    private Long rp;
    private Long user;

    @BeforeEach
    void anAgencyWithoutAccessRemissions() {
        agency = jdbc.queryForObject("INSERT INTO agencias (nombre, activa) VALUES ('Prueba prefijo 7-dic', true)"
                + " RETURNING id", Long.class);
        rp = jdbc.queryForObject("SELECT id FROM fondos WHERE codigo = 'RP'", Long.class);
        user = jdbc.queryForObject("SELECT min(id) FROM usuarios", Long.class);
    }

    private void accessRemittance(String number) {
        jdbc.update("INSERT INTO remesas (agencia_id, fondo_id, numero_remesa, cantidad_empaques, tipo_empaque, estado,"
                + " creado_por_usuario_id, creado_en, de_access) VALUES (?, ?, ?, 1, 'USADO', 'VIGENTE', ?, now(), true)",
                agency, rp, number, user);
    }

    private String fromAccess() {
        return jdbc.queryForObject("SELECT prefijo_punto_de_access(?)", String.class, agency);
    }

    @Test
    void theMostUsedAccessPrefixWinsIgnoringCaseAndSpaces() {
        accessRemittance("pa 2917");
        accessRemittance("PA2916");
        accessRemittance("P2900");
        accessRemittance("2901");

        assertThat(fromAccess()).isEqualTo("PA");
    }

    @Test
    void elPenolKeepsItsEnye() {
        accessRemittance("PÑ0707");
        accessRemittance("pñ0706");
        accessRemittance("0705");

        assertThat(fromAccess()).isEqualTo("PÑ");
    }

    @Test
    void withoutAccessRemissionsThereIsNoPrefix() {
        assertThat(fromAccess()).isNull();
    }

    @Test
    void theAdministratorSetsThePrefixAndTheStoredAnnouncementsFollowIt() {
        String seller = jdbc.queryForObject("SELECT min(identificacion) FROM terceros", String.class);
        Long future = jdbc.queryForObject("INSERT INTO compras_anunciadas (creado_en, agencia_id, numero_anuncio,"
                + " fecha_anuncio, cedula, nombres, tipo, direccion, especial, kilos, saldo, fecha_entrega, pr_alm_sana,"
                + " pr_alm_defec, bonificacion, costos, pr_inc_calidad, pr_base_cps, creado_por_usuario_id) VALUES (now(),"
                + " ?, 'SDXX-4556', CURRENT_DATE, ?, 'PRUEBA', 'C', 'VEREDA', 'RN', ?, ?, CURRENT_DATE + 30, 9100, 6000,"
                + " 30, 692, 0, 1500000, ?) RETURNING id", Long.class, agency, seller, BigDecimal.TEN, BigDecimal.TEN, user);

        AgencyResponse response = agencies.updatePointPrefix(agency, new AgencyPointPrefixRequest(" stm "));

        assertThat(response.pointPrefix()).isEqualTo("STM");
        assertThat(agencies.list()).filteredOn(a -> a.id().equals(agency))
                .extracting(AgencyResponse::pointPrefix).containsExactly("STM");
        assertThat(jdbc.queryForObject("SELECT numero_anuncio FROM compras_anunciadas WHERE id = ?", String.class,
                future)).isEqualTo("STM4556");

        agencies.updatePointPrefix(agency, new AgencyPointPrefixRequest("SM"));
        assertThat(jdbc.queryForObject("SELECT numero_anuncio FROM compras_anunciadas WHERE id = ?", String.class,
                future)).isEqualTo("SM4556");
    }

    @Test
    void thePrefixIsOneToFiveLetters() {
        assertThatThrownBy(() -> agencies.updatePointPrefix(agency, new AgencyPointPrefixRequest("YA1")))
                .isInstanceOf(BusinessRuleException.class).hasMessageContaining("de 1 a 5 letras");
        assertThatThrownBy(() -> agencies.updatePointPrefix(agency, new AgencyPointPrefixRequest("ABCDEF")))
                .isInstanceOf(BusinessRuleException.class);
    }
}
