package com.cafeoccidente.backend.purchases.simulation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.cafeoccidente.backend.common.exception.ResourceNotFoundException;
import com.cafeoccidente.backend.common.security.Roles;
import com.cafeoccidente.backend.common.security.SecurityUser;
import com.cafeoccidente.backend.purchases.drycoffee.dto.DryCoffeePurchaseRequest;
import com.cafeoccidente.backend.purchases.drycoffee.service.DryCoffeePurchaseService;
import com.cafeoccidente.backend.purchases.greencoffee.dto.GreenCoffeePurchaseRequest;
import com.cafeoccidente.backend.purchases.greencoffee.service.GreenCoffeePurchaseService;
import com.cafeoccidente.backend.purchases.husk.dto.HuskPurchaseRequest;
import com.cafeoccidente.backend.purchases.husk.service.HuskPurchaseService;
import com.cafeoccidente.backend.purchases.shared.repository.AgencyRepository;
import com.cafeoccidente.backend.purchases.simulation.dto.PurchaseSimulationRequest;
import com.cafeoccidente.backend.purchases.simulation.dto.PurchaseSimulationRequest.PurchaseKind;
import com.cafeoccidente.backend.purchases.simulation.dto.PurchaseSimulationRequest.SellerKind;
import com.cafeoccidente.backend.purchases.simulation.dto.PurchaseSimulationResponse;
import com.cafeoccidente.backend.purchases.simulation.service.PurchaseSimulationService;
import com.cafeoccidente.backend.users.entity.User;
import com.cafeoccidente.backend.users.repository.RoleRepository;
import com.cafeoccidente.backend.users.repository.UserRepository;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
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
 * Simulador de compra (pedido del area, 3-dic): calcula igual que la vista previa de cada tipo y no guarda NADA. Sobre la
 * semilla (agencia 1), asi corre tambien en CI. Transaccional: lo que prepara la prueba se deshace al final.
 */
@SpringBootTest
@Transactional
@SuppressWarnings("null")
class PurchaseSimulationIntegrationTest {

    private static final String SELLER = "990000777";
    private static final String SELLER_NO_DATA = "990000778";
    private static final long AGENCY = 1L;

    @Autowired
    private PurchaseSimulationService simulation;
    @Autowired
    private DryCoffeePurchaseService dry;
    @Autowired
    private GreenCoffeePurchaseService green;
    @Autowired
    private HuskPurchaseService husk;
    @Autowired
    private UserRepository users;
    @Autowired
    private RoleRepository roles;
    @Autowired
    private AgencyRepository agencies;
    @Autowired
    private JdbcTemplate jdbc;

    private Long rp;

    @BeforeEach
    void pointWithAnnouncementsAndSellers() {
        User user = new User();
        user.setUsername("prueba_simulador");
        user.setPasswordHash("x");
        user.setRole(roles.findByName(Roles.USUARIO).orElseThrow());
        user.setAgency(agencies.findById(AGENCY).orElseThrow());
        SecurityUser principal = new SecurityUser(users.save(user));
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
        rp = jdbc.queryForObject("SELECT id FROM fondos WHERE codigo = 'RP'", Long.class);
        for (String special : new String[] {"CV", "PASILLA", "RN"}) {
            Long id = jdbc.queryForObject("INSERT INTO anuncios (fecha_anuncio, pr_base_cps, pr_alm_defec, sobrepr_carga_esp,"
                    + " pr_inc_calidad, fondo_id, especial, activo) VALUES (CURRENT_DATE, 1546900, 6000, 80000, 50, ?, ?, true)"
                    + " RETURNING id", Long.class, rp, special);
            jdbc.update("INSERT INTO anuncios_agencias (agencia_id, anuncio_id, numero_anuncio, fecha_asignacion)"
                    + " SELECT ?, ?, COALESCE(MAX(numero_anuncio), 0) + 1, CURRENT_DATE FROM anuncios_agencias"
                    + " WHERE agencia_id = ?", AGENCY, id, AGENCY);
        }
        jdbc.update("UPDATE registros_control SET peso_tot_alm_cv = 140, peso_tot_pasilla_cv = 12.5, peso_alm_sana_cv = 186.18"
                + " WHERE agencia_id = ? AND activo", AGENCY);
        jdbc.update("INSERT INTO terceros (identificacion, primer_nombre, primer_apellido, agencia_id, direccion, telefono, tipo,"
                + " asociacion) VALUES (?, 'PRUEBA', 'SIMULADOR', ?, 'VEREDA', '3001112233', 'C', false)", SELLER, AGENCY);
        // Sin direccion ni telefono: la compra real los exige; el simulador no.
        jdbc.update("INSERT INTO terceros (identificacion, primer_nombre, primer_apellido, agencia_id, direccion, telefono, tipo,"
                + " asociacion) VALUES (?, 'PRUEBA', 'SINDATOS', ?, '', '', 'S', false)", SELLER_NO_DATA, AGENCY);
    }

    @AfterEach
    void signOut() {
        SecurityContextHolder.clearContext();
    }

    private DryCoffeePurchaseRequest dryRequest(String idNumber) {
        return new DryCoffeePurchaseRequest(rp, "RN", idNumber, null, null, 5, new BigDecimal("1000"), BigDecimal.ZERO,
                new BigDecimal("200"), new BigDecimal("10"), BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, null);
    }

    private HuskPurchaseRequest huskRequest(String idNumber) {
        return new HuskPurchaseRequest(rp, idNumber, null, null, new BigDecimal("200"), 5, new BigDecimal("800"),
                BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, null);
    }

    private GreenCoffeePurchaseRequest greenRequest(String idNumber) {
        return new GreenCoffeePurchaseRequest(rp, idNumber, null, null, 5, new BigDecimal("900"), BigDecimal.ZERO,
                BigDecimal.ZERO, new BigDecimal("12000"), BigDecimal.ZERO, BigDecimal.ZERO, null);
    }

    private static PurchaseSimulationRequest of(PurchaseKind kind, String idNumber, SellerKind seller, Object typed) {
        return new PurchaseSimulationRequest(kind, idNumber, seller,
                typed instanceof DryCoffeePurchaseRequest d ? d : null,
                typed instanceof HuskPurchaseRequest h ? h : null,
                typed instanceof GreenCoffeePurchaseRequest g ? g : null);
    }

    /** Filas de TODAS las tablas del esquema: la simulacion no puede cambiar ninguna. */
    private Map<String, Long> rowsOfEveryTable() {
        Map<String, Long> rows = new LinkedHashMap<>();
        List<String> tables = jdbc.queryForList("SELECT table_name FROM information_schema.tables WHERE table_schema = 'public'"
                + " AND table_type = 'BASE TABLE' ORDER BY table_name", String.class);
        for (String table : tables) {
            rows.put(table, jdbc.queryForObject("SELECT count(*) FROM \"" + table + "\"", Long.class));
        }
        return rows;
    }

    private Map<String, Object> sellers() {
        return jdbc.queryForMap("SELECT string_agg(identificacion || '|' || direccion || '|' || telefono, ',' ORDER BY id)"
                + " AS t FROM terceros WHERE identificacion IN (?, ?)", SELLER, SELLER_NO_DATA);
    }

    private Map<String, Object> counters() {
        return jdbc.queryForMap("SELECT (SELECT coalesce(max(ultimo_numero), 0) FROM consecutivos_factura WHERE agencia_id = ?) AS f,"
                + " (SELECT count(*) FROM consecutivos_transaccion WHERE agencia_id = ?) AS t", AGENCY, AGENCY);
    }

    @Test
    void simulatingTheThreeKindsChangesNoTableNorSellerNorCounter() {
        Map<String, Long> before = rowsOfEveryTable();
        Map<String, Object> sellersBefore = sellers();
        Map<String, Object> countersBefore = counters();

        simulation.simulate(of(PurchaseKind.DRY, SELLER, null, dryRequest(SELLER)));
        simulation.simulate(of(PurchaseKind.HUSK, SELLER_NO_DATA, null, huskRequest(SELLER_NO_DATA)));
        simulation.simulate(of(PurchaseKind.GREEN, null, SellerKind.ASOCIADO, greenRequest(null)));

        assertThat(rowsOfEveryTable()).isEqualTo(before);
        assertThat(sellers()).isEqualTo(sellersBefore);
        assertThat(counters()).isEqualTo(countersBefore);
    }

    @Test
    void theResultIsTheSameAsThePreviewForTheThreeKinds() {
        assertThat(simulation.simulate(of(PurchaseKind.DRY, SELLER, null, dryRequest(SELLER))).dryCoffee())
                .isEqualTo(dry.preview(dryRequest(SELLER)));
        assertThat(simulation.simulate(of(PurchaseKind.HUSK, SELLER, null, huskRequest(SELLER))).husk())
                .isEqualTo(husk.preview(huskRequest(SELLER)));
        assertThat(simulation.simulate(of(PurchaseKind.GREEN, SELLER, null, greenRequest(SELLER))).greenCoffee())
                .isEqualTo(green.preview(greenRequest(SELLER)));
    }

    @Test
    void aSellerWithoutAddressOrPhoneCanBeSimulatedButNotPreviewed() {
        PurchaseSimulationResponse result =
                simulation.simulate(of(PurchaseKind.DRY, SELLER_NO_DATA, null, dryRequest(SELLER_NO_DATA)));
        assertThat(result.dryCoffee().netToPay()).isPositive();
        assertThatThrownBy(() -> dry.preview(dryRequest(SELLER_NO_DATA))).hasMessageContaining("dirección");
    }

    @Test
    void withoutIdNumberTheChosenSellerKindDecidesTheDiscounts() {
        // Cliente (C) = el mismo calculo que un tercero tipo C sin compras hoy; Asociado (S) lleva aporte en lugar de descuento.
        PurchaseSimulationResponse client = simulation.simulate(of(PurchaseKind.DRY, null, SellerKind.NO_ASOCIADO, dryRequest(null)));
        assertThat(client.dryCoffee()).isEqualTo(dry.preview(dryRequest(SELLER)));
        PurchaseSimulationResponse associate = simulation.simulate(of(PurchaseKind.DRY, " ", SellerKind.ASOCIADO, dryRequest(" ")));
        assertThat(associate.dryCoffee().netToPay()).isNotEqualTo(client.dryCoffee().netToPay());
    }

    @Test
    void anUnknownIdNumberIsReportedAndNotCreated() {
        String unknown = "990000779";
        assertThatThrownBy(() -> simulation.simulate(of(PurchaseKind.DRY, unknown, null, dryRequest(unknown))))
                .isInstanceOf(ResourceNotFoundException.class);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM terceros WHERE identificacion = ?", Long.class, unknown)).isZero();
    }

    @Test
    void withoutIdNumberTheSellerKindIsRequired() {
        assertThatThrownBy(() -> simulation.simulate(of(PurchaseKind.DRY, null, null, dryRequest(null))))
                .hasMessageContaining("Tipo de vendedor");
    }

    @Test
    void onlyANormalPurchaseIsSimulated() {
        DryCoffeePurchaseRequest withQuota = new DryCoffeePurchaseRequest(rp, "RN", SELLER, null, null, 5,
                new BigDecimal("1000"), BigDecimal.ZERO, new BigDecimal("200"), new BigDecimal("10"), BigDecimal.ZERO,
                BigDecimal.ZERO, BigDecimal.ZERO, null, 1, new BigDecimal("500"), null, null);
        assertThatThrownBy(() -> simulation.simulate(of(PurchaseKind.DRY, SELLER, null, withQuota)))
                .hasMessageContaining("compra normal");
    }
}
