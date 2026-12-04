package com.cafeoccidente.backend.users.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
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
 * Gestion de usuarios (pedido del area, 3-dic): editar todos los datos con su historial, clave mas segura, cerrar las
 * sesiones al cambiar lo que identifica al usuario, y eliminar solo un usuario sin actividad. Sobre la semilla de V2.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class UserEditAndDeleteIntegrationTest {

    private static final String CEDULA = "990000851";
    private static final String OTRA_CEDULA = "990000852";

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

    private User admin;
    private String adminToken;

    @BeforeEach
    void signIn() {
        admin = user("gu_admin", Roles.ADMINISTRADOR, null, "clave-admin-01");
        adminToken = token(admin);
    }

    private User user(String username, String role, String idNumber, String password) {
        User user = new User();
        user.setUsername(username);
        user.setIdNumber(idNumber);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setRole(roles.findByName(role).orElseThrow());
        user.setAgency(agencies.findById(1L).orElseThrow());
        return users.saveAndFlush(user);
    }

    private String token(User user) {
        return "Bearer " + jwtService.generateToken(new SecurityUser(user));
    }

    private long roleId(String role) {
        return roles.findByName(role).orElseThrow().getId();
    }

    private static String q(String value) {
        return value == null ? "null" : "\"" + value + "\"";
    }

    /** Cuerpo completo de la edicion: lo que no cambia se manda igual (como lo hace la pantalla). */
    private String body(String username, String idNumber, String firstName, String lastName, String role, long agencyId,
            boolean active, String password) {
        return "{\"username\": " + q(username) + ", \"idNumber\": " + q(idNumber) + ", \"firstName\": " + q(firstName)
                + ", \"secondName\": null, \"lastName\": " + q(lastName) + ", \"secondLastName\": null, \"roleId\": "
                + roleId(role) + ", \"agencyId\": " + agencyId + ", \"active\": " + active + ", \"password\": "
                + q(password) + "}";
    }

    private ResultActions update(long id, String body) throws Exception {
        return mockMvc.perform(put("/api/users/" + id).header("Authorization", adminToken)
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private ResultActions remove(long id) throws Exception {
        return mockMvc.perform(delete("/api/users/" + id).header("Authorization", adminToken));
    }

    private void sessionWorks(String token, boolean works) throws Exception {
        mockMvc.perform(get("/api/me").header("Authorization", token))
                .andExpect(works ? status().isOk() : status().isUnauthorized());
    }

    private List<Map<String, Object>> history(String entity, long entityId) {
        return jdbc.queryForList("SELECT accion, usuario_id, antes::text AS antes, despues::text AS despues"
                + " FROM historial_cambios WHERE entidad = ? AND entidad_id = ? ORDER BY id", entity, entityId);
    }

    private void tercero(String idNumber, String firstName, String lastName) {
        jdbc.update("INSERT INTO terceros (identificacion, primer_nombre, primer_apellido, direccion, telefono, tipo, agencia_id)"
                + " VALUES (?, ?, ?, '-', '-', 'C', 1)", idNumber, firstName, lastName);
    }

    // ---------- 1. Editar todos los datos ----------

    @Test
    void everyFieldCanBeEditedAndEachChangeIsInTheHistoryWithWhoDidIt() throws Exception {
        User ana = user("gu_ana", Roles.USUARIO, CEDULA, "clave-ana-001");
        tercero(CEDULA, "ANA", "PEREZ");

        update(ana.getId(), body("gu_ana_maria", OTRA_CEDULA, "ANA MARIA", "PEREZ", Roles.OPERACIONES, 4, true, null))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("gu_ana_maria"))
                .andExpect(jsonPath("$.idNumber").value(OTRA_CEDULA))
                .andExpect(jsonPath("$.roleName").value(Roles.OPERACIONES))
                .andExpect(jsonPath("$.agencyName").value("El Tambo"))
                .andExpect(jsonPath("$.firstName").value("ANA MARIA"))
                .andExpect(jsonPath("$.lastName").value("PEREZ"));

        Map<String, Object> change = history("USUARIO", ana.getId()).getLast();
        assertThat(change.get("usuario_id")).isEqualTo(admin.getId());
        assertThat((String) change.get("antes")).contains("gu_ana").contains(CEDULA).contains(Roles.USUARIO);
        assertThat((String) change.get("despues")).contains("gu_ana_maria").contains(OTRA_CEDULA).contains(Roles.OPERACIONES);
        // La cedula nueva no existia en terceros: se le crea su tercero, y los nombres van ahi (cambio de TERCERO).
        Long newTercero = jdbc.queryForObject("SELECT id FROM terceros WHERE identificacion = ?", Long.class, OTRA_CEDULA);
        Map<String, Object> names = history("TERCERO", newTercero).getLast();
        assertThat(names.get("usuario_id")).isEqualTo(admin.getId());
        assertThat((String) names.get("despues")).contains("ANA MARIA");
        // El tercero de la cedula anterior queda como estaba.
        assertThat(jdbc.queryForObject("SELECT primer_nombre FROM terceros WHERE identificacion = ?", String.class, CEDULA))
                .isEqualTo("ANA");
    }

    @Test
    void theNamesAreEditedInTheTerceroOfTheIdNumber() throws Exception {
        User ana = user("gu_nombres", Roles.USUARIO, CEDULA, "clave-ana-001");
        tercero(CEDULA, "ANA", "PEREZ");
        update(ana.getId(), body("gu_nombres", CEDULA, "ANA LUCIA", "PEREZ GOMEZ", Roles.USUARIO, 1, true, null))
                .andExpect(status().isOk());
        entityManager.flush();
        assertThat(jdbc.queryForMap("SELECT primer_nombre, primer_apellido FROM terceros WHERE identificacion = ?", CEDULA))
                .containsEntry("primer_nombre", "ANA LUCIA").containsEntry("primer_apellido", "PEREZ GOMEZ");
        Long tercero = jdbc.queryForObject("SELECT id FROM terceros WHERE identificacion = ?", Long.class, CEDULA);
        assertThat((String) history("TERCERO", tercero).getLast().get("antes")).contains("ANA").contains("PEREZ");
    }

    @Test
    void theUsernameAndTheIdNumberCannotRepeatAnotherUser() throws Exception {
        user("gu_otro", Roles.USUARIO, OTRA_CEDULA, "clave-otro-01");
        User ana = user("gu_repetido", Roles.USUARIO, CEDULA, "clave-ana-001");
        update(ana.getId(), body("gu_otro", CEDULA, null, null, Roles.USUARIO, 1, true, null))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Ya existe un usuario con ese nombre de usuario"));
        update(ana.getId(), body("GU_OTRO", CEDULA, null, null, Roles.USUARIO, 1, true, null))
                .andExpect(status().isBadRequest());
        update(ana.getId(), body("gu_repetido", OTRA_CEDULA, null, null, Roles.USUARIO, 1, true, null))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Ya existe un usuario con esa cedula"));
    }

    // ---------- 4. Sesiones ----------

    @Test
    void changingTheUsernameOrTheIdNumberClosesTheSessions() throws Exception {
        User ana = user("gu_sesion", Roles.USUARIO, CEDULA, "clave-ana-001");
        String anaToken = token(ana);
        update(ana.getId(), body("gu_sesion_2", CEDULA, null, null, Roles.USUARIO, 1, true, null)).andExpect(status().isOk());
        sessionWorks(anaToken, false);

        User bea = user("gu_sesion_b", Roles.USUARIO, OTRA_CEDULA, "clave-bea-001");
        String beaToken = token(bea);
        update(bea.getId(), body("gu_sesion_b", "990000853", null, null, Roles.USUARIO, 1, true, null)).andExpect(status().isOk());
        sessionWorks(beaToken, false);
    }

    @Test
    void changingOnlyTheNamesKeepsTheSession() throws Exception {
        User ana = user("gu_solo_nombre", Roles.USUARIO, CEDULA, "clave-ana-001");
        tercero(CEDULA, "ANA", "PEREZ");
        String anaToken = token(ana);
        update(ana.getId(), body("gu_solo_nombre", CEDULA, "ANITA", "PEREZ", Roles.USUARIO, 1, true, null))
                .andExpect(status().isOk());
        sessionWorks(anaToken, true);
    }

    // ---------- Contrasena ----------

    @Test
    void thePasswordNeedsTenCharactersWithLettersAndNumbers() throws Exception {
        User ana = user("gu_clave", Roles.USUARIO, CEDULA, "clave-ana-001");
        for (String weak : new String[] {"clave1234", "abcdefghij", "1234567890"}) {
            update(ana.getId(), body("gu_clave", CEDULA, null, null, Roles.USUARIO, 1, true, weak))
                    .andExpect(status().isBadRequest());
        }
        update(ana.getId(), body("gu_clave", CEDULA, null, null, Roles.USUARIO, 1, true, "clave12345")).andExpect(status().isOk());
        mockMvc.perform(post("/api/users").header("Authorization", adminToken).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\": \"gu_corta\", \"idNumber\": \"990000854\", \"password\": \"clave1234\","
                                + " \"roleId\": " + roleId(Roles.USUARIO) + ", \"agencyId\": 1}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void thePasswordCannotBeThePreviousOneNorTheUsernameNorTheIdNumber() throws Exception {
        User ana = user("gu_clave_ana1", Roles.USUARIO, "9900008551", "clave-ana-001");
        update(ana.getId(), body("gu_clave_ana1", "9900008551", null, null, Roles.USUARIO, 1, true, "clave-ana-001"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("La nueva contrasena no puede ser igual a la anterior"));
        update(ana.getId(), body("gu_clave_ana1", "9900008551", null, null, Roles.USUARIO, 1, true, "GU_CLAVE_ANA1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("La contrasena no puede ser el nombre de usuario ni la cedula"));
        User bea = user("gu_clave_bea", Roles.USUARIO, "abc1234567", "clave-bea-001");
        update(bea.getId(), body("gu_clave_bea", "9900008552", null, null, Roles.USUARIO, 1, true, "9900008552a"))
                .andExpect(status().isOk());
        update(bea.getId(), body("gu_clave_bea", "9900008552", null, null, Roles.USUARIO, 1, true, null))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/users").header("Authorization", adminToken).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\": \"gu_nueva12345\", \"idNumber\": \"990000855\", \"password\": \"gu_nueva12345\","
                                + " \"roleId\": " + roleId(Roles.USUARIO) + ", \"agencyId\": 1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("La contrasena no puede ser el nombre de usuario ni la cedula"));
    }

    // ---------- 2. Eliminar ----------

    @Test
    void aUserWithoutActivityIsDeletedWithThePermissionsItReceivedAndItsTerceroStays() throws Exception {
        User ana = user("gu_borrar", Roles.USUARIO, CEDULA, "clave-ana-001");
        tercero(CEDULA, "ANA", "PEREZ");
        jdbc.update("INSERT INTO permisos (usuario_id, pantalla, concedido_por, concedido_en) VALUES (?, 'HISTORIAL', ?, now())",
                ana.getId(), admin.getId());

        remove(ana.getId()).andExpect(status().isNoContent());
        entityManager.flush(); // los borrados llegan a la base (y respetan las llaves)

        assertThat(users.findById(ana.getId())).isEmpty();
        assertThat(jdbc.queryForObject("SELECT count(*) FROM permisos WHERE usuario_id = ?", Long.class, ana.getId())).isZero();
        assertThat(jdbc.queryForObject("SELECT count(*) FROM terceros WHERE identificacion = ?", Long.class, CEDULA)).isOne();
        List<Map<String, Object>> trail = history("USUARIO", ana.getId());
        assertThat(trail.getLast()).containsEntry("accion", "ELIMINAR").containsEntry("usuario_id", admin.getId());
        assertThat((String) trail.getLast().get("antes")).contains("gu_borrar");
        assertThat(history("PERMISO", ana.getId())).extracting(m -> m.get("accion")).contains("RETIRAR");
    }

    @Test
    void aUserWithActivityIsNotDeleted() throws Exception {
        User ana = user("gu_con_registros", Roles.USUARIO, CEDULA, "clave-ana-001");
        // Actividad: historial como autor (una cualquiera de las llaves que apuntan a usuarios).
        jdbc.update("INSERT INTO historial_cambios (fecha, usuario_id, entidad, entidad_id, accion, agencia_id, antes, despues)"
                + " VALUES (now(), ?, 'TERCERO', 1, 'MODIFICAR', 1, '{}'::jsonb, '{}'::jsonb)", ana.getId());
        remove(ana.getId())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Este usuario tiene registros; desactívelo en lugar de eliminarlo"));
        assertThat(users.findById(ana.getId())).isPresent();

        User bea = user("gu_concedio", Roles.ADMINISTRADOR, OTRA_CEDULA, "clave-bea-001");
        User carla = user("gu_recibio", Roles.USUARIO, null, "clave-car-001");
        jdbc.update("INSERT INTO permisos (usuario_id, pantalla, concedido_por, concedido_en) VALUES (?, 'HISTORIAL', ?, now())",
                carla.getId(), bea.getId());
        remove(bea.getId()).andExpect(status().isBadRequest());
    }

    @Test
    void nobodyDeletesHimselfNorTheLastActiveAdministrator() throws Exception {
        remove(admin.getId())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("No puede eliminarse a si mismo"));
        User last = user("gu_ultimo_admin", Roles.ADMINISTRADOR, null, "clave-ult-001");
        jdbc.update("UPDATE usuarios SET activo = false WHERE id NOT IN (?, ?) AND rol_id = ?", last.getId(), admin.getId(),
                roleId(Roles.ADMINISTRADOR));
        jdbc.update("UPDATE usuarios SET activo = false WHERE id = ?", admin.getId());
        remove(last.getId())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Debe quedar al menos un Administrador activo"));
    }

    @Test
    void theDeletedUserSessionNoLongerWorks() throws Exception {
        User ana = user("gu_borrada_sesion", Roles.USUARIO, null, "clave-ana-001");
        String anaToken = token(ana);
        remove(ana.getId()).andExpect(status().isNoContent());
        sessionWorks(anaToken, false);
    }
}
