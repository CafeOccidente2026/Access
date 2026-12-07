"""
Pone el prefijo del punto al numero de anuncio de las compras cargadas de Access (decision del 18-nov).

Formato del 7-dic: la web guarda el anuncio como "TA3490" (agencias.prefijo_punto + numero, V40). Las compras que
cargo migrar_punto.py cuando la agencia aun no tenia prefijo_punto quedan con "3490", y las de antes, con "SDTA-3490";
las dos pasan a "TA3490". Con otro formato, Kilos Entregados de los cupos no las suma.
Sin prefijo_punto no se adivina: se dejan y se avisa (el Administrador lo pone en Usuarios > Agencias).

Uso:
  python scripts/corregir_anuncio_prefijo.py --base cafeoccidente_test            modo prueba: deshace al final
  python scripts/corregir_anuncio_prefijo.py --base cafeoccidente --aplicar       respaldo pg_dump y guarda

Es un script de datos de un ambiente: nunca va en Flyway. Idempotente: solo toca los que no tienen ya el formato.
"""

import argparse


import bd
from migrar_punto import BACKEND_DIR, backup, dotenv_values

# Tablas que guardan el numero de anuncio de display ("TA3490").
TABLES = ("compras_cafe_seco", "compras_cafe_verde", "compras_pasilla", "compras_anunciadas")


def fix_announcement_prefixes(cur):
    """Deja el anuncio como prefijo del punto + numero (TA3490). Devuelve {tabla: filas cambiadas}."""
    changed = {}
    for table in TABLES:
        cur.execute(
            f"UPDATE {table} t SET numero_anuncio = a.prefijo_punto || substring(t.numero_anuncio FROM '([0-9]+)$')"
            " FROM agencias a WHERE a.id = t.agencia_id AND a.prefijo_punto IS NOT NULL"
            " AND t.numero_anuncio ~ '^[^0-9]*[0-9]+$'"
            " AND t.numero_anuncio <> a.prefijo_punto || substring(t.numero_anuncio FROM '([0-9]+)$')"
        )
        changed[table] = cur.rowcount
    return changed


def without_prefix(cur):
    """Filas de agencias sin prefijo del punto: {tabla: filas}."""
    left = {}
    for table in TABLES:
        cur.execute(f"SELECT count(*) FROM {table} t JOIN agencias a ON a.id = t.agencia_id"
                    " WHERE a.prefijo_punto IS NULL")
        left[table] = cur.fetchone()[0]
    return left


def connect(base):
    return bd.connect(base, dotenv_values(BACKEND_DIR / ".env"))


def main():
    parser = argparse.ArgumentParser(description="Prefijo del punto en el numero de anuncio de las compras de Access.")
    parser.add_argument("--base", required=True, help="cafeoccidente_test, cafeoccidente u otra base local")
    parser.add_argument("--aplicar", action="store_true", help="guarda los cambios (sin esto, modo prueba)")
    args = parser.parse_args()
    if args.aplicar:
        print(f"Respaldo: {backup(args.base, 'corregir_anuncio_prefijo')}")
    conn = connect(args.base)
    try:
        with conn.cursor() as cur:
            for table, rows in fix_announcement_prefixes(cur).items():
                print(f"  {table}: {rows} con prefijo")
            for table, rows in without_prefix(cur).items():
                if rows:
                    print(f"  {table}: {rows} sin prefijo: la agencia no tiene prefijo del punto (el Administrador"
                          " lo pone en Usuarios > Agencias)")
        if args.aplicar:
            conn.commit()
            print("Cambios guardados.")
        else:
            conn.rollback()
            print("Modo prueba (sin --aplicar): no se guardo nada.")
    finally:
        conn.close()


if __name__ == "__main__":
    main()
