"""
Check de migrar_punto.mark_access_accounted contra cafeoccidente_test, en una transaccion que se deshace:
python scripts/test_marcar_contabilizadas.py

RF-29 (7-dic): todo lo que se carga de Access ya esta contabilizado en el central; entra con contab = 1. Una compra nueva
de la web entra en 0 (V41) y la carga no toca las de otras agencias.
"""

import bd
from migrar_punto import BACKEND_DIR, dotenv_values, mark_access_accounted

TABLES = ("compras_cafe_seco", "compras_cafe_verde", "compras_pasilla")


def main():
    conn = bd.connect("cafeoccidente_test", dotenv_values(BACKEND_DIR / ".env"))
    try:
        with conn.cursor() as cur:
            cur.execute("SELECT agencia_id FROM compras_cafe_seco GROUP BY agencia_id ORDER BY count(*) DESC LIMIT 1")
            point = cur.fetchone()[0]
            cur.execute("SELECT min(id) FROM agencias WHERE id <> %s", (point,))
            other = cur.fetchone()[0]
            # Una compra de otra agencia (copia de una del punto, con otra factura).
            cur.execute("SELECT string_agg(column_name, ', ') FROM information_schema.columns"
                        " WHERE table_name = 'compras_cafe_seco' AND column_name NOT IN ('id', 'anio', 'agencia_id',"
                        " 'numero_factura', 'remesa_id', 'compra_anunciada_id')")
            columns = cur.fetchone()[0]
            cur.execute(f"INSERT INTO compras_cafe_seco ({columns}, agencia_id, numero_factura) SELECT {columns}, %s,"
                        " 990201 FROM compras_cafe_seco WHERE agencia_id = %s ORDER BY id LIMIT 1", (other, point))
            for table in TABLES:
                cur.execute(f"UPDATE {table} SET contab = false WHERE agencia_id IN (%s, %s)", (point, other))
            cur.execute("SELECT column_default FROM information_schema.columns"
                        " WHERE table_name = 'compras_cafe_seco' AND column_name = 'contab'")
            assert cur.fetchone()[0] == "false", "V41: lo nuevo de la web entra en 0"

            marked = mark_access_accounted(cur, point)

            assert marked["compras_cafe_seco"] > 0, marked
            for table in TABLES:
                cur.execute(f"SELECT count(*) FROM {table} WHERE agencia_id = %s AND NOT contab", (point,))
                assert cur.fetchone()[0] == 0, table
            cur.execute("SELECT count(*) FROM compras_cafe_seco WHERE agencia_id = %s AND NOT contab", (other,))
            assert cur.fetchone()[0] > 0, "no toca las compras de otra agencia"
    finally:
        conn.rollback()
        conn.close()
    print(f"OK: las compras de Access del punto quedan contabilizadas ({marked})")


if __name__ == "__main__":
    main()
