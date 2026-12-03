package com.cafeoccidente.backend.users.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.cafeoccidente.backend.common.security.JwtService;
import com.cafeoccidente.backend.common.security.Roles;
import com.cafeoccidente.backend.common.security.SecurityUser;
import com.cafeoccidente.backend.purchases.shared.repository.AgencyRepository;
import com.cafeoccidente.backend.users.entity.User;
import com.cafeoccidente.backend.users.repository.RoleRepository;
import com.cafeoccidente.backend.users.repository.UserRepository;
import com.jayway.jsonpath.JsonPath;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

/**
 * Fieles que trabajan en varios puntos (pedido del area, 3-dic): un usuario puede tener varias agencias permitidas; con
 * una entra directo, con varias escoge en cada inicio de sesion y todo lo que registra queda con la escogida. Usa las
 * agencias 1 (Buesaco) y 4 (El Tambo) de la semilla. Transaccional: no deja nada.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AllowedAgenciesIntegrationTest {

    private static final String PASSWORD = "clave-agencias-01";
    private static final long BUESACO = 1;
    private static final long EL_TAMBO = 4;

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UserRepository users;
    @Autowired
    private RoleRepository roles;
    @Autowired
    private AgencyRepository agencies;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private JwtService jwtService;
    @Autowired
    private JdbcTemplate jdbc;
    @Autowired
    private EntityManager entityManager;

    private String adminToken;

    @BeforeEach
    void signInAdmin() {
        adminToken = "Bearer " + jwtService.generateToken(new SecurityUser(user("ag_admin", Roles.ADMINISTRADOR)));
        jdbc.update("UPDATE agencias SET activa = true WHERE id IN (?, ?)", BUESACO, EL_TAMBO);
    }

    private User user(String username, String role) {
        User user = new User();
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(PASSWORD));
        user.setRole(roles.findByName(role).orElseThrow());
        user.setAgency(agencies.findById(BUESACO).orElseThrow());
        return users.saveAndFlush(user);
    }

    private long roleId(String role) {
        return roles.findByName(role).orElseThrow().getId();
    }

    /** Alta por Gestion de usuarios con su agencia y las demas permitidas. */
    private long create(String username, String idNumber, String role, long agencyId, long... allowed) throws Exception {
        String body = mockMvc.perform(post("/api/users").header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\": \"" + username + "\", \"idNumber\": \"" + idNumber + "\", \"password\": \""
                                + PASSWORD + "\", \"roleId\": " + roleId(role) + ", \"agencyId\": " + agencyId
                                + ", \"allowedAgencyIds\": " + ids(allowed) + "}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    private static String ids(long... ids) {
        return java.util.Arrays.toString(ids);
    }

    private ResultActions login(String username, Long agencyId) throws Exception {
        return mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\": \"" + username + "\", \"password\": \"" + PASSWORD + "\""
                        + (agencyId == null ? "" : ", \"agencyId\": " + agencyId) + "}"));
    }

    private String token(ResultActions login) throws Exception {
        return "Bearer " + JsonPath.read(login.andReturn().getResponse().getContentAsString(), "$.token");
    }

    private ResultActions me(String token) throws Exception {
        return mockMvc.perform(get("/api/me").header("Authorization", token));
    }

    /** Alta rapida de conductor: la agencia la pone el servidor con la de la sesion. */
    private Long conductorAgency(String token, String idNumber) throws Exception {
        mockMvc.perform(post("/api/growers").header("Authorization", token).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"idNumber\": \"" + idNumber + "\", \"firstName\": \"PRUEBA\", \"lastName\": \"AGENCIAS\","
                                + " \"agencyId\": " + BUESACO + "}"))
                .andExpect(status().isCreated());
        return jdbc.queryForObject("SELECT agencia_id FROM terceros WHERE identificacion = ?", Long.class, idNumber);
    }

    @Test
    void v38LeavesEveryUserWithItsAgencyAsAllowed() {
        assertThat(jdbc.queryForObject("SELECT count(*) FROM usuarios u WHERE NOT EXISTS (SELECT 1 FROM usuarios_agencias ua"
                + " WHERE ua.usuario_id = u.id AND ua.agencia_id = u.agencia_id) AND u.usuario NOT LIKE 'ag\\_%'", Long.class))
                .isZero();
    }

    @Test
    void withOneAgencyTheUserLogsInDirectly() throws Exception {
        create("ag_una", "990000701", Roles.USUARIO, EL_TAMBO);
        ResultActions login = login("ag_una", null).andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.agencyId").value(EL_TAMBO))
                .andExpect(jsonPath("$.agencies").doesNotExist());
        assertThat(conductorAgency(token(login), "990000702")).isEqualTo(EL_TAMBO);
    }

    @Test
    void withSeveralAgenciesTheLoginAsksWhichOneAndEverythingIsRegisteredThere() throws Exception {
        create("ag_varias", "990000703", Roles.USUARIO, BUESACO, EL_TAMBO);

        login("ag_varias", null).andExpect(status().isOk())
                .andExpect(jsonPath("$.token").doesNotExist())
                .andExpect(jsonPath("$.agencies.length()").value(2))
                .andExpect(jsonPath("$.agencies[*].id").value(org.hamcrest.Matchers.containsInAnyOrder(
                        (int) BUESACO, (int) EL_TAMBO)));

        String token = token(login("ag_varias", EL_TAMBO).andExpect(status().isOk())
                .andExpect(jsonPath("$.agencyId").value(EL_TAMBO)));
        me(token).andExpect(jsonPath("$.agencyId").value(EL_TAMBO));
        assertThat(conductorAgency(token, "990000704")).isEqualTo(EL_TAMBO);
    }

    @Test
    void anAgencyThatIsNotAllowedGives403EvenIfTheRequestIsTampered() throws Exception {
        create("ag_no_permitida", "990000705", Roles.USUARIO, BUESACO);
        login("ag_no_permitida", EL_TAMBO).andExpect(status().isForbidden());
        create("ag_dos", "990000706", Roles.USUARIO, BUESACO, EL_TAMBO);
        login("ag_dos", 999_999L).andExpect(status().isForbidden());

        // Un token firmado con una agencia que no le permitieron (o sin agencia, teniendo varias) no abre sesion.
        User dos = users.findByUsername("ag_dos").orElseThrow();
        long other = jdbc.queryForObject("SELECT min(id) FROM agencias WHERE id NOT IN (?, ?)", Long.class, BUESACO, EL_TAMBO);
        me("Bearer " + jwtService.generateToken(new SecurityUser(dos), other)).andExpect(status().isUnauthorized());
        me("Bearer " + jwtService.generateToken(new SecurityUser(dos))).andExpect(status().isUnauthorized());
    }

    @Test
    void toWorkInAnotherAgencyTheUserSignsOutAndInAgain() throws Exception {
        create("ag_cambia", "990000707", Roles.USUARIO, BUESACO, EL_TAMBO);
        String first = token(login("ag_cambia", EL_TAMBO));
        assertThat(conductorAgency(first, "990000708")).isEqualTo(EL_TAMBO);

        mockMvc.perform(post("/api/me/logout").header("Authorization", first)).andExpect(status().isNoContent());
        me(first).andExpect(status().isUnauthorized());

        String second = token(login("ag_cambia", BUESACO));
        me(second).andExpect(jsonPath("$.agencyId").value(BUESACO));
        assertThat(conductorAgency(second, "990000709")).isEqualTo(BUESACO);
    }

    /** IDOR entre agencias: la sesion en El Tambo no abre lo de Buesaco, aunque Buesaco tambien le este permitida. */
    @Test
    void theSessionOnlyReachesTheChosenAgency() throws Exception {
        long id = create("ag_idor", "990000710", Roles.USUARIO, BUESACO, EL_TAMBO);
        jdbc.update("INSERT INTO permisos (usuario_id, pantalla, concedido_por, concedido_en) VALUES (?, 'REGISTRO_CONTROL', ?, now())",
                id, id);
        String token = token(login("ag_idor", EL_TAMBO));
        mockMvc.perform(get("/api/control-records/" + BUESACO).header("Authorization", token)).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/control-records/" + EL_TAMBO).header("Authorization", token)).andExpect(status().isOk());
    }

    @Test
    void changingTheAllowedAgenciesIsInTheHistoryAndClosesTheSessions() throws Exception {
        long id = create("ag_historial", "990000711", Roles.USUARIO, BUESACO);
        String session = token(login("ag_historial", null));

        mockMvc.perform(put("/api/users/" + id).header("Authorization", adminToken).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\": \"ag_historial\", \"roleId\": " + roleId(Roles.USUARIO) + ", \"agencyId\": "
                                + BUESACO + ", \"active\": true, \"allowedAgencyIds\": " + ids(EL_TAMBO) + "}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.allowedAgencyIds.length()").value(2));

        me(session).andExpect(status().isUnauthorized());
        entityManager.flush();
        Map<String, Object> change = jdbc.queryForMap("SELECT usuario_id, antes::text AS antes, despues::text AS despues"
                + " FROM historial_cambios WHERE entidad = 'USUARIO' AND entidad_id = ? ORDER BY id DESC LIMIT 1", id);
        String tambo = jdbc.queryForObject("SELECT nombre FROM agencias WHERE id = ?", String.class, EL_TAMBO);
        assertThat((String) change.get("antes")).contains("allowedAgencies").doesNotContain(tambo);
        assertThat((String) change.get("despues")).contains("allowedAgencies").contains(tambo);
        assertThat(jdbc.queryForList("SELECT agencia_id FROM usuarios_agencias WHERE usuario_id = ? ORDER BY agencia_id",
                Long.class, id)).isEqualTo(List.of(BUESACO, EL_TAMBO));
    }

    @Test
    void theAdministratorKeepsHisAgenciasButtonAndIsNeverAsked() throws Exception {
        create("ag_admin2", "990000712", Roles.ADMINISTRADOR, BUESACO, EL_TAMBO);
        login("ag_admin2", null).andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.agencies").doesNotExist());
        entityManager.flush();
        assertThat(jdbc.queryForList("SELECT ua.agencia_id FROM usuarios_agencias ua JOIN usuarios u ON u.id = ua.usuario_id"
                + " WHERE u.usuario = 'ag_admin2'", Long.class)).isEqualTo(List.of(BUESACO));
    }

    @Test
    void anInactiveAgencyIsNotOfferedAndOneActiveLeftLogsInDirectly() throws Exception {
        jdbc.update("UPDATE agencias SET activa = false WHERE id = ?", EL_TAMBO);
        create("ag_inactiva", "990000713", Roles.USUARIO, BUESACO, EL_TAMBO);
        login("ag_inactiva", null).andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.agencyId").value(BUESACO));
    }
}
