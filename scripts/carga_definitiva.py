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
final (los pasos no sacan el suyo). Si un paso falla, se detiene y dice el punto, el paso y su log. Al final escribe el informe por punto y el tiempo.

Conexion (variables de entorno de libpq, ver bd.py): PGHOST, PGPORT, PGUSER (el dueno del esquema, FLYWAY_USER),
PGPASSWORD, PGSSLMODE=verify-full, PGSSLROOTCERT (CA de la base). ADMIN_USERNAME y ADMIN_PASSWORD: el Administrador de
la web (para comparar con sus informes). Las claves que falten se piden por teclado y no se guardan.

Uso (desde la raiz del repositorio):
  python scripts/carga_definitiva.py --accdb <carpeta con los .accdb> --trabajo <carpeta FUERA del repo>
         --correcciones <correcciones.csv> --base cafeoccidente --api https://compras.ejemplo.com/api [--puntos A B]
La carpeta de trabajo guarda CSV, logs, respaldos e informe: tienen datos reales, nunca dentro del repositorio.

--ensayo (2-dic, ensayo general para las pruebas del area): los mismos pasos y en el mismo orden, pero migrar_punto va
SIN --definitiva y las correcciones PENDIENTES no detienen la carga: se aplican como en el ensayo local y se listan
como PROVISIONALES en la pantalla y en el informe. Lo demas no cambia: si algo no carga tal cual, se detiene.
Antes de empezar pide escribir la palabra ENSAYO (no basta con SI).
Resolucion DIAN (2-dic; 9-dic): tras cargar cada punto se comprueba que este vigente --vigente-al (por defecto, manana)
y que le quede numeracion. Si no, AVISA en pantalla y en el informe (punto, resolucion y vencimiento) y sigue, tambien
en la definitiva: la web no deja facturar en ese punto hasta que el area registre la resolucion vigente.
--medir-primero: tras el primer punto muestra su tiempo y el estimado de todos, y pide SI para seguir.
Retomar tras una parada: --puntos con los que faltan (un punto que ya tiene compras no se carga dos veces).
"""
import argparse
import calendar
import csv
import getpass
import os
import re
import subprocess
import sys
import time
from datetime import date, datetime, timedelta
from pathlib import Path

SCRIPTS = Path(__file__).resolve().parent
ROOT = SCRIPTS.parent

# El 8-dic no se puede confundir el ensayo con la carga definitiva: este aviso sale al empezar y al terminar.
ENSAYO_BANNER = """
##################################################################################
##                                                                              ##
##   ENSAYO   ENSAYO   ENSAYO   ENSAYO   ENSAYO   ENSAYO   ENSAYO   ENSAYO      ##
##                                                                              ##
##   ESTO NO ES LA CARGA DEFINITIVA: va sin --definitiva y las correcciones     ##
##   PENDIENTES se aplican como PROVISIONALES. Para la carga definitiva se      ##
##   corre SIN --ensayo.                                                        ##
##                                                                              ##
##   ENSAYO   ENSAYO   ENSAYO   ENSAYO   ENSAYO   ENSAYO   ENSAYO   ENSAYO      ##
##                                                                              ##
##################################################################################
"""


def point_name(accdb):
    """Nombre del punto: el del archivo sin el ano final (ElTambo2026.accdb -> ElTambo)."""
    return re.sub(r"\s*\d{4}$", "", Path(accdb).stem)


def pending_rows(rows):
    """Filas de correcciones.csv que el area no ha confirmado (confirmado_por vacio o PENDIENTE)."""
    return [r for r in rows if (r.get("confirmado_por") or "").strip().upper() in ("", "PENDIENTE")]


def correction_text(row):
    return (f"{row.get('punto')}: {row.get('accion')} {row.get('tabla') or ''} {row.get('id_access') or ''}"
            f" {row.get('valor') or ''} ({row.get('motivo')})")


def report_header(stamp, base, points, ensayo, pending):
    """Encabezado del informe. El del ensayo lleva el aviso y las PENDIENTES aplicadas como provisionales."""
    if not ensayo:
        return [f"# Carga definitiva {stamp}", "", f"Base: {base}  |  Puntos: {points}", ""]
    lines = [f"# ENSAYO de la carga (NO es la carga definitiva) {stamp}", "", "```", ENSAYO_BANNER.strip("\n"), "```", "",
             f"Base: {base}  |  Puntos: {points}", "",
             f"## Correcciones PENDIENTES aplicadas como PROVISIONALES ({len(pending)})", ""]
    return lines + [f"- PROVISIONAL: {correction_text(r)}" for r in pending] + [""]


def confirmed_ensayo(answer):
    """El ensayo solo empieza si se escribe ENSAYO (no basta con SI): el 8 no se corre por error."""
    return answer.strip() == "ENSAYO"


def resolution_expiry(issued, months):
    """Dia en que vence la resolucion: `months` meses despues de expedida (el mismo dia, o el ultimo del mes)."""
    month = issued.month - 1 + months
    year, month = issued.year + month // 12, month % 12 + 1
    return date(year, month, min(issued.day, calendar.monthrange(year, month)[1]))


def resolution_problems(issued, months, last_number, next_invoice, day):
    """Por que la resolucion DIAN no sirve el dia `day` (lista vacia = vigente): vencida o sin numeracion."""
    if issued is None or months is None:
        return ["no tiene fecha de resolucion o vigencia"]
    expires = resolution_expiry(issued, months)
    problems = [] if day < expires else [f"vencio el {expires} (expedida el {issued}, {months} meses)"]
    if last_number is not None and next_invoice > last_number:
        problems.append(f"la numeracion llega hasta {last_number} y la proxima factura es la {next_invoice}")
    return problems


def resolution_warnings(log_text):
    """De la salida de comprobar_resolucion.py: "Punto: resolucion N: problema" por cada problema; [] si esta vigente."""
    warnings, head = [], None
    for line in log_text.splitlines():
        if line.startswith("  AVISO: la resolucion DIAN "):
            number, agency = line[len("  AVISO: la resolucion DIAN "):].split(" de ", 1)
            head = f"{agency.rsplit(' no sirve el ', 1)[0]}: resolucion {number}"
        elif head and line.startswith("    - "):
            warnings.append(f"{head}: {line[len('    - '):]}")
    return warnings


def resolution_report(warnings, day):
    """Seccion del informe con las resoluciones que no sirven el dia de abrir; vacia si todas sirven."""
    if not warnings:
        return []
    return ([f"## Resoluciones DIAN que no sirven el {day} (no detienen la carga)", ""]
            + [f"- {w}" for w in warnings]
            + ["", "La web bloquea la facturacion de esos puntos hasta que el area registre la resolucion vigente en su"
               " Registro de Control.", ""])


def resolution_summary(log_text):
    """De la salida de comprobar_resolucion.py, la linea del informe con la resolucion del punto (11-dic, caso 52)."""
    for line in log_text.splitlines():
        if line.startswith("  RESOLUCION: "):
            return line[len("  RESOLUCION: "):]
    return "resolucion DIAN: no se pudo leer"


def agency_settings(rows, agencies):
    """[(agencia_id, nombre, columna, valor)] de las filas fijar_prefijo y desactivar_agencia de correcciones.csv
    (anexo 3, 11-dic). agencies: [(id, nombre, nombre_access)]; el punto se reconoce por cualquiera de los dos nombres.
    Un punto que no se reconoce o un prefijo que no son 1 a 5 letras mayusculas detiene la carga antes de empezar."""
    from migrar_punto import simple_name

    found = []
    for row in rows:
        action = (row.get("accion") or "").strip().lower()
        if action not in ("fijar_prefijo", "desactivar_agencia"):
            continue
        point = simple_name(row.get("punto"))
        match = [(aid, name) for aid, name, access in agencies if point in (simple_name(name), simple_name(access))]
        if len(match) != 1:
            raise SystemExit(f"correcciones.csv: no se reconoce la agencia del punto '{row.get('punto')}'")
        if action == "desactivar_agencia":
            found.append((*match[0], "activa", False))
            continue
        prefix = (row.get("valor") or "").strip()
        if not re.fullmatch(r"[A-ZÑ]{1,5}", prefix):
            raise SystemExit(f"correcciones.csv: el prefijo de {row.get('punto')} debe ser de 1 a 5 letras: {prefix!r}")
        found.append((*match[0], "prefijo_punto", prefix))
    return found


# (leer, cambiar) por columna de agencias que toca apply_agency_settings: sentencias fijas, sin texto de afuera.
AGENCY_UPDATES = {
    "prefijo_punto": ("SELECT prefijo_punto FROM agencias WHERE id = %s",
                      "UPDATE agencias SET prefijo_punto = %s WHERE id = %s"),
    "activa": ("SELECT activa FROM agencias WHERE id = %s", "UPDATE agencias SET activa = %s WHERE id = %s"),
}


def apply_agency_settings(base, rows):
    """Pone los prefijos y desactiva las agencias de correcciones.csv, despues del respaldo de antes. Devuelve las
    lineas del informe (antes -> despues). Idempotente: se puede correr otra vez al retomar con --puntos."""
    import bd

    conn = bd.connect(base, {})
    lines = []
    try:
        with conn.cursor() as cur:
            cur.execute("SELECT id, nombre, nombre_access FROM agencias")
            for agency_id, name, column, value in agency_settings(rows, cur.fetchall()):
                read, change = AGENCY_UPDATES[column]
                cur.execute(read, (agency_id,))
                before = cur.fetchone()[0]
                cur.execute(change, (value, agency_id))
                lines.append(f"{name}: {column} {before} -> {value}")
        conn.commit()
    finally:
        conn.close()
    return lines


def estimate_minutes(first_seconds, first_size, sizes):
    """Minutos estimados para todos los puntos tras medir el primero: por tamano del .accdb y por cantidad."""
    return (round(first_seconds * sum(sizes) / first_size / 60, 1), round(first_seconds * len(sizes) / 60, 1))


def steps(accdb, folder, logs, corrections, base, api, ensayo=False, valid_on=None):
    """[(paso, comando)] de un punto, en orden. En el ensayo, migrar_punto va sin --definitiva."""
    py = [sys.executable, "-u"]
    detail = logs / f"{point_name(accdb)}-comparar_accdb_csv.txt"
    definitive = [] if ensayo else ["--definitiva"]
    return [
        ("exportar", py + [str(SCRIPTS / "exportar_access_csv.py"), str(accdb), str(folder)]),
        ("comparar .accdb con CSV", py + [str(SCRIPTS / "comparar_accdb_csv.py"), str(accdb), str(folder), str(detail)]),
        ("migrar_punto", py + [str(SCRIPTS / "migrar_punto.py"), "--base", base, "--carpeta", str(folder),
                               "--correcciones", str(corrections), *definitive, "--aplicar"]),
        ("remesas", py + [str(SCRIPTS / "cargar_remesas_access.py"), "--base", base, "--carpeta", str(folder),
                          "--correcciones", str(corrections), "--aplicar"]),
        ("contador de remision", py + [str(SCRIPTS / "ajustar_consecutivo_remision.py"), "--base", base,
                                       "--correcciones", str(corrections), "--aplicar"]),
        ("prefijo del anuncio", py + [str(SCRIPTS / "corregir_anuncio_prefijo.py"), "--base", base, "--aplicar"]),
        ("comparar con la base", py + [str(SCRIPTS / "comparar_punto.py"), "--accdb", str(accdb), "--carpeta",
                                       str(folder), "--base", base, "--api", api]),
        ("resolucion DIAN", py + [str(SCRIPTS / "comprobar_resolucion.py"), "--base", base, "--carpeta", str(folder),
                                  "--vigente-al", str(valid_on or date.today() + timedelta(days=1))]),
    ]


def run_step(command, log, backup=None):
    """Corre un paso: su salida va a la pantalla y a su log. Devuelve el codigo de salida. Con `backup` (el respaldo
    del inicio) el paso no saca el suyo: un respaldo al inicio y otro al final, no cuatro por punto (4-dic)."""
    env = {**os.environ, "PYTHONIOENCODING": "utf-8"}
    if backup:
        env["RESPALDO_DE_LA_CARGA"] = str(backup)
    with open(log, "w", encoding="utf-8") as out:
        process = subprocess.Popen(command, stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True,
                                   encoding="utf-8", errors="replace", env=env, cwd=ROOT)
        for line in process.stdout:
            out.write(line)
            print("    " + line.rstrip()[:200])
        return process.wait()


def check_database(base, accdbs, resuming=False):
    """Antes de cargar: version de Flyway, Administrador y ningun punto con compras. Devuelve la version.
    Al retomar (--puntos) la base ya tiene los puntos anteriores: cada punto se protege solo (migrar_punto no carga
    dos veces un punto que ya tiene compras)."""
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
    if purchases and not resuming:
        raise SystemExit(f"La base ya tiene {purchases} compras: la carga empieza sobre una base sin compras."
                         " Para retomar una carga detenida use --puntos con los que faltan (no se cambio nada).")
    print(f"  Base {base}: Flyway V{version}, usuario de carga '{LOAD_USER}', {purchases} compras. {len(accdbs)} puntos.")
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
    parser.add_argument("--puntos", nargs="*", help="solo estos puntos (nombre del archivo sin el ano); para retomar")
    parser.add_argument("--ensayo", action="store_true",
                        help="ENSAYO: sin --definitiva; las PENDIENTES se aplican como provisionales y se listan")
    parser.add_argument("--vigente-al", type=date.fromisoformat,
                        help="dia en que la resolucion DIAN de cada punto debe estar vigente (por defecto, manana)")
    parser.add_argument("--medir-primero", action="store_true",
                        help="tras el primer punto muestra su tiempo y el estimado, y pide SI para seguir")
    args = parser.parse_args()

    started = time.monotonic()
    work = Path(args.trabajo).resolve()
    if work == ROOT or ROOT in work.parents:
        raise SystemExit("La carpeta de trabajo tiene datos reales: debe estar FUERA del repositorio.")
    if args.ensayo:
        print(ENSAYO_BANNER)
    kind = "ensayo" if args.ensayo else "carga_definitiva"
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
        correction_list = list(csv.DictReader(f))
    pending = pending_rows(correction_list)
    if pending and not args.ensayo:
        print("LA CARGA NO EMPIEZA: correcciones.csv tiene correcciones PENDIENTES (se confirman antes):")
        for r in pending:
            print(f"  {correction_text(r)}")
        return 1
    if pending:
        print(f"ENSAYO: {len(pending)} correcciones PENDIENTES se aplican como PROVISIONALES:")
        for r in pending:
            print(f"  PROVISIONAL: {correction_text(r)}")

    if args.ensayo and not confirmed_ensayo(input("Escriba la palabra ENSAYO para empezar el ENSAYO: ")):
        print("No se escribio ENSAYO: no se hizo nada.")
        return 1

    ask_secrets()
    print("=== Comprobaciones")
    check_database(args.base, accdbs, resuming=bool(args.puntos))
    sys.path.insert(0, str(SCRIPTS))
    import bd

    print("=== Respaldo antes de la carga")
    before = bd.dump(args.base, kind)
    print(f"  {before} ({bd.verify_dump(before)} tablas con datos)")

    report = report_header(stamp, args.base, len(accdbs), args.ensayo, pending)
    print("=== Agencias (prefijos y agencias inactivas de correcciones.csv)")
    agency_lines = apply_agency_settings(args.base, correction_list)
    for line in agency_lines or ["ninguna"]:
        print(f"  {line}")
    if agency_lines:
        report += ["## Agencias (correcciones.csv)", ""] + [f"- {line}" for line in agency_lines] + [""]
    expired = []
    informe = work / f"informe_{kind}_{stamp}.md"
    for number, accdb in enumerate(accdbs, 1):
        point = point_name(accdb)
        point_started = time.monotonic()
        print(f"=== [{number}/{len(accdbs)}] {point} ({accdb.name})" + ("  [ENSAYO]" if args.ensayo else ""))
        folder = work / "csv" / point
        for step, command in steps(accdb, folder, logs, Path(args.correcciones), args.base, args.api, args.ensayo,
                                   args.vigente_al):
            print(f"  -- {step}")
            log = logs / f"{point}-{step.replace(' ', '_').replace('.', '')}.log"
            code = run_step(command, log, before)
            if code != 0:
                elapsed = time.monotonic() - started
                print(f"\nLA CARGA SE DETIENE en el punto {point}, paso «{step}» (codigo {code}). Log: {log}")
                print(f"Puntos completos antes de este: {number - 1} de {len(accdbs)}. Tiempo: {elapsed / 60:.1f} min.")
                print("Lo cargado de los puntos anteriores queda en la base; el respaldo de antes esta en "
                      f"{backups}. Revise el log, corrija y vuelva a correr con --puntos desde este punto.")
                informe.write_text("\n".join(report + [f"## DETENIDA en {point}, paso {step}: ver {log}"]) + "\n",
                                   encoding="utf-8")
                return 1
            if step == "comparar con la base":
                comparison = log.read_text(encoding="utf-8").rstrip()
            if step == "resolucion DIAN":
                expired += resolution_warnings(log.read_text(encoding="utf-8"))
                resolution = resolution_summary(log.read_text(encoding="utf-8"))
        point_seconds = time.monotonic() - point_started
        report += [f"## {number}. {point}  ({point_seconds / 60:.1f} min)", "", f"Resolucion: {resolution}", "",
                   "```", comparison, "```", ""]
        if args.medir_primero and number == 1 and len(accdbs) > 1:
            by_size, by_count = estimate_minutes(point_seconds, accdb.stat().st_size, [a.stat().st_size for a in accdbs])
            print(f"\nPRIMER PUNTO: {point} en {point_seconds / 60:.1f} min. Estimado de los {len(accdbs)}:"
                  f" {by_size} min por tamano de los .accdb, {by_count} min por cantidad de puntos.")
            if input("Escriba SI para seguir con los demas: ").strip() != "SI":
                informe.write_text("\n".join(report + [f"## Pausa tras {point}: seguir con --puntos"]) + "\n",
                                   encoding="utf-8")
                print(f"Detenida a pedido tras {point}. Para seguir: --puntos con los que faltan.")
                return 1

    print("=== Respaldo despues de la carga")
    after = bd.dump(args.base, kind, "despues")
    print(f"  {after} ({bd.verify_dump(after)} tablas con datos)")
    total = time.monotonic() - started
    day = args.vigente_al or date.today() + timedelta(days=1)
    report += resolution_report(expired, day)
    report += [f"Respaldo final: {after}", "", f"**Tiempo total: {total / 60:.1f} min ({len(accdbs)} puntos).**"]
    if expired:
        print(f"\nAVISO: {len(expired)} resoluciones DIAN no sirven el {day} (la carga siguio; ver el informe):")
        for warning in expired:
            print(f"  {warning}")
    informe.write_text("\n".join(report) + "\n", encoding="utf-8")
    if args.ensayo:
        print(ENSAYO_BANNER)
        print(f"ENSAYO COMPLETO (NO es la carga definitiva): {len(accdbs)} puntos en {total / 60:.1f} min. Informe: {informe}")
    else:
        print(f"\nCARGA DEFINITIVA COMPLETA: {len(accdbs)} puntos en {total / 60:.1f} min. Informe: {informe}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
