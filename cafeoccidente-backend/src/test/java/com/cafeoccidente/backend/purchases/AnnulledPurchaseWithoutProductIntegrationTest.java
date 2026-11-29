package com.cafeoccidente.backend.purchases;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.cafeoccidente.backend.annulmentlog.dto.AnnulmentLogFilter;
import com.cafeoccidente.backend.annulmentlog.service.AnnulmentLogService;
import com.cafeoccidente.backend.common.security.Roles;
import com.cafeoccidente.backend.common.security.SecurityUser;
import com.cafeoccidente.backend.purchases.annulment.repository.AnnulmentModule;
import com.cafeoccidente.backend.purchases.annulment.service.PurchaseAnnulmentService;
import com.cafeoccidente.backend.purchases.drycoffee.dto.DryCoffeePurchaseRequest;
import com.cafeoccidente.backend.purchases.drycoffee.dto.DryCoffeePurchaseResponse;
import com.cafeoccidente.backend.purchases.drycoffee.service.DryCoffeePurchaseService;
import com.cafeoccidente.backend.purchases.query.dto.PurchaseQueryDetail;
import com.cafeoccidente.backend.purchases.query.service.PurchaseQueryService;
import com.cafeoccidente.backend.purchases.report.service.PurchaseReportService;
import com.cafeoccidente.backend.purchases.shared.dto.PurchasePaymentRequest;
import com.cafeoccidente.backend.purchases.shared.repository.AgencyRepository;
import com.cafeoccidente.backend.users.entity.User;
import com.cafeoccidente.backend.users.repository.RoleRepository;
import com.cafeoccidente.backend.users.repository.UserRepository;
import com.cafeoccidente.backend.vendors.service.VendorReportService;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;

/**
 * V36 (28-nov, Yacuanquer): Access tiene compras ANULADAS con Cod_Prod 0, que no esta en PRODUCTO. Se cargan tal cual,
 * sin producto (no se inventa uno). La base solo lo permite en una compra ANULADA, y Consultar Compras, la
 * reimpresion, los informes y Consultar anulaciones la muestran sin producto. Sobre la semilla (agencia 1), asi corre
 * en CI. Transaccional: no deja nada.
 */
@SpringBootTest
@Transactional
@SuppressWarnings("null")
class AnnulledPurchaseWithoutProductIntegrationTest {

    private static final String SELLER = "990000997";
    private static final long AGENCY = 1L;

    @Autowired
    private DryCoffeePurchaseService dry;
    @Autowired
    private PurchaseAnnulmentService annulment;
    @Autowired
    private PurchaseQueryService query;
    @Autowired
    private PurchaseReportService reports;
    @Autowired
    private VendorReportService vendorReports;
    @Autowired
    private AnnulmentLogService annulmentLog;
    @Autowired
    private UserRepository users;
    @Autowired
    private RoleRepository roles;
    @Autowired
    private AgencyRepository agencies;
    @Autowired
    private JdbcTemplate jdbc;
    @Autowired
    private EntityManager entityManager;

    private Long rp;

    @BeforeEach
    void pointWithAnAnnouncementAndASeller() {
        User user = new User();
        user.setUsername("prueba_sin_producto");
        user.setPasswordHash("x");
        user.setRole(roles.findByName(Roles.ADMINISTRADOR).orElseThrow());
        user.setAgency(agencies.findById(AGENCY).orElseThrow());
        SecurityUser principal = new SecurityUser(users.save(user));
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));

        rp = jdbc.queryForObject("SELECT id FROM fondos WHERE codigo = 'RP'", Long.class);
        Long id = jdbc.queryForObject("INSERT INTO anuncios (fecha_anuncio, pr_base_cps, pr_alm_defec, sobrepr_carga_esp,"
                + " pr_inc_calidad, fondo_id, especial, activo) VALUES (CURRENT_DATE, 1546900, 6000, 80000, 50, ?, 'RN',"
                + " true) RETURNING id", Long.class, rp);
        jdbc.update("INSERT INTO anuncios_agencias (agencia_id, anuncio_id, numero_anuncio, fecha_asignacion)"
                + " SELECT ?, ?, COALESCE(MAX(numero_anuncio), 0) + 1, CURRENT_DATE FROM anuncios_agencias WHERE agencia_id = ?",
                AGENCY, id, AGENCY);
        jdbc.update("INSERT INTO terceros (identificacion, primer_nombre, primer_apellido, agencia_id, direccion, telefono, tipo,"
                + " asociacion) VALUES (?, 'PRUEBA', 'SINPRODUCTO', ?, 'VEREDA', '3001112233', 'C', false)", SELLER, AGENCY);
    }

    @AfterEach
    void signOut() {
        SecurityContextHolder.clearContext();
    }

    private DryCoffeePurchaseResponse purchase() {
        DryCoffeePurchaseRequest request = request(null);
        BigDecimal net = dry.preview(request).netToPay();
        return dry.create(request(new PurchasePaymentRequest(net, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, null)));
    }

    private DryCoffeePurchaseRequest request(PurchasePaymentRequest payment) {
        return new DryCoffeePurchaseRequest(rp, "RN", SELLER, null, null, 5, new BigDecimal("1000"), BigDecimal.ZERO,
                new BigDecimal("200"), new BigDecimal("10"), BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, payment);
    }

    /** Una compra anulada sin producto, como la carga de Access deja las de Cod_Prod 0. */
    private DryCoffeePurchaseResponse annulledWithoutProduct() {
        DryCoffeePurchaseResponse saved = purchase();
        annulment.annul(AGENCY, AnnulmentModule.DRY, saved.id(), "Prueba de compra anulada sin producto");
        jdbc.update("UPDATE compras_cafe_seco SET producto_id = NULL WHERE id = ?", saved.id());
        entityManager.clear();
        return saved;
    }

    /** Un caso por sentencia: en PostgreSQL, despues de un error la transaccion queda abortada. */
    @ParameterizedTest
    @ValueSource(strings = {"compras_cafe_seco", "compras_cafe_verde", "compras_pasilla"})
    void onlyAnAnnulledPurchaseMayHaveNoProduct(String table) {
        assertThat(jdbc.queryForList("SELECT conname FROM pg_constraint WHERE conrelid = ?::regclass AND contype = 'c'",
                String.class, table)).contains("ck_" + table + "_producto_o_anulada");
        DryCoffeePurchaseResponse valid = purchase();

        assertThatThrownBy(() -> jdbc.update("UPDATE compras_cafe_seco SET producto_id = NULL WHERE id = ?", valid.id()))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void purchaseQueryAndReprintShowItWithoutProduct() {
        DryCoffeePurchaseResponse saved = annulledWithoutProduct();

        DryCoffeePurchaseResponse reprint = dry.findById(saved.id());
        PurchaseQueryDetail detail = query.detail(AnnulmentModule.DRY, saved.id());

        assertThat(reprint.productCode()).isNull();
        assertThat(reprint.productName()).isNull();
        assertThat(reprint.invoiceNumber()).isEqualTo(saved.invoiceNumber());
        assertThat(detail.status()).isEqualTo("ANULADA");
        assertThat(((DryCoffeePurchaseResponse) detail.purchase()).productCode()).isNull();
    }

    @Test
    void reportsKeepItWithoutProduct() {
        DryCoffeePurchaseResponse saved = annulledWithoutProduct();
        LocalDate today = jdbc.queryForObject("SELECT fecha_compra FROM compras_cafe_seco WHERE id = ?", LocalDate.class,
                saved.id());

        assertThat(reports.byDate(today, today)).filteredOn(r -> saved.invoiceNumber().equals(r.invoiceNumber()))
                .singleElement().satisfies(r -> {
                    assertThat(r.productCode()).isNull();
                    assertThat(r.productName()).isNull();
                });
        assertThat(reports.announcement(null, today, today))
                .anyMatch(r -> saved.invoiceNumber().equals(r.invoiceNumber()) && r.productCode() == null);
        assertThat(vendorReports.beneficiary(AGENCY, SELLER, today, today))
                .anyMatch(r -> saved.invoiceNumber().equals(r.invoiceNumber()) && r.productCode() == null);
    }

    @Test
    void annulmentLogShowsIt() {
        DryCoffeePurchaseResponse saved = annulledWithoutProduct();

        assertThat(annulmentLog.search(new AnnulmentLogFilter(AGENCY, "COMPRA_SECO", null, null, null, true, 0, 200)).items())
                .anyMatch(e -> saved.id().equals(e.documentId()));
    }
}
