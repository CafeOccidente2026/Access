package com.cafeoccidente.backend.users.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

/** Si una tabla nueva nombra al usuario, este test obliga a contarla como actividad antes de dejar eliminarlo. */
@SpringBootTest
class UserActivityRepositoryTest {

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void everyColumnThatNamesAUserCountsAsActivity() {
        // Las llaves hacia usuarios y las columnas *usuario_id sin llave; los permisos recibidos y las agencias permitidas
        // (V38) se borran con el usuario.
        List<String> inTheDatabase = jdbc.queryForList("""
                SELECT c.conrelid::regclass::text || '.' || a.attname FROM pg_constraint c
                  JOIN pg_attribute a ON a.attrelid = c.conrelid AND a.attnum = c.conkey[1]
                 WHERE c.confrelid = 'usuarios'::regclass AND c.contype = 'f'
                UNION
                SELECT table_name || '.' || column_name FROM information_schema.columns
                 WHERE table_schema = current_schema() AND table_name <> 'usuarios'
                   AND (column_name LIKE '%usuario_id' OR column_name = 'cedula_fiel')
                """, String.class).stream().filter(c -> !c.equals("permisos.usuario_id") && !c.equals("usuarios_agencias.usuario_id")).toList();
        List<String> counted = java.util.stream.Stream.concat(UserActivityRepository.BY_ID.stream(),
                UserActivityRepository.BY_ID_NUMBER.stream()).map(c -> c[0] + "." + c[1]).toList();
        assertThat(counted).containsExactlyInAnyOrderElementsOf(inTheDatabase);
    }
}
