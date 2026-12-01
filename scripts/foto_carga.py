"""
Foto de lo cargado desde Access, para comparar dos bases (2-dic): el ensayo en produccion contra cafeoccidente_migracion.
Solo lee (la sesion es de solo lectura). Por tabla: filas y suma de cada cifra (kilos, valores, consecutivos), por
agencia (por nombre) si la tabla tiene agencia_id. Sin ids ni llaves: cambian de una base a otra aunque los datos
sean los mismos. Deja fuera lo que no viene de Access (usuarios, permisos, historial, Flyway).

Uso (local, o la nube con las variables PG* de bd.py):
  python scripts/foto_carga.py --base cafeoccidente_migracion > foto_migracion.txt
  python scripts/foto_carga.py --base cafeoccidente > foto_produccion.txt
  diff foto_migracion.txt foto_produccion.txt        (lo esperado: nada)
Las fotos tienen cifras reales: se guardan FUERA del repositorio.
"""
import argparse

import bd
from migrar_punto import BACKEND_DIR, dotenv_values

SKIPPED = {"usuarios", "permisos", "historial_cambios", "flyway_schema_history", "cargas_cupos_ness"}
NUMERIC = {"numeric", "integer", "bigint", "smallint", "double precision", "real"}


def numeric_columns(columns):
    """Columnas con cifras del negocio: numericas, sin el id ni las llaves (*_id)."""
    return [name for name, kind in columns if kind in NUMERIC and name != "id" and not name.endswith("_id")]


def table_sql(table, names, numbers):
    """Filas y sumas de la tabla; por agencia (nombre) si tiene agencia_id."""
    sums = "".join(f', sum(t."{n}")' for n in numbers)
    if "agencia_id" in names:
        return (f"SELECT coalesce(a.nombre, '(sin agencia)'), count(*){sums}"
                f' FROM "{table}" t LEFT JOIN agencias a ON a.id = t.agencia_id GROUP BY a.nombre ORDER BY a.nombre')
    return f"SELECT '(toda la tabla)', count(*){sums}" + f' FROM "{table}" t'


def photo(cur):
    cur.execute("SELECT table_name, column_name, data_type FROM information_schema.columns"
                " WHERE table_schema = 'public' AND table_name IN (SELECT table_name FROM information_schema.tables"
                " WHERE table_schema = 'public' AND table_type = 'BASE TABLE') ORDER BY table_name, ordinal_position")
    tables = {}
    for table, column, kind in cur.fetchall():
        tables.setdefault(table, []).append((column, kind))
    lines = []
    for table in sorted(set(tables) - SKIPPED):
        numbers = numeric_columns(tables[table])
        cur.execute(table_sql(table, [c for c, _ in tables[table]], numbers))
        for agency, rows, *totals in cur.fetchall():
            detail = " ".join(f"{n}={t}" for n, t in zip(numbers, totals))
            lines.append(f"{table} | {agency} | filas={rows}" + (f" | {detail}" if detail else ""))
    return lines


def main():
    parser = argparse.ArgumentParser(description="Foto de lo cargado desde Access (solo lee).")
    parser.add_argument("--base", required=True)
    args = parser.parse_args()
    conn = bd.connect(args.base, dotenv_values(BACKEND_DIR / ".env"))
    conn.set_session(readonly=True)
    try:
        with conn.cursor() as cur:
            print("\n".join(photo(cur)))
    finally:
        conn.close()


if __name__ == "__main__":
    main()
