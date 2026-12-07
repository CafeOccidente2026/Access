package com.cafeoccidente.backend.accounting;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.cafeoccidente.backend.accounting.service.AccountingService;
import com.cafeoccidente.backend.common.exception.BusinessRuleException;
import com.cafeoccidente.backend.common.security.Roles;
import com.cafeoccidente.backend.common.security.SecurityUser;
import com.cafeoccidente.backend.purchases.drycoffee.dto.DryCoffeePurchaseRequest;
import com.cafeoccidente.backend.purchases.drycoffee.service.DryCoffeePurchaseService;
import com.cafeoccidente.backend.purchases.greencoffee.dto.GreenCoffeePurchaseRequest;
import com.cafeoccidente.backend.purchases.greencoffee.service.GreenCoffeePurchaseService;
import com.cafeoccidente.backend.purchases.husk.dto.HuskPurchaseRequest;
import com.cafeoccidente.backend.purchases.husk.service.HuskPurchaseService;
import com.cafeoccidente.backend.purchases.shared.dto.PurchasePaymentRequest;
import com.cafeoccidente.backend.purchases.shared.repository.AgencyRepository;
import com.cafeoccidente.backend.users.entity.User;
import com.cafeoccidente.backend.users.repository.RoleRepository;
import com.cafeoccidente.backend.users.repository.UserRepository;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;

/**
 * 7-dic: la cedula de quien registra (V41, trigger) nunca impide guardar una compra. Un usuario sin cedula (como
 * admin) registra seco, pasilla y verde por los servicios reales: las tres se guardan con cedula_registro vacia y el
 * Contabilizado las avisa sin contabilizar nada. Transaccional.
 */
@SpringBootTest
@Transactional
@SuppressWarnings("null")
class RegistrarIdNumberIntegrationTest {

    private static final String SELLER = "990029101";
    private static final long AGENCY = 1L;

    @Autowired
    private DryCoffeePurchaseService dry;
    @Autowired
    private GreenCoffeePurchaseService green;
    @Autowired
    private HuskPurchaseService husk;
    @Autowired
    private AccountingService accounting;
    @Autowired
    private UserRepository users;
    @Autowired
    private RoleRepository roles;
    @Autowired
    private AgencyRepository agencies;
    @Autowired
    private JdbcTemplate jdbc;

    private Long rp;
    private String username;

    @BeforeEach
    void anAdministratorWithoutIdNumberAndAPointWithAnnouncements() {
        User user = new User();
        user.setUsername("prueba_sin_cedula");
        user.setPasswordHash("x");
        user.setRole(roles.findByName(Roles.ADMINISTRADOR).orElseThrow());
        user.setAgency(agencies.findById(AGENCY).orElseThrow());
        User saved = users.save(user);
        assertThat(saved.getIdNumber()).isNull();
        username = saved.getUsername();
        SecurityUser principal = new SecurityUser(saved);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));

        rp = jdbc.queryForObject("SELECT id FROM fondos WHERE codigo = 'RP'", Long.class);
        for (String special : new String[] {"RN", "CV", "PASILLA"}) {
            Long id = jdbc.queryForObject("INSERT INTO anuncios (fecha_anuncio, pr_base_cps, pr_alm_defec, sobrepr_carga_esp,"
                    + " pr_inc_calidad, fondo_id, especial, activo) VALUES (CURRENT_DATE, 1546900, 6000, 80000, 50, ?, ?, true)"
                    + " RETURNING id", Long.class, rp, special);
            jdbc.update("INSERT INTO anuncios_agencias (agencia_id, anuncio_id, numero_anuncio, fecha_asignacion)"
                    + " SELECT ?, ?, COALESCE(MAX(numero_anuncio), 0) + 1, CURRENT_DATE FROM anuncios_agencias WHERE agencia_id = ?",
                    AGENCY, id, AGENCY);
        }
        jdbc.update("UPDATE registros_control SET peso_tot_alm_cv = 140, peso_tot_pasilla_cv = 12.5, peso_alm_sana_cv = 186.18"
                + " WHERE agencia_id = ? AND activo", AGENCY);
        jdbc.update("INSERT INTO terceros (identificacion, primer_nombre, primer_apellido, agencia_id, direccion, telefono,"
                + " tipo, asociacion) VALUES (?, 'PRUEBA', 'SINCEDULA', ?, 'VEREDA', '3001112233', 'C', false)", SELLER, AGENCY);
        for (String table : List.of("compras_cafe_seco", "compras_cafe_verde", "compras_pasilla")) {
            jdbc.update("UPDATE " + table + " SET contab = true WHERE NOT contab");
        }
    }

    @AfterEach
    void signOut() {
        SecurityContextHolder.clearContext();
    }

    private static PurchasePaymentRequest cash(BigDecimal net) {
        return new PurchasePaymentRequest(net, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, null);
    }

    private Long dryPurchase() {
        DryCoffeePurchaseRequest request = new DryCoffeePurchaseRequest(rp, "RN", SELLER, null, null, 5,
                new BigDecimal("1000"), BigDecimal.ZERO, new BigDecimal("200"), new BigDecimal("10"), BigDecimal.ZERO,
                BigDecimal.ZERO, BigDecimal.ZERO, null);
        BigDecimal net = dry.preview(request).netToPay();
        return dry.create(new DryCoffeePurchaseRequest(rp, "RN", SELLER, null, null, 5, new BigDecimal("1000"),
                BigDecimal.ZERO, new BigDecimal("200"), new BigDecimal("10"), BigDecimal.ZERO, BigDecimal.ZERO,
                BigDecimal.ZERO, cash(net))).id();
    }

    private Long greenPurchase() {
        GreenCoffeePurchaseRequest request = new GreenCoffeePurchaseRequest(rp, SELLER, null, null, 5,
                new BigDecimal("1000"), BigDecimal.ZERO, BigDecimal.ZERO, new BigDecimal("12000"), BigDecimal.ZERO,
                BigDecimal.ZERO, null);
        BigDecimal net = green.preview(request).netToPay();
        return green.create(new GreenCoffeePurchaseRequest(rp, SELLER, null, null, 5, new BigDecimal("1000"),
                BigDecimal.ZERO, BigDecimal.ZERO, new BigDecimal("12000"), BigDecimal.ZERO, BigDecimal.ZERO,
                cash(net))).id();
    }

    private Long huskPurchase() {
        HuskPurchaseRequest request = new HuskPurchaseRequest(rp, SELLER, null, null, new BigDecimal("200"), 5,
                new BigDecimal("1000"), BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, null);
        BigDecimal net = husk.preview(request).netToPay();
        return husk.create(new HuskPurchaseRequest(rp, SELLER, null, null, new BigDecimal("200"), 5,
                new BigDecimal("1000"), BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, cash(net))).id();
    }

    private String registrar(String table, Long id) {
        return jdbc.queryForObject("SELECT COALESCE(cedula_registro, '(vacia)') FROM " + table + " WHERE id = ?",
                String.class, id);
    }

    @Test
    void aUserWithoutIdNumberSavesTheThreeKindsAndTheAccountingReportsThem() {
        Long dryId = dryPurchase();
        Long huskId = huskPurchase();
        Long greenId = greenPurchase();

        assertThat(registrar("compras_cafe_seco", dryId)).isEqualTo("(vacia)");
        assertThat(registrar("compras_pasilla", huskId)).isEqualTo("(vacia)");
        assertThat(registrar("compras_cafe_verde", greenId)).isEqualTo("(vacia)");
        assertThatThrownBy(accounting::generate).isInstanceOf(BusinessRuleException.class)
                .hasMessage("No se contabilizaron las compras de: Buesaco 1 (3 compras): falta la cédula de quien registró"
                        + " en 3 compras (usuario " + username + "; póngala en Usuarios).");
        for (String table : List.of("compras_cafe_seco", "compras_cafe_verde", "compras_pasilla")) {
            assertThat(jdbc.queryForObject("SELECT count(*) FROM " + table + " WHERE NOT contab AND agencia_id = ?",
                    Integer.class, AGENCY)).as(table).isEqualTo(1);
        }
    }

    @Test
    void withTheIdNumberOfTheUserItIsKeptInTheThreeKinds() {
        Long userId = jdbc.queryForObject("SELECT id FROM usuarios WHERE usuario = ?", Long.class, username);
        jdbc.update("UPDATE usuarios SET cedula = '1061699481' WHERE id = ?", userId);

        assertThat(registrar("compras_cafe_seco", dryPurchase())).isEqualTo("1061699481");
        assertThat(registrar("compras_pasilla", huskPurchase())).isEqualTo("1061699481");
        assertThat(registrar("compras_cafe_verde", greenPurchase())).isEqualTo("1061699481");
    }
}
