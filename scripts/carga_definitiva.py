"""
CARGA DEFINITIVA de Access a la base de produccion (30-nov), desde el PC, contra la base de la nube.

Por cada .accdb de la carpeta (en orden de nombre):
  1. exporta sus 14 tablas a CSV (exportar_access_csv.py),
  2. compara el .accdb contra el CSV, campo por campo (comparar_accdb_csv.py),
  3. carga el punto con --definitiva y correcciones.csv (migrar_punto.py),
  4. carga sus remesas (cargar_remesas_access.py), ajusta el contador de remision (ajustar_consecutivo_remision.py)
     y pone el prefijo a los anuncios (corregir_anuncio_prefijo.py),
  5. compara el punto cargado contra su .accdb: filas, saldos por fondo y consecutivos (comparar_punto.py).
Antes de empezar: comprueba la conexion, que la base esta en la ultima version de Flyway, que existe el Administrador,
que ningun punto tiene ya compras, y que correcciones.csv no tiene nada PENDIENTE. Saca un respaldo antes y otro al
final. Si un paso falla, se detiene y dice el punto, el paso y su log. Al final escribe el informe por punto y el tiempo.

Conexion (variables de entorno de libpq, ver bd.py): PGHOST, PGPORT, PGUSER (el dueno del esquema, FLYWAY_USER),
PGPASSWORD, PGSSLMODE=verify-full, PGSSLROOTCERT (CA de la base). ADMIN_USERNAME y ADMIN_PASSWORD: el Administrador de
la web (para comparar con sus informes). Las claves que falten se piden por teclado y no se guardan.

Uso (desde la raiz del repositorio):
  python scripts/carga_definitiva.py --accdb <carpeta con los .accdb> --trabajo <carpeta FUERA del repo>
         --correcciones <correcciones.csv> --base cafeoccidente --api https://compras.ejemplo.com/api [--puntos A B]
La carpeta de trabajo guarda CSV, logs, respaldos e informe: tienen datos reales, nunca dentro del repositorio.
"""
import argparse
import csv
import getpass
import os
import re
import subprocess
import sys
import time
from datetime import datetime
from pathlib import Path

SCRIPTS = Path(__file__).resolve().parent
ROOT = SCRIPTS.parent


def point_name(accdb):
    """Nombre del punto: el del archivo sin el ano final (ElTambo2026.accdb -> ElTambo)."""
    return re.sub(r"\s*\d{4}$", "", Path(accdb).stem)


def pending_rows(rows):
    """Filas de correcciones.csv que el area no ha confirmado (confirmado_por vacio o PENDIENTE)."""
    return [r for r in rows if (r.get("confirmado_por") or "").strip().upper() in ("", "PENDIENTE")]


def steps(accdb, folder, logs, corrections, base, api):
    """[(paso, comando)] de un punto, en orden."""
    py = [sys.executable, "-u"]
    detail = logs / f"{point_name(accdb)}-comparar_accdb_csv.txt"
    return [
        ("exportar", py + [str(SCRIPTS / "exportar_access_csv.py"), str(accdb), str(folder)]),
        ("comparar .accdb con CSV", py + [str(SCRIPTS / "comparar_accdb_csv.py"), str(accdb), str(folder), str(detail)]),
        ("migrar_punto", py + [str(SCRIPTS / "migrar_punto.py"), "--base", base, "--carpeta", str(folder),
                               "--correcciones", str(corrections), "--definitiva", "--aplicar"]),
        ("remesas", py + [str(SCRIPTS / "cargar_remesas_access.py"), "--base", base, "--carpeta", str(folder),
                          "--correcciones", str(corrections), "--aplicar"]),
        ("contador de remision", py + [str(SCRIPTS / "ajustar_consecutivo_remision.py"), "--base", base,
                                       "--correcciones", str(corrections), "--aplicar"]),
        ("prefijo del anuncio", py + [str(SCRIPTS / "corregir_anuncio_prefijo.py"), "--base", base, "--aplicar"]),
        ("comparar con la base", py + [str(SCRIPTS / "comparar_punto.py"), "--accdb", str(accdb), "--carpeta",
                                       str(folder), "--base", base, "--api", api]),
    ]


def run_step(command, log):
    """Corre un paso: su salida va a la pantalla y a su log. Devuelve el codigo de salida."""
    env = {**os.environ, "PYTHONIOENCODING": "utf-8"}
    with open(log, "w", encoding="utf-8") as out:
        process = subprocess.Popen(command, stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True,
                                   encoding="utf-8", errors="replace", env=env, cwd=ROOT)
        for line in process.stdout:
            out.write(line)
            print("    " + line.rstrip()[:200])
        return process.wait()


def check_database(base, accdbs):
    """Antes de cargar: version de Flyway, Administrador y ningun punto con compras. Devuelve la version."""
    sys.path.insert(0, str(SCRIPTS))
    import bd
    from migrar_punto import LOAD_USER

    conn = bd.connect(base, {})
    with conn.cursor() as cur:
        cur.execute("SELECT version FROM flyway_schema_history WHERE success AND version IS NOT NULL"
                    " ORDER BY installed_rank DESC LIMIT 1")
        version = cur.fetchone()[0]
        expected = max(int(m.group(1)) for f in (ROOT / "cafeoccidente-backend/src/main/resources/db/migration").glob("V*__*.sql")
                       if (m := re.match(r"V(\d+)__", f.name)))
        if int(version) != expected:
            raise SystemExit(f"La base esta en V{version} y el codigo en V{expected}: arranque el backend de produccion"
                             " (Flyway) antes de cargar.")
        cur.execute("SELECT count(*) FROM usuarios WHERE usuario = %s", (LOAD_USER,))
        if cur.fetchone()[0] != 1:
            raise SystemExit(f"No existe el usuario '{LOAD_USER}' (USUARIO_CARGA): el backend lo crea al arrancar.")
        cur.execute("SELECT (SELECT count(*) FROM compras_cafe_seco) + (SELECT count(*) FROM compras_pasilla)"
                    " + (SELECT count(*) FROM compras_cafe_verde)")
        purchases = cur.fetchone()[0]
    conn.close()
    if purchases:
        raise SystemExit(f"La base ya tiene {purchases} compras: la carga definitiva es sobre una base sin compras."
                         " Revise antes de seguir (no se cambio nada).")
    print(f"  Base {base}: Flyway V{version}, usuario de carga '{LOAD_USER}', sin compras. {len(accdbs)} puntos.")
    return version


def ask_secrets():
    """Claves que falten en el entorno: se piden por teclado y no se guardan en ningun archivo."""
    for name, prompt in (("PGPASSWORD", "Clave del dueno del esquema (FLYWAY_USER): "),
                         ("ADMIN_PASSWORD", "Clave del Administrador de la web: ")):
        if not os.environ.get(name):
            os.environ[name] = getpass.getpass(prompt)
    for name in ("PGHOST", "PGUSER", "ADMIN_USERNAME"):
        if not os.environ.get(name):
            raise SystemExit(f"Falta la variable {name} (ver la ayuda del script y docs/despliegue-digitalocean.md).")
    os.environ.setdefault("PGPORT", "25060")
    os.environ.setdefault("PGSSLMODE", "verify-full")
    os.environ.setdefault("USUARIO_CARGA", os.environ["ADMIN_USERNAME"])
    if os.environ["PGSSLMODE"] != "verify-full":
        print("  AVISO: PGSSLMODE no es verify-full: el certificado de la base no se verifica.")


def main():
    parser = argparse.ArgumentParser(description="Carga definitiva de todos los .accdb a la base de produccion.")
    parser.add_argument("--accdb", required=True, help="carpeta con los .accdb de los puntos")
    parser.add_argument("--trabajo", required=True, help="carpeta FUERA del repositorio: CSV, logs, respaldos, informe")
    parser.add_argument("--correcciones", required=True, help="correcciones.csv (fuera del repositorio)")
    parser.add_argument("--base", default="cafeoccidente")
    parser.add_argument("--api", required=True, help="URL de la API de produccion, ej. https://compras.ejemplo.com/api")
    parser.add_argument("--puntos", nargs="*", help="solo estos puntos (nombre del archivo sin el ano)")
    args = parser.parse_args()

    started = time.monotonic()
    work = Path(args.trabajo).resolve()
    if work == ROOT or ROOT in work.parents:
        raise SystemExit("La carpeta de trabajo tiene datos reales: debe estar FUERA del repositorio.")
    stamp = datetime.now().strftime("%Y%m%d_%H%M%S")
    logs, backups = work / f"logs_{stamp}", work / "respaldos"
    logs.mkdir(parents=True, exist_ok=True)
    backups.mkdir(parents=True, exist_ok=True)
    os.environ["RESPALDOS_DIR"] = str(backups)

    accdbs = sorted(Path(args.accdb).glob("*.accdb"))
    if args.puntos:
        accdbs = [a for a in accdbs if point_name(a) in args.puntos]
    if not accdbs:
        raise SystemExit(f"No hay archivos .accdb en {args.accdb}.")
    with open(args.correcciones, encoding="utf-8-sig") as f:
        pending = pending_rows(list(csv.DictReader(f)))
    if pending:
        print("LA CARGA NO EMPIEZA: correcciones.csv tiene correcciones PENDIENTES (se confirman antes):")
        for r in pending:
            print(f"  {r.get('punto')}: {r.get('accion')} {r.get('tabla') or ''} {r.get('id_access') or ''}"
                  f" {r.get('valor') or ''} ({r.get('motivo')})")
        return 1

    ask_secrets()
    print("=== Comprobaciones")
    check_database(args.base, accdbs)
    sys.path.insert(0, str(SCRIPTS))
    import bd

    print("=== Respaldo antes de la carga")
    before = bd.dump(args.base, "carga_definitiva")
    print(f"  {before} ({bd.verify_dump(before)} tablas con datos)")

    report = [f"# Carga definitiva {stamp}", "", f"Base: {args.base}  |  Puntos: {len(accdbs)}", ""]
    for number, accdb in enumerate(accdbs, 1):
        point = point_name(accdb)
        point_started = time.monotonic()
        print(f"=== [{number}/{len(accdbs)}] {point} ({accdb.name})")
        folder = work / "csv" / point
        for step, command in steps(accdb, folder, logs, Path(args.correcciones), args.base, args.api):
            print(f"  -- {step}")
            log = logs / f"{point}-{step.replace(' ', '_').replace('.', '')}.log"
            code = run_step(command, log)
            if code != 0:
                elapsed = time.monotonic() - started
                print(f"\nLA CARGA SE DETIENE en el punto {point}, paso «{step}» (codigo {code}). Log: {log}")
                print(f"Puntos completos antes de este: {number - 1} de {len(accdbs)}. Tiempo: {elapsed / 60:.1f} min.")
                print("Lo cargado de los puntos anteriores queda en la base; el respaldo de antes esta en "
                      f"{backups}. Revise el log, corrija y vuelva a correr con --puntos desde este punto.")
                (work / f"informe_carga_definitiva_{stamp}.md").write_text(
                    "\n".join(report + [f"## DETENIDA en {point}, paso {step}: ver {log}"]) + "\n", encoding="utf-8")
                return 1
            if step == "comparar con la base":
                comparison = log.read_text(encoding="utf-8").rstrip()
        report += [f"## {number}. {point}  ({(time.monotonic() - point_started) / 60:.1f} min)", "", "```",
                   comparison, "```", ""]

    print("=== Respaldo despues de la carga")
    after = bd.dump(args.base, "carga_definitiva", "despues")
    print(f"  {after} ({bd.verify_dump(after)} tablas con datos)")
    total = time.monotonic() - started
    report += [f"Respaldo final: {after}", "", f"**Tiempo total: {total / 60:.1f} min ({len(accdbs)} puntos).**"]
    informe = work / f"informe_carga_definitiva_{stamp}.md"
    informe.write_text("\n".join(report) + "\n", encoding="utf-8")
    print(f"\nCARGA DEFINITIVA COMPLETA: {len(accdbs)} puntos en {total / 60:.1f} min. Informe: {informe}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
