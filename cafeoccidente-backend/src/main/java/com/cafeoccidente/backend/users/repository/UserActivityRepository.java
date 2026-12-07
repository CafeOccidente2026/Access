package com.cafeoccidente.backend.users.repository;

import java.util.Arrays;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * Si un usuario tiene actividad (pedido del area, 3-dic): solo se elimina un usuario que no aparece en ningun registro.
 * Cuenta las llaves que apuntan a usuarios (menos los permisos que recibio, que se borran con el) y las columnas que
 * lo nombran sin llave: creado_por en pasilla, verde, anunciadas y remisiones, y la cedula del fiel.
 */
@Repository
public class UserActivityRepository {

    /** Tabla y columna con el id del usuario. Un test compara esta lista con las llaves de la base. */
    static final List<String[]> BY_ID = List.of(
            new String[] {"anulaciones", "usuario_id"},
            new String[] {"cargas_cupos_ness", "usuario_id"},
            new String[] {"compras_anunciadas", "creado_por_usuario_id"},
            new String[] {"compras_cafe_seco", "creado_por_usuario_id"},
            new String[] {"compras_cafe_seco", "anulado_por_usuario_id"},
            new String[] {"compras_cafe_seco", "corregida_por_usuario_id"},
            new String[] {"compras_cafe_verde", "creado_por_usuario_id"},
            new String[] {"compras_cafe_verde", "anulado_por_usuario_id"},
            new String[] {"compras_cafe_verde", "corregida_por_usuario_id"},
            new String[] {"compras_pasilla", "creado_por_usuario_id"},
            new String[] {"compras_pasilla", "anulado_por_usuario_id"},
            new String[] {"compras_pasilla", "corregida_por_usuario_id"},
            new String[] {"contabilizaciones", "creado_por_usuario_id"},
            new String[] {"historial_cambios", "usuario_id"},
            new String[] {"permisos", "concedido_por"},
            new String[] {"remesas", "creado_por_usuario_id"},
            new String[] {"remesas", "desmarcado_por_usuario_id"},
            new String[] {"remisiones", "creado_por_usuario_id"},
            new String[] {"remisiones", "anulada_por_usuario_id"});

    /** Tabla y columna con la cedula del fiel. */
    static final List<String[]> BY_ID_NUMBER = List.of(
            new String[] {"registros_control", "cedula_fiel"},
            new String[] {"cuentas_por_cobrar", "cedula_fiel"});

    private static final String SQL = sql();

    private final JdbcTemplate jdbc;

    public UserActivityRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public boolean hasActivity(Long userId, String idNumber) {
        Object[] params = new Object[BY_ID.size() + BY_ID_NUMBER.size()];
        Arrays.fill(params, 0, BY_ID.size(), userId);
        Arrays.fill(params, BY_ID.size(), params.length, idNumber);
        return Boolean.TRUE.equals(jdbc.queryForObject(SQL, Boolean.class, params));
    }

    private static String sql() {
        StringBuilder sql = new StringBuilder("SELECT ");
        String or = "";
        for (List<String[]> columns : List.of(BY_ID, BY_ID_NUMBER)) {
            for (String[] c : columns) {
                sql.append(or).append("EXISTS (SELECT 1 FROM ").append(c[0]).append(" WHERE ").append(c[1]).append(" = ?)");
                or = " OR ";
            }
        }
        return sql.toString();
    }
}
