"""
Check de corregir_anuncio_prefijo.py contra cafeoccidente_test, todo en una transaccion que se deshace (no deja nada):
python scripts/test_corregir_anuncio_prefijo.py

Usa numeros de anuncio inventados (987654, SDXX-5 y XX6) sobre filas que ya existen en la base de pruebas.
"""

from corregir_anuncio_prefijo import TABLES, connect, fix_announcement_prefixes, without_prefix


def two_rows(cur, table):
    """Dos filas de la tabla de una agencia con prefijo del punto, con el prefijo."""
    cur.execute(f"SELECT t.id, a.prefijo_punto FROM {table} t JOIN agencias a ON a.id = t.agencia_id"
                " WHERE a.prefijo_punto IS NOT NULL ORDER BY t.id LIMIT 3")
    return cur.fetchall()


def main():
    conn = connect("cafeoccidente_test")
    try:
        with conn.cursor() as cur:
            checked = 0
            for table in TABLES:
                rows = two_rows(cur, table)
                if len(rows) < 3:
                    continue
                (bare, prefix), (dashed, _), (other, _) = rows
                # 7-dic: el numero solo (carga vieja), el viejo SDXX-5 y uno con otro prefijo pasan al del punto.
                cur.execute(f"UPDATE {table} SET numero_anuncio = '987654' WHERE id = %s", (bare,))
                cur.execute(f"UPDATE {table} SET numero_anuncio = 'SDXX-5' WHERE id = %s", (dashed,))
                cur.execute(f"UPDATE {table} SET numero_anuncio = 'XX6' WHERE id = %s", (other,))

                fix_announcement_prefixes(cur)

                for ident, expected in ((bare, f"{prefix}987654"), (dashed, f"{prefix}5"), (other, f"{prefix}6")):
                    cur.execute(f"SELECT numero_anuncio FROM {table} WHERE id = %s", (ident,))
                    assert cur.fetchone()[0] == expected, (table, expected)
                checked += 1
            # Una segunda corrida no cambia nada mas.
            assert sum(fix_announcement_prefixes(cur).values()) == 0
            assert checked > 0, "la base de pruebas no tiene compras"

            # Sin prefijo del punto no se adivina: queda el numero y se avisa.
            cur.execute("SELECT t.id, t.agencia_id FROM compras_cafe_seco t JOIN agencias a ON a.id = t.agencia_id"
                        " WHERE a.prefijo_punto IS NOT NULL LIMIT 1")
            ident, agency = cur.fetchone()
            cur.execute("UPDATE agencias SET prefijo_punto = NULL WHERE id = %s", (agency,))
            cur.execute("UPDATE compras_cafe_seco SET numero_anuncio = '4556' WHERE id = %s", (ident,))
            fix_announcement_prefixes(cur)
            cur.execute("SELECT numero_anuncio FROM compras_cafe_seco WHERE id = %s", (ident,))
            assert cur.fetchone()[0] == "4556"
            assert without_prefix(cur)["compras_cafe_seco"] > 0
    finally:
        conn.rollback()
        conn.close()
    print(f"OK ({checked} tablas)")


if __name__ == "__main__":
    main()
