"""
Compara un punto ya cargado contra su .accdb (ensayos del 24 al 28-nov): filas por tabla, saldos finales por fondo
(Access con la misma regla que los informes de la web, contra los informes de la web), consecutivos y resolucion DIAN.
Solo lectura: lee el .accdb, la base (local o remota, ver bd.py) y los informes por la API.

Uso: python scripts/comparar_punto.py --accdb <archivo.accdb> --carpeta <CSV del punto> --base <base> --api <url>
  La agencia sale de regcontrol_migrar.csv de la carpeta. La API (ej. https://compras.ejemplo.com/api) se usa con el
  Administrador: ADMIN_USERNAME y ADMIN_PASSWORD del entorno (o del .env del backend, en local).

Las diferencias esperadas de los ensayos (no son errores de la carga):
  - Caja y Suministros: la web tiene menos filas; los pagos de las compras se arman desde la compra.
  - Suministros: Q33, la transferencia de una compra tambien sale de Suministros en la web; en Access solo en Caja.
  - Lo que correcciones.csv decide (pago_efectivo, pago_tal_cual, excluir) y las compras a futuro vencidas o sin saldo.
"""
import argparse
import csv
import json
import os
import re
import sys
import urllib.request
from collections import defaultdict
from decimal import Decimal
from pathlib import Path

from dotenv import dotenv_values

import bd
from migrar_punto import BACKEND_DIR, canonical_access_value

ACCESS_TABLES = {"anuncios": "Anuncios", "caja": "Caja", "cajamenor": "CajaMenor", "compras_a_futuro": "COMPRAS A FUTURO",
                 "compras": "COMPRAS", "empaque": "Empaque", "inventario": "INVENTARIO", "suministros": "Suministros"}


def text(value):
    """Valor de Access como texto (None -> "", si/no -> t/f), como lo deja el exportador."""
    if value is None:
        return ""
    if isinstance(value, bool):
        return "t" if value else "f"
    return str(value)


def dec(value):
    try:
        return Decimal((value or "0").strip() or "0")
    except ArithmeticError:
        return Decimal(0)


def access_balances(rows):
    """Saldos finales por fondo de Access, con la regla de los informes de la web."""
    caja = defaultdict(Decimal)
    for r in rows["caja"]:
        inflow, outflow = dec(r["entradas"]), dec(r["salidas"])
        method = "EFECTIVO" if inflow > 0 else r["forma_de_pago"]  # CAMBIO A EFECTIVO
        if method == "EFECTIVO":
            caja[r["fondo"].upper()] += inflow - outflow
    sumin = defaultdict(Decimal)
    for r in rows["suministros"]:
        # Access no distingue mayusculas en sus consultas por fondo ("lf" = LF).
        sumin[r["fondo"].upper()] += dec(r["valor_suministro"]) - dec(r["vr_gastos_o_comp"])
    menor = sum((dec(r["entradas"]) - dec(r["salidas"]) for r in rows["cajamenor"] if r["forma_de_pago"] == "EFECTIVO"),
                Decimal(0))
    emp = defaultdict(Decimal)
    for r in rows["empaque"]:
        emp[r["tipo"].strip().upper()] += dec(r["entradas"]) - dec(r["salidas"])
    return {"Caja RP": caja["RP"], "Caja LF": caja["LF"], "Suministros RP": sumin["RP"], "Suministros LF": sumin["LF"],
            "Caja Menor": menor, "Empaques NUEVO": emp["NUEVO"], "Empaques USADO": emp["USADO"]}


WEB_REPORTS = {"Caja RP": "/supplies/reports/cash?fund=RP", "Caja LF": "/supplies/reports/cash?fund=LF",
               "Suministros RP": "/supplies/reports/supplies?fund=RP", "Suministros LF": "/supplies/reports/supplies?fund=LF",
               "Caja Menor": "/supplies/reports/petty-cash", "Empaques NUEVO": "/supplies/reports/packaging?type=NUEVO",
               "Empaques USADO": "/supplies/reports/packaging?type=USADO"}


class Api:
    def __init__(self, url, username, password):
        self.url = url.rstrip("/")
        self.token = None
        self.token = self.call("/auth/login", "POST", {"username": username, "password": password})["token"]

    def call(self, path, method="GET", body=None):
        headers = {"Content-Type": "application/json", **({"Authorization": "Bearer " + self.token} if self.token else {})}
        req = urllib.request.Request(self.url + path, method=method, data=json.dumps(body).encode() if body else None,
                                     headers=headers)
        with urllib.request.urlopen(req, timeout=120) as response:
            data = response.read()
        return json.loads(data) if data else None

    def last_balance(self, path):
        report = self.call(path)
        return Decimal(str(report[-1]["balance"])) if report else Decimal(0)


def agency_of(cur, folder):
    with open(Path(folder) / "regcontrol_migrar.csv", encoding="utf-8") as f:
        raw = next(csv.DictReader(f))["agencia"].strip()
    cur.execute("SELECT nombre_access, id FROM agencias WHERE nombre_access IS NOT NULL")
    known = dict(cur.fetchall())
    target = canonical_access_value(raw, known)
    if target not in known:
        raise SystemExit(f"La agencia '{raw}' no existe en la base.")
    return known[target]


def compare(accdb, folder, base, api_url, username, password):
    """Lineas del informe del punto: (seccion, nombre, Access, web)."""
    import pyodbc

    access = pyodbc.connect(rf"DRIVER={{Microsoft Access Driver (*.mdb, *.accdb)}};DBQ={Path(accdb).resolve()};"
                            "ReadOnly=1;", autocommit=True, readonly=True)
    rows = {}
    for name, table in ACCESS_TABLES.items():
        cur = access.cursor()
        cur.execute(f"SELECT * FROM [{table}]")
        cols = [d[0].lower() for d in cur.description]
        rows[name] = [{c: text(v) for c, v in zip(cols, r)} for r in cur.fetchall()]
    access.close()

    conn = bd.connect(base, dotenv_values(BACKEND_DIR / ".env") if not bd.remote() else {})
    cur = conn.cursor()
    agency = agency_of(cur, folder)

    def one(sql):
        cur.execute(sql, {"a": agency})
        row = cur.fetchone()
        return row[0] if row else None

    compras = rows["compras"]
    both = "(SELECT count(*) FROM compras_cafe_seco WHERE agencia_id=%(a)s{0}) + (SELECT count(*) FROM compras_pasilla" \
           " WHERE agencia_id=%(a)s{0})"
    lines = [
        ("Filas", "COMPRAS", len(compras), one("SELECT " + both.format(""))),
        ("Filas", "  anuladas", sum(r["forma_de_pago"] == "ANULADA" for r in compras),
         one("SELECT " + both.format(" AND estado='ANULADA'"))),
        # RF-29 (7-dic): todo lo de Access entra contabilizado; ninguna compra del punto queda en 0.
        ("Filas", "  sin contabilizar (debe ser 0)", 0, one("SELECT " + both.format(" AND NOT contab"))),
        # 28-nov: la carga trae todas las entradas con factura (tambien las de 0 kg), como Access.
        ("Filas", "INVENTARIO (entradas)", sum(1 for r in rows["inventario"] if r["factura"].strip() not in ("", "0")
                                               and not (r.get("remisión") or r.get("remision") or "").strip()),
         one("SELECT count(*) FROM inventarios WHERE agencia_id=%(a)s")),
        ("Filas", "Anuncios", len(rows["anuncios"]), one("SELECT count(*) FROM anuncios_agencias WHERE agencia_id=%(a)s")),
        # Los cupos de anuncio salen de Anuncios.Cupo: Cupo - kilos de las compras validas > 0 (decision del 18-nov).
        ("Filas", "Cupos de anuncio con saldo", sum(
            1 for a in rows["anuncios"] if dec(a["cupo"]) > 0 and dec(a["cupo"]) - sum(
                (dec(c["kilos_netos"]) for c in compras if c["anuncio"] == a["anuncio"] and c["forma_de_pago"] != "ANULADA"),
                Decimal(0)) > 0),
         one("SELECT count(*) FROM cupos_anuncios c JOIN anuncios_agencias a ON a.id = c.anuncio_agencia_id"
             " WHERE a.agencia_id=%(a)s")),
        ("Filas", "COMPRAS A FUTURO", len(rows["compras_a_futuro"]),
         one("SELECT count(*) FROM compras_anunciadas WHERE agencia_id=%(a)s")),
        ("Filas", "Remesas", len({r["remision"].strip() for r in compras if r["plano"] == "t" and r["remision"].strip()}),
         one("SELECT count(*) FROM remesas WHERE agencia_id=%(a)s")),
        ("Filas", "Caja", len(rows["caja"]), one("SELECT count(*) FROM movimientos_caja WHERE agencia_id=%(a)s")),
        ("Filas", "Suministros", len(rows["suministros"]), one("SELECT count(*) FROM suministros WHERE agencia_id=%(a)s")),
        ("Filas", "CajaMenor", len(rows["cajamenor"]),
         one("SELECT count(*) FROM movimientos_caja_menor WHERE agencia_id=%(a)s")),
        ("Filas", "Empaque", len(rows["empaque"]), one("SELECT count(*) FROM empaques WHERE agencia_id=%(a)s")),
    ]
    api = Api(api_url, username, password)
    api.call("/me/working-agency", "PUT", {"agencyId": agency})
    for label, value in access_balances(rows).items():
        lines.append(("Saldo final", label, value, api.last_balance(WEB_REPORTS[label])))
    invoices = [int(r["factura"]) for r in compras if r["factura"].strip().isdigit()]
    numbers = [int(m.group(1)) for r in compras if (m := re.search(r"(\d+)$", r["remision"].strip()))]
    lines.append(("Consecutivo", "Factura (ultima)", max(invoices, default=0),
                  one("SELECT ultimo_numero FROM consecutivos_factura WHERE agencia_id=%(a)s")))
    lines.append(("Consecutivo", "Remision (ultima)", max(numbers, default=0),
                  one("SELECT ultimo_consecutivo FROM consecutivos_remision_agencia WHERE agencia_id=%(a)s")))
    conn.close()
    return lines


def report(lines):
    """Texto del informe: todas las filas, con la diferencia web - Access marcada cuando no es 0."""
    out = []
    for section, name, access, web in lines:
        diff = (web or 0) - (access or 0)
        mark = "" if diff == 0 or section == "Consecutivo" else f"   <- diferencia {diff:+,}"
        shown = "-" if web is None else f"{web:,.0f}"
        out.append(f"  {section:12} {name:30} Access {access:>18,.0f}   Web {shown:>18}{mark}")
    return "\n".join(out)


def main():
    parser = argparse.ArgumentParser(description="Compara un punto cargado contra su .accdb.")
    parser.add_argument("--accdb", required=True)
    parser.add_argument("--carpeta", required=True, help="carpeta con los CSV del punto (para su agencia)")
    parser.add_argument("--base", required=True)
    parser.add_argument("--api", required=True, help="URL de la API, ej. https://compras.ejemplo.com/api")
    args = parser.parse_args()
    env = dotenv_values(BACKEND_DIR / ".env")
    username = os.environ.get("ADMIN_USERNAME") or env.get("ADMIN_USERNAME")
    password = os.environ.get("ADMIN_PASSWORD") or env.get("ADMIN_PASSWORD")
    print(report(compare(args.accdb, args.carpeta, args.base, args.api, username, password)))


if __name__ == "__main__":
    sys.exit(main())
