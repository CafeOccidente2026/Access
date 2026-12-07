package com.cafeoccidente.backend.accounting;

import static org.assertj.core.api.Assertions.assertThat;

import com.cafeoccidente.backend.accounting.dto.AccountingBatchResponse;
import com.cafeoccidente.backend.accounting.service.AccountingService;
import com.cafeoccidente.backend.common.exception.BusinessRuleException;
import com.cafeoccidente.backend.common.security.SecurityUser;
import com.cafeoccidente.backend.users.repository.UserRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Dos Generar al mismo tiempo (doble clic que se escapa, dos pestanas): uno contabiliza y el otro dice que no hay nada.
 * No es transaccional (cada hilo tiene la suya): lo creado se borra por id y lo que estaba en 0 vuelve a 0 por id.
 */
@SpringBootTest
@SuppressWarnings("null")
class AccountingConcurrencyTest {

    private static final List<String> TABLES = List.of("compras_cafe_seco", "compras_cafe_verde", "compras_pasilla");

    @Autowired
    private AccountingService service;
    @Autowired
    private JdbcTemplate jdbc;
    @Autowired
    private UserRepository users;

    private final List<Runnable> cleanup = new ArrayList<>();
    private SecurityUser principal;

    @BeforeEach
    void onePendingPurchase() {
        for (String table : TABLES) {
            List<Long> pending = jdbc.queryForList("SELECT id FROM " + table + " WHERE NOT contab", Long.class);
            jdbc.update("UPDATE " + table + " SET contab = true WHERE NOT contab");
            cleanup.add(() -> pending.forEach(id -> jdbc.update("UPDATE " + table + " SET contab = false WHERE id = ?",
                    id)));
        }
        Long adminId = jdbc.queryForObject("SELECT u.id FROM usuarios u JOIN roles r ON r.id = u.rol_id"
                + " WHERE r.nombre = 'ADMINISTRADOR' ORDER BY u.id LIMIT 1", Long.class);
        String cedula = jdbc.queryForObject("SELECT cedula FROM usuarios WHERE id = ?", String.class, adminId);
        jdbc.update("UPDATE usuarios SET cedula = '1087959282' WHERE id = ?", adminId);
        cleanup.add(() -> jdbc.update("UPDATE usuarios SET cedula = ? WHERE id = ?", cedula, adminId));
        principal = new SecurityUser(users.findById(adminId).orElseThrow());
        Long purchase = AccountingIntegrationTest.newDryPurchase(jdbc, AccountingIntegrationTest.EL_TAMBO, 990101,
                "VALIDA", adminId);
        cleanup.add(() -> jdbc.update("DELETE FROM compras_cafe_seco WHERE id = ?", purchase));
    }

    @AfterEach
    void restore() {
        SecurityContextHolder.clearContext();
        for (int i = cleanup.size() - 1; i >= 0; i--) {
            cleanup.get(i).run();
        }
    }

    private CompletableFuture<Object> generate(CountDownLatch start) {
        return CompletableFuture.supplyAsync(() -> {
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
            try {
                if (!start.await(10, TimeUnit.SECONDS)) {
                    return "no arranco";
                }
                AccountingBatchResponse batch = service.generate().batch();
                cleanup.add(() -> {
                    jdbc.update("DELETE FROM historial_cambios WHERE entidad = 'CONTABILIZADO' AND entidad_id = ?",
                            batch.id());
                    jdbc.update("DELETE FROM contabilizaciones WHERE id = ?", batch.id());
                });
                return batch;
            } catch (BusinessRuleException e) {
                return e.getMessage();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return e;
            } finally {
                SecurityContextHolder.clearContext();
            }
        });
    }

    @Test
    void twoGenerateAtTheSameTimeAccountOnlyOnce() throws Exception {
        CountDownLatch start = new CountDownLatch(1);
        CompletableFuture<Object> first = generate(start);
        CompletableFuture<Object> second = generate(start);
        start.countDown();

        List<Object> results = List.of(first.get(30, TimeUnit.SECONDS), second.get(30, TimeUnit.SECONDS));

        assertThat(results).filteredOn(AccountingBatchResponse.class::isInstance).hasSize(1);
        assertThat(results).filteredOn(r -> r instanceof String).containsExactly("No hay compras nuevas por contabilizar");
        assertThat(jdbc.queryForList("SELECT contab FROM compras_cafe_seco WHERE numero_factura = 990101 AND agencia_id = ?",
                Boolean.class, AccountingIntegrationTest.EL_TAMBO)).containsExactly(true);
        Map<String, Object> batch = jdbc.queryForMap("SELECT compras FROM contabilizaciones WHERE id = ?",
                ((AccountingBatchResponse) results.stream().filter(AccountingBatchResponse.class::isInstance)
                        .findFirst().orElseThrow()).id());
        assertThat(batch).containsEntry("compras", 1);
    }
}
