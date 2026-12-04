package com.cafeoccidente.backend.purchases.future;

import static org.assertj.core.api.Assertions.assertThat;

import com.cafeoccidente.backend.common.security.Roles;
import com.cafeoccidente.backend.common.security.SecurityUser;
import com.cafeoccidente.backend.purchases.future.dto.AnnouncementResponse;
import com.cafeoccidente.backend.purchases.future.dto.AnnouncementTypeRequest;
import com.cafeoccidente.backend.purchases.future.service.AnnouncementService;
import com.cafeoccidente.backend.purchases.shared.repository.AgencyRepository;
import com.cafeoccidente.backend.users.entity.User;
import com.cafeoccidente.backend.users.repository.RoleRepository;
import com.cafeoccidente.backend.users.repository.UserRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * 3-dic: un doble clic en Guardar del listado de anuncios no duplica. Dos envios identicos al mismo tiempo: el
 * segundo espera el bloqueo del fondo, encuentra el anuncio ya publicado con esos valores y no publica otro. Sin
 * transaccion de prueba (los hilos necesitan ver lo confirmado); borra por id lo que crea.
 */
@SpringBootTest
@SuppressWarnings("null")
class AnnouncementDoubleSubmitTest {

    private static final BigDecimal PRICE = new BigDecimal("1777777");

    @Autowired
    private AnnouncementService announcements;
    @Autowired
    private UserRepository users;
    @Autowired
    private RoleRepository roles;
    @Autowired
    private AgencyRepository agencies;
    @Autowired
    private JdbcTemplate jdbc;
    @Autowired
    private TransactionTemplate transaction;

    private final List<Runnable> cleanup = new ArrayList<>();
    private SecurityUser principal;
    private Long rp;
    private long lastAnnouncement;

    @BeforeEach
    void operationsUser() {
        User user = new User();
        user.setUsername("prueba_anuncio_doble");
        user.setPasswordHash("x");
        user.setRole(roles.findByName(Roles.OPERACIONES).orElseThrow());
        user.setAgency(agencies.findById(1L).orElseThrow());
        User saved = users.save(user);
        cleanup.add(() -> jdbc.update("DELETE FROM usuarios WHERE id = ?", saved.getId()));
        principal = new SecurityUser(saved);
        rp = jdbc.queryForObject("SELECT id FROM fondos WHERE codigo = 'RP'", Long.class);
        lastAnnouncement = jdbc.queryForObject("SELECT COALESCE(MAX(id), 0) FROM anuncios", Long.class);
    }

    @AfterEach
    void deleteById() {
        SecurityContextHolder.clearContext();
        List<Long> created = jdbc.queryForList("SELECT id FROM anuncios WHERE id > ? AND especial = 'ILLY' AND pr_base_cps = ?",
                Long.class, lastAnnouncement, PRICE);
        for (Long id : created) {
            jdbc.update("DELETE FROM historial_cambios WHERE entidad = 'ANUNCIO' AND entidad_id = ?", id);
            jdbc.update("DELETE FROM anuncios_agencias WHERE anuncio_id = ?", id);
            jdbc.update("DELETE FROM anuncios WHERE id = ?", id);
        }
        for (int i = cleanup.size() - 1; i >= 0; i--) {
            cleanup.get(i).run();
        }
    }

    private <T> CompletableFuture<T> async(Supplier<T> work) {
        return CompletableFuture.supplyAsync(() -> {
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
            try {
                return work.get();
            } finally {
                SecurityContextHolder.clearContext();
            }
        });
    }

    @Test
    void twoIdenticalSavesAtTheSameTimePublishOnlyOneAnnouncement() throws Exception {
        AnnouncementTypeRequest illy = new AnnouncementTypeRequest(rp, "ILLY", PRICE, BigDecimal.ZERO, BigDecimal.ZERO);
        CountDownLatch firstPublished = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);

        // El primero publica y no confirma todavia; el segundo debe esperar su bloqueo.
        CompletableFuture<List<AnnouncementResponse>> first = async(() -> transaction.execute(status -> {
            List<AnnouncementResponse> published = announcements.publishType(illy);
            firstPublished.countDown();
            await(release);
            return published;
        }));
        assertThat(firstPublished.await(10, TimeUnit.SECONDS)).isTrue();
        CompletableFuture<List<AnnouncementResponse>> second = async(() -> announcements.publishType(illy));
        Thread.sleep(300);
        assertThat(second).isNotDone();
        release.countDown();

        assertThat(first.get(10, TimeUnit.SECONDS)).hasSize(1);
        assertThat(second.get(10, TimeUnit.SECONDS)).isEmpty();
        assertThat(jdbc.queryForObject("SELECT count(*) FROM anuncios WHERE id > ? AND especial = 'ILLY' AND pr_base_cps = ?",
                Integer.class, lastAnnouncement, PRICE)).isEqualTo(1);
    }

    private static void await(CountDownLatch latch) {
        try {
            latch.await(10, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
