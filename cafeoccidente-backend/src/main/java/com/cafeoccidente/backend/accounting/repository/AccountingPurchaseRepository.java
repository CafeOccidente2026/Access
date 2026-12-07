package com.cafeoccidente.backend.accounting.repository;

import com.cafeoccidente.backend.accounting.dto.AccountingPurchase;
import com.cafeoccidente.backend.accounting.dto.AccountingSummaryRow;
import com.cafeoccidente.backend.accounting.dto.PendingPurchase;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

/** Las compras de seco, verde y pasilla para el contabilizado (columna contab, V41). */
@Repository
public class AccountingPurchaseRepository {

    /** Lo que leen las consultas del central de cada compra; ciudad = terceros.ciudad (Asociados.Ciu). */
    private static final String PENDING_COLUMNS = "SELECT p.id, p.estado, p.agencia_id, a.nombre AS agency_name,"
            + " p.fecha_compra, p.numero_factura, f.codigo AS fund_code, pr.codigo AS product_code, p.especial, p.cedula,"
            + " COALESCE(p.cedula_registro, u.cedula) AS registrar_id_number, u.usuario AS registrar_username,"
            + " t.ciudad, p.kilos_netos, p.vr_inventario, p.aporte_asociado, p.descuento_cooperativo, p.retefuente,"
            + " p.descuento_financiero, p.otros_descuentos, p.neto_a_pagar, rc.porcentaje_retencion FROM ";
    private static final String PENDING_JOINS = " p JOIN agencias a ON a.id = p.agencia_id"
            + " JOIN fondos f ON f.id = p.fondo_id LEFT JOIN productos pr ON pr.id = p.producto_id"
            + " LEFT JOIN terceros t ON t.identificacion = p.cedula LEFT JOIN usuarios u ON u.id = p.creado_por_usuario_id"
            + " LEFT JOIN registros_control rc ON rc.agencia_id = p.agencia_id AND rc.activo"
            + " WHERE NOT p.contab FOR UPDATE OF p";
    /** Cada tabla con su consulta fija: bloquea sus filas sin contabilizar hasta el fin de la transaccion. */
    private static final Map<String, String> PENDING = Map.of(
            "compras_cafe_seco", PENDING_COLUMNS + "compras_cafe_seco" + PENDING_JOINS,
            "compras_cafe_verde", PENDING_COLUMNS + "compras_cafe_verde" + PENDING_JOINS,
            "compras_pasilla", PENDING_COLUMNS + "compras_pasilla" + PENDING_JOINS);
    private static final Map<String, String> MARK = Map.of(
            "compras_cafe_seco", "UPDATE compras_cafe_seco SET contab = true WHERE id IN (:ids) AND NOT contab",
            "compras_cafe_verde", "UPDATE compras_cafe_verde SET contab = true WHERE id IN (:ids) AND NOT contab",
            "compras_pasilla", "UPDATE compras_pasilla SET contab = true WHERE id IN (:ids) AND NOT contab");
    /** Solo las tablas de cafe verde llevan las cuentas CV (Kilos_Verdes > 0 en Access). */
    private static final String GREEN_TABLE = "compras_cafe_verde";
    private static final List<String> TABLES = List.of("compras_cafe_seco", GREEN_TABLE, "compras_pasilla");

    private static final String SUMMARY = "SELECT a.id, a.nombre, f.codigo,"
            + " count(*) FILTER (WHERE c.contab) AS accounted, COALESCE(sum(c.vr_inventario) FILTER (WHERE c.contab), 0)"
            + " AS accounted_value, count(*) FILTER (WHERE NOT c.contab) AS pending,"
            + " COALESCE(sum(c.vr_inventario) FILTER (WHERE NOT c.contab), 0) AS pending_value FROM ("
            + " SELECT agencia_id, fondo_id, contab, vr_inventario FROM compras_cafe_seco WHERE estado = 'VALIDA'"
            + " UNION ALL SELECT agencia_id, fondo_id, contab, vr_inventario FROM compras_cafe_verde WHERE estado = 'VALIDA'"
            + " UNION ALL SELECT agencia_id, fondo_id, contab, vr_inventario FROM compras_pasilla WHERE estado = 'VALIDA'"
            + ") c JOIN agencias a ON a.id = c.agencia_id JOIN fondos f ON f.id = c.fondo_id"
            + " GROUP BY a.id, a.nombre, f.codigo ORDER BY a.nombre, f.codigo";

    private final NamedParameterJdbcTemplate jdbc;

    public AccountingPurchaseRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** Un contabilizado a la vez en toda la base, hasta el fin de la transaccion (doble clic, dos pestanas). */
    public void lockAccounting() {
        jdbc.getJdbcTemplate().execute("SELECT pg_advisory_xact_lock(29)");
    }

    /** Todas las compras sin contabilizar, bloqueadas: no se anulan ni se corrigen mientras se contabilizan. */
    public List<PendingPurchase> lockPending() {
        List<PendingPurchase> all = new ArrayList<>();
        for (String table : TABLES) {
            all.addAll(jdbc.query(PENDING.get(table), (rs, i) -> pending(table, rs)));
        }
        return all;
    }

    private static PendingPurchase pending(String table, ResultSet rs) throws SQLException {
        AccountingPurchase purchase = new AccountingPurchase(rs.getLong("agencia_id"),
                rs.getObject("fecha_compra", java.time.LocalDate.class), rs.getInt("numero_factura"),
                rs.getString("fund_code"), GREEN_TABLE.equals(table), rs.getString("product_code"),
                rs.getString("especial"), rs.getString("cedula"), rs.getString("registrar_id_number"),
                rs.getString("ciudad"), rs.getBigDecimal("kilos_netos"), rs.getBigDecimal("vr_inventario"),
                rs.getBigDecimal("aporte_asociado"), rs.getBigDecimal("descuento_cooperativo"),
                rs.getBigDecimal("retefuente"), rs.getBigDecimal("descuento_financiero"),
                rs.getBigDecimal("otros_descuentos"), rs.getBigDecimal("neto_a_pagar"),
                rs.getBigDecimal("porcentaje_retencion"));
        return new PendingPurchase(table, rs.getLong("id"), "ANULADA".equals(rs.getString("estado")),
                rs.getString("registrar_username"), rs.getString("agency_name"), purchase);
    }

    /** Marca contabilizadas las compras dadas; devuelve cuantas cambio. */
    public int markAccounted(List<PendingPurchase> purchases) {
        int marked = 0;
        for (String table : TABLES) {
            List<Long> ids = purchases.stream().filter(p -> p.table().equals(table)).map(PendingPurchase::id).toList();
            if (!ids.isEmpty()) {
                marked += jdbc.update(MARK.get(table), Map.of("ids", ids));
            }
        }
        return marked;
    }

    public List<AccountingSummaryRow> summary() {
        return jdbc.query(SUMMARY, (rs, i) -> new AccountingSummaryRow(rs.getLong("id"), rs.getString("nombre"),
                rs.getString("codigo"), rs.getLong("accounted"), rs.getBigDecimal("accounted_value"),
                rs.getLong("pending"), rs.getBigDecimal("pending_value")));
    }
}
