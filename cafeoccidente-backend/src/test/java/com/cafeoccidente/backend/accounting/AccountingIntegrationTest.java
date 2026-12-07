package com.cafeoccidente.backend.accounting;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.cafeoccidente.backend.accounting.dto.AccountingBatchResponse;
import com.cafeoccidente.backend.accounting.dto.AccountingGenerateResponse;
import com.cafeoccidente.backend.accounting.dto.AgencyAccountingCodeRequest;
import com.cafeoccidente.backend.accounting.dto.AgencyAccountingCodeResponse;
import com.cafeoccidente.backend.accounting.service.AccountingService;
import com.cafeoccidente.backend.common.exception.BusinessRuleException;
import com.cafeoccidente.backend.common.security.SecurityUser;
import com.cafeoccidente.backend.users.repository.UserRepository;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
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
 * RF-29 contra la base: lo que esta en 0 se contabiliza una vez (las anuladas se marcan sin lineas), queda en el
 * historial, y sin codigos de la agencia o sin cedula de quien registro no se contabiliza nada. Transaccional: lo
 * pendiente de otras pruebas se marca dentro de la transaccion y todo se deshace al final.
 */
@SpringBootTest
@Transactional
@SuppressWarnings("null")
class AccountingIntegrationTest {

    static final long EL_TAMBO = 4L;
    static final long BUESACO = 1L;

    @Autowired
    private AccountingService service;
    @Autowired
    private JdbcTemplate jdbc;
    @Autowired
    private UserRepository users;

    private Long adminId;

    @BeforeEach
    void onlyThisTestIsPending() {
        for (String table : List.of("compras_cafe_seco", "compras_cafe_verde", "compras_pasilla")) {
            jdbc.update("UPDATE " + table + " SET contab = true WHERE NOT contab");
        }
        adminId = jdbc.queryForObject("SELECT u.id FROM usuarios u JOIN roles r ON r.id = u.rol_id"
                + " WHERE r.nombre = 'ADMINISTRADOR' ORDER BY u.id LIMIT 1", Long.class);
        jdbc.update("UPDATE usuarios SET cedula = '1087959282' WHERE id = ?", adminId);
        SecurityUser principal = new SecurityUser(users.findById(adminId).orElseThrow());
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
    }

    @AfterEach
    void signOut() {
        SecurityContextHolder.clearContext();
    }

    /**
     * Una compra de seco nueva (contab en 0 por V41; la cedula de quien registro la pone el trigger), con todos sus
     * valores, sin depender de los datos de la base: RP, producto RN, 300 kg, retencion 60.932.
     */
    static Long newDryPurchase(JdbcTemplate jdbc, long agency, int invoice, String estado, Long creatorId) {
        Long rp = jdbc.queryForObject("SELECT id FROM fondos WHERE codigo = 'RP'", Long.class);
        Long product = jdbc.queryForObject("SELECT min(id) FROM productos WHERE fondo_id = ?", Long.class, rp);
        boolean valid = "VALIDA".equals(estado);
        return jdbc.queryForObject("INSERT INTO compras_cafe_seco (fecha_compra, agencia_id, fondo_id, especial,"
                + " producto_id, numero_anuncio, fecha_anuncio, pr_base_cps, cedula, nombres, apellidos, tipo_vendedor,"
                + " direccion, celular, sacos, kilos_brutos, destare, kilos_netos, peso_tot_alm, porc_merma,"
                + " peso_tot_pasilla, porc_kg_pasilla, peso_alm_sana, factor, pr_alm_sana, pr_alm_defec, bonificacion,"
                + " castigo, costos, vr_kilo, vr_bruto, vr_inventario, aporte_asociado, descuento_cooperativo, retefuente,"
                + " descuento_financiero, otros_descuentos, neto_a_pagar, forma_pago, creado_por_usuario_id, creado_en,"
                + " numero_factura, estado) VALUES (CURRENT_DATE, ?, ?, 'RN', ?, 'TA1', CURRENT_DATE, 1500000,"
                + " '990029001', 'PRUEBA', 'CONTABLE', 'C', 'VEREDA', '3001112233', 4, ?, 0, ?, 0, 0, 0, 0, 0, 90, 0, 0,"
                + " 0, 0, 0, 0, ?, ?, ?, 0, ?, 0, 0, ?, 'EFECTIVO', ?, now(), ?, ?) RETURNING id", Long.class,
                agency, rp, product, valid ? 300 : 0, valid ? 300 : 0, valid ? 12186476 : 0, valid ? 12186476 : 0,
                valid ? 243730 : 0, valid ? 60932 : 0, valid ? 11881814 : 0, creatorId, invoice, estado);
    }

    /** Una agencia activa sin codigos contables (como Buesaco 2 en produccion), con su Registro de Control. */
    static Long agencyWithoutCodes(JdbcTemplate jdbc) {
        Long agency = jdbc.queryForObject("INSERT INTO agencias (nombre, activa) VALUES ('Prueba sin codigos', true)"
                + " RETURNING id", Long.class);
        String columns = jdbc.queryForObject("SELECT string_agg(column_name, ', ') FROM information_schema.columns"
                + " WHERE table_name = 'registros_control' AND column_name NOT IN ('id', 'agencia_id')", String.class);
        jdbc.update("INSERT INTO registros_control (" + columns + ", agencia_id) SELECT " + columns + ", ?"
                + " FROM registros_control WHERE agencia_id = ? AND activo", agency, EL_TAMBO);
        return agency;
    }

    private List<String> zipEntries(byte[] zip) throws IOException {
        List<String> names = new ArrayList<>();
        try (ZipInputStream in = new ZipInputStream(new ByteArrayInputStream(zip))) {
            for (ZipEntry e = in.getNextEntry(); e != null; e = in.getNextEntry()) {
                names.add(e.getName());
            }
        }
        return names;
    }

    @Test
    void generatesTheZipMarksEverythingInZeroOnceAndRecordsIt() throws IOException {
        Long valid = newDryPurchase(jdbc, EL_TAMBO, 990001, "VALIDA", adminId);
        Long annulled = newDryPurchase(jdbc, EL_TAMBO, 990002, "ANULADA", adminId);
        assertThat(jdbc.queryForObject("SELECT cedula_registro FROM compras_cafe_seco WHERE id = ?", String.class, valid))
                .isEqualTo("1087959282");

        AccountingGenerateResponse result = service.generate();
        AccountingBatchResponse batch = result.batch();

        assertThat(result.warning()).isNull();
        assertThat(batch.purchases()).isEqualTo(1);
        assertThat(batch.planoLines()).isGreaterThanOrEqualTo(3);
        assertThat(batch.dsLines()).isEqualTo(2);
        assertThat(jdbc.queryForList("SELECT contab FROM compras_cafe_seco WHERE id IN (?, ?)", Boolean.class, valid,
                annulled)).containsExactly(true, true);
        assertThat(zipEntries(service.file(batch.id()))).containsExactly("ArchPlano.xlsx", "ArchPlanoDS.xlsx");
        assertThat(service.batches()).extracting(AccountingBatchResponse::id).contains(batch.id());
        assertThat(jdbc.queryForObject("SELECT count(*) FROM historial_cambios WHERE entidad = 'CONTABILIZADO'"
                + " AND entidad_id = ? AND accion = 'CREAR'", Integer.class, batch.id())).isEqualTo(1);

        assertThatThrownBy(service::generate).isInstanceOf(BusinessRuleException.class)
                .hasMessage("No hay compras nuevas por contabilizar");
    }

    @Test
    void withOnlyAnnulledPurchasesThereIsNothingToAccount() {
        newDryPurchase(jdbc, EL_TAMBO, 990003, "ANULADA", adminId);

        assertThatThrownBy(service::generate).isInstanceOf(BusinessRuleException.class)
                .hasMessage("No hay compras nuevas por contabilizar");
    }

    @Test
    void anAgencyWithoutItsCodesStaysInZeroAndTheOthersAreAccounted() {
        Long tambo = newDryPurchase(jdbc, EL_TAMBO, 990004, "VALIDA", adminId);
        Long agency = agencyWithoutCodes(jdbc);
        Long without = newDryPurchase(jdbc, agency, 990005, "VALIDA", adminId);
        Long withoutAnnulled = newDryPurchase(jdbc, agency, 990009, "ANULADA", adminId);

        AccountingGenerateResponse result = service.generate();

        assertThat(result.batch().purchases()).isEqualTo(1);
        assertThat(result.warning()).isEqualTo("No se contabilizaron las compras de: Prueba sin codigos (1 compra):"
                + " faltan sus códigos contables (Contabilizado, Códigos por agencia).");
        assertThat(jdbc.queryForList("SELECT contab FROM compras_cafe_seco WHERE id IN (?, ?, ?) ORDER BY id",
                Boolean.class, tambo, without, withoutAnnulled)).containsExactly(true, false, false);
    }

    @Test
    void whenOnlyAgenciesWithoutCodesArePendingNothingIsAccountedAndItSaysWhy() {
        Long without = newDryPurchase(jdbc, agencyWithoutCodes(jdbc), 990010, "VALIDA", adminId);

        assertThatThrownBy(service::generate).isInstanceOf(BusinessRuleException.class)
                .hasMessage("No se contabilizaron las compras de: Prueba sin codigos (1 compra): faltan sus códigos"
                        + " contables (Contabilizado, Códigos por agencia).");
        assertThat(jdbc.queryForObject("SELECT contab FROM compras_cafe_seco WHERE id = ?", Boolean.class, without))
                .isFalse();
    }

    @Test
    void aPurchaseWhoseRegistrarHasNoIdNumberLeavesOutOnlyItsAgency() {
        Long tambo = newDryPurchase(jdbc, EL_TAMBO, 990011, "VALIDA", adminId);
        Long otherUser = jdbc.queryForObject("INSERT INTO usuarios (usuario, contrasena_hash, activo, rol_id, agencia_id)"
                + " SELECT 'prueba_sin_cedula_bu', 'x', true, rol_id, ? FROM usuarios WHERE id = ? RETURNING id", Long.class,
                BUESACO, adminId);
        Long buesaco = newDryPurchase(jdbc, BUESACO, 990012, "VALIDA", otherUser);
        Long buesacoOk = newDryPurchase(jdbc, BUESACO, 990013, "VALIDA", adminId);

        AccountingGenerateResponse result = service.generate();

        assertThat(result.batch().purchases()).isEqualTo(1);
        assertThat(result.warning()).isEqualTo("No se contabilizaron las compras de: Buesaco 1 (2 compras): falta la"
                + " cédula de quien registró en 1 compra (usuario prueba_sin_cedula_bu; póngala en Usuarios).");
        assertThat(contab(tambo, buesaco, buesacoOk)).containsExactly(true, false, false);
    }

    @Test
    void anAgencyWithoutWithholdingPercentageStaysOutAndTheOthersAreAccounted() {
        Long tambo = newDryPurchase(jdbc, EL_TAMBO, 990014, "VALIDA", adminId);
        Long buesaco = newDryPurchase(jdbc, BUESACO, 990015, "VALIDA", adminId);
        jdbc.update("UPDATE registros_control SET porcentaje_retencion = 0 WHERE agencia_id = ? AND activo", BUESACO);

        AccountingGenerateResponse result = service.generate();

        assertThat(result.warning()).isEqualTo("No se contabilizaron las compras de: Buesaco 1 (1 compra): falta el"
                + " porcentaje de retención en su Registro de Control.");
        assertThat(contab(tambo, buesaco)).containsExactly(true, false);
    }

    @Test
    void theReasonsOfEachAgencyAddUpAndEachOneSaysHowManyPurchases() {
        Long tambo = newDryPurchase(jdbc, EL_TAMBO, 990016, "VALIDA", adminId);
        Long buesaco = newDryPurchase(jdbc, BUESACO, 990017, "VALIDA", adminId);
        jdbc.update("UPDATE registros_control SET porcentaje_retencion = 0 WHERE agencia_id = ? AND activo", BUESACO);
        Long agency = jdbc.queryForObject("INSERT INTO agencias (nombre, activa) VALUES ('Prueba sin nada', true)"
                + " RETURNING id", Long.class);
        Long without = newDryPurchase(jdbc, agency, 990018, "VALIDA", adminId);

        AccountingGenerateResponse result = service.generate();

        assertThat(result.warning()).isEqualTo("No se contabilizaron las compras de: Buesaco 1 (1 compra): falta el"
                + " porcentaje de retención en su Registro de Control. Prueba sin nada (1 compra): faltan sus códigos"
                + " contables (Contabilizado, Códigos por agencia); falta el porcentaje de retención en su Registro de"
                + " Control.");
        assertThat(contab(tambo, buesaco, without)).containsExactly(true, false, false);
    }

    private List<Boolean> contab(Long... ids) {
        List<Boolean> result = new ArrayList<>();
        for (Long id : ids) {
            result.add(jdbc.queryForObject("SELECT contab FROM compras_cafe_seco WHERE id = ?", Boolean.class, id));
        }
        return result;
    }

    @Test
    void theReportSplitsAccountedAndPendingByFund() {
        newDryPurchase(jdbc, EL_TAMBO, 990007, "VALIDA", adminId);
        jdbc.update("UPDATE compras_cafe_seco SET contab = true WHERE id = ?",
                newDryPurchase(jdbc, EL_TAMBO, 990008, "VALIDA", adminId));
        String fund = jdbc.queryForObject("SELECT f.codigo FROM compras_cafe_seco p JOIN fondos f ON f.id = p.fondo_id"
                + " WHERE p.numero_factura = 990007 AND p.agencia_id = ?", String.class, EL_TAMBO);

        assertThat(service.summary()).filteredOn(r -> r.agencyId() == EL_TAMBO && r.fundCode().equals(fund))
                .singleElement().satisfies(r -> {
                    assertThat(r.pendingCount()).isEqualTo(1);
                    assertThat(r.accountedCount()).isPositive();
                    assertThat(r.pendingValue()).isPositive();
                });
    }

    @Test
    void theAdministratorCompletesTheCodesOfAnAgencyWithoutThem() {
        Long agency = agencyWithoutCodes(jdbc);
        assertThat(service.agencyCodes()).filteredOn(c -> c.agencyId().equals(agency))
                .singleElement().extracting(AgencyAccountingCodeResponse::complete).isEqualTo(false);

        AgencyAccountingCodeResponse saved = service.updateAgencyCode(agency, new AgencyAccountingCodeRequest(
                "BUESACO2 OCCIDENTE", 28, 202, 1, 28, 2802, "P", 28, 118, "1630950700", "COMPRA CAFE"));

        assertThat(saved.complete()).isTrue();
        assertThat(jdbc.queryForObject("SELECT count(*) FROM historial_cambios WHERE entidad = 'PARAMETRO_CONTABLE'"
                + " AND entidad_id = ?", Integer.class, agency)).isEqualTo(1);
    }

    @Test
    void v41LeavesWhatExistedAccountedAndTheNewPurchasesInZero() {
        assertThat(jdbc.queryForObject("SELECT column_default FROM information_schema.columns"
                + " WHERE table_name = 'compras_pasilla' AND column_name = 'contab'", String.class)).isEqualTo("false");
        assertThat(jdbc.queryForObject("SELECT count(*) FROM cuentas_contabilizado", Integer.class)).isEqualTo(27);
        assertThat(jdbc.queryForObject("SELECT cod_comp_ds FROM codigos_contables_agencia c JOIN agencias a"
                + " ON a.id = c.agencia_id WHERE a.nombre_access = 'PASTO LAS LUNAS'", Integer.class)).isEqualTo(137);
    }
}
