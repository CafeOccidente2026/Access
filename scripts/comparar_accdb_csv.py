"""
Compara un .accdb DIRECTAMENTE contra los CSV que exporto exportar_access_csv.py: las 14 tablas, todas las filas,
campo por campo (ensayos del 24 al 28-nov). No usa el formateador del exportador: cada celda del CSV se convierte al
tipo de la columna en Access y se compara con el valor que devuelve el driver. Las tablas con Id se emparejan por Id;
las que no lo tienen, como multiconjunto, y la fila sobrante con la mas parecida para decir que campo difiere.
Solo lectura. Sale con codigo 1 si hay alguna diferencia.
Uso: python scripts/comparar_accdb_csv.py <archivo.accdb> <carpeta de los CSV> <detalle.txt>
"""
import csv
import sys
from collections import Counter
from datetime import datetime
from decimal import Decimal
from pathlib import Path

TABLES = {"anuncios": "Anuncios", "asociados": "Asociados", "caja": "Caja", "cajamenor": "CajaMenor",
          "compras_a_futuro": "COMPRAS A FUTURO", "compras": "COMPRAS", "cupos": "CUPOS", "empaque": "Empaque",
          "inventario": "INVENTARIO", "ness": "NESS", "producto": "PRODUCTO", "rangosinc": "RangosInc",
          "regcontrol": "RegControl", "suministros": "Suministros"}


def norm_access(value):
    if isinstance(value, str) and value == "":
        return None
    if isinstance(value, float):
        return ("f", value)
    if isinstance(value, (int, Decimal)) and not isinstance(value, bool):
        return ("n", Decimal(value))
    return value


def norm_csv(text, kind):
    if text == "":
        return None
    if kind is bool:
        return {"t": True, "f": False}.get(text, ("?", text))
    if kind is datetime:
        return datetime.strptime(text, "%Y-%m-%d %H:%M:%S")
    if kind is float:
        return ("f", float(text))
    if kind in (int, Decimal):
        return ("n", Decimal(text))
    return text


def by_id_differences(cols, keep, access, ids, csv_rows):
    """Diferencias de una tabla con Id: cada fila de Access contra la del CSV con su mismo Id."""
    csv_by_id = dict(zip(ids, csv_rows))
    diffs = []
    for rid, row in access:
        other = csv_by_id.pop(rid, None)
        if other is None:
            diffs.append(f"  Id {rid}: esta en Access y no en el CSV")
        elif other != row:
            diffs.append(f"  Id {rid}: " + "; ".join(f"{cols[keep[i]]}: Access {a!r} / CSV {b!r}"
                                                  for i, (a, b) in enumerate(zip(row, other)) if a != b))
    return diffs + [f"  Id {rid}: esta en el CSV y no en Access" for rid in csv_by_id]


def multiset_differences(cols, keep, access, csv_rows):
    """Diferencias de una tabla sin Id: multiconjunto; lo que sobra se empareja con la fila mas parecida."""
    pending = Counter(csv_rows)
    only_access = []
    for rid, row in access:
        if pending[row]:
            pending[row] -= 1
        else:
            only_access.append((rid, row))
    only_csv = list(pending.elements())
    diffs = []
    for rid, row in only_access:
        best = max(only_csv, key=lambda c: sum(a == b for a, b in zip(row, c)), default=None)
        if best is None:
            diffs.append(f"  Id {rid}: esta en Access y no en el CSV: {row}")
            continue
        only_csv.remove(best)
        fields = [f"{cols[keep[i]]}: Access {a!r} / CSV {b!r}" for i, (a, b) in enumerate(zip(row, best)) if a != b]
        diffs.append(f"  Id {rid}: " + "; ".join(fields))
    return diffs + [f"  esta en el CSV y no en Access: {row}" for row in only_csv]


def compare(accdb, folder, out):
    """Filas con diferencias entre el .accdb y sus CSV; el resumen sale por pantalla y el detalle va a out."""
    import pyodbc

    point = Path(accdb).stem
    cn = pyodbc.connect(rf"DRIVER={{Microsoft Access Driver (*.mdb, *.accdb)}};DBQ={Path(accdb).resolve()};"
                        "ReadOnly=1;", autocommit=True, readonly=True)
    cur = cn.cursor()
    total = 0
    for name, table in TABLES.items():
        cur.execute(f"SELECT * FROM [{table}]")
        cols = [d[0] for d in cur.description]
        kinds = [d[1] for d in cur.description]
        id_pos = next((i for i, c in enumerate(cols) if c.lower() == "id"), None)
        keep = [i for i in range(len(cols)) if i != id_pos]
        access = [(r[id_pos] if id_pos is not None else None, tuple(norm_access(r[i]) for i in keep))
                  for r in cur.fetchall()]
        with open(Path(folder) / f"{name}_migrar.csv", encoding="utf-8") as f:
            reader = csv.reader(f)
            header = next(reader)
            raw = list(reader)
        by_id = header[:1] == ["id_access"]
        ids = []
        if by_id:  # 25-nov: el CSV trae el Id de Access: se empareja por Id
            header, ids, raw = header[1:], [int(r[0]) for r in raw], [r[1:] for r in raw]
        if header != [cols[i].lower() for i in keep]:
            out.write(f"{point}.{name}: COLUMNAS DISTINTAS csv={header}\n")
            total += 1
        csv_rows = [tuple(norm_csv(t, kinds[i]) for t, i in zip(r, keep)) for r in raw]
        diffs = (by_id_differences(cols, keep, access, ids, csv_rows) if by_id
                 else multiset_differences(cols, keep, access, csv_rows))
        total += len(diffs)
        status = ("iguales" + (" (por Id)" if by_id else "")) if not diffs else f"{len(diffs)} DIFERENTES"
        print(f"{point:12} {name:17} Access {len(access):6}  CSV {len(raw):6}  {status}")
        if diffs:
            out.write(f"== {point}.{name}\n" + "\n".join(diffs) + "\n")
    cn.close()
    return total


if __name__ == "__main__":
    with open(sys.argv[3], "w", encoding="utf-8") as detail:
        differences = compare(sys.argv[1], sys.argv[2], detail)
    print(f"{Path(sys.argv[1]).stem}: {differences} filas con diferencias")
    sys.exit(1 if differences else 0)
