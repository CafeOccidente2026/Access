"""
Check de foto_carga.py sin base (sin framework): python scripts/test_foto_carga.py
Datos inventados.
"""
from foto_carga import SKIPPED, numeric_columns, table_sql


def check_numeric_columns():
    # Se suman las cifras del negocio (kilos, valores, consecutivos); nunca ids ni llaves, que cambian entre bases.
    columns = [("id", "bigint"), ("agencia_id", "bigint"), ("kilos", "numeric"), ("valor", "numeric"),
               ("numero_factura", "integer"), ("nombre", "character varying"), ("fecha", "date")]
    assert numeric_columns(columns) == ["kilos", "valor", "numero_factura"]


def check_table_sql():
    # Con agencia_id: por agencia (por nombre, no por id). Sin agencia_id: toda la tabla.
    by_agency = table_sql("compras", ["agencia_id", "kilos"], ["kilos"])
    assert "GROUP BY" in by_agency and "agencias" in by_agency and 'sum(t."kilos")' in by_agency
    whole = table_sql("terceros", ["id", "identificacion"], [])
    assert "GROUP BY" not in whole and "count(*)" in whole


def check_skipped():
    # Lo que no es de la carga de Access (usuarios, permisos, historial, Flyway) no entra en la foto.
    assert {"usuarios", "permisos", "historial_cambios", "flyway_schema_history"} <= SKIPPED


def main():
    check_numeric_columns()
    check_table_sql()
    check_skipped()
    print("OK")


if __name__ == "__main__":
    main()
