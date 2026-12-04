"""
Conexion de los scripts de carga a la base (30-nov).

- Local (como siempre): el contenedor cafeoccidente-postgres en localhost:5433; pg_dump y psql con `docker exec`.
- Remota (la base administrada de DigitalOcean, el dia de la carga definitiva): si hay PGHOST en el entorno. Todo sale de
  las variables de libpq (PGHOST, PGPORT, PGUSER, PGPASSWORD, PGSSLMODE, PGSSLROOTCERT): psycopg2 las lee solo, y
  pg_dump/psql corren en una imagen postgres:18 (`docker run`), la misma version de la base, sin instalar nada en el PC.
  Las claves pasan como variables de entorno, nunca en la linea de comandos.

Los respaldos que sacan los scripts van a RESPALDOS_DIR si esta definida (fuera del repositorio); si no, a
docs/respaldos-bd/ como antes.
"""
import os
from datetime import datetime
from pathlib import Path

CONTAINER = "cafeoccidente-postgres"
IMAGE = "postgres:18"
ROOT = Path(__file__).resolve().parent.parent
# Variables de libpq que se pasan al contenedor de pg_dump/psql (PGSSLROOTCERT va aparte: es una ruta del PC).
PG_VARS = ("PGHOST", "PGPORT", "PGUSER", "PGPASSWORD", "PGSSLMODE")


def remote(environ=None):
    """La base es remota (la nube) si hay PGHOST."""
    return bool((environ if environ is not None else os.environ).get("PGHOST"))


def connect(base, env, environ=None):
    """Conexion psycopg2. Local: el usuario del .env del backend (o DB_USER/DB_PASSWORD del entorno)."""
    import psycopg2

    environ = environ if environ is not None else os.environ
    if remote(environ):
        return psycopg2.connect(dbname=base)
    return psycopg2.connect(host="localhost", port=5433, dbname=base,
                            user=environ.get("DB_USER") or env["DB_USER"],
                            password=environ.get("DB_PASSWORD") or env["DB_PASSWORD"])


def tool_command(tool, base, args=(), environ=None):
    """Linea de comandos de pg_dump/psql/pg_restore contra la base, local o remota."""
    environ = environ if environ is not None else os.environ
    if not remote(environ):
        return ["docker", "exec", "-i", CONTAINER, tool, "-U", "postgres", "-d", base, *args]
    cmd = ["docker", "run", "--rm", "-i"]
    for name in PG_VARS:
        if name == "PGHOST" and environ.get("PGHOST_DOCKER"):
            # Solo para probar en local: el host de la base visto desde los contenedores (host.docker.internal).
            cmd += ["-e", f"PGHOST={environ['PGHOST_DOCKER']}"]
        elif environ.get(name):
            cmd += ["-e", name]  # sin valor: docker lo toma del entorno (la clave no queda en la linea de comandos)
    cert = environ.get("PGSSLROOTCERT")
    if cert:
        cmd += ["-v", f"{Path(cert).resolve()}:/certs/ca.crt:ro", "-e", "PGSSLROOTCERT=/certs/ca.crt"]
    return cmd + [IMAGE, tool, "-d", base, *args]


def backup_dir(environ=None):
    environ = environ if environ is not None else os.environ
    folder = Path(environ["RESPALDOS_DIR"]) if environ.get("RESPALDOS_DIR") else ROOT / "docs" / "respaldos-bd"
    folder.mkdir(parents=True, exist_ok=True)
    return folder


def dump(base, label, moment="antes", environ=None):
    """pg_dump -Fc de la base (antes de cambiarla, por defecto); devuelve la ruta del respaldo. Dentro de
    carga_definitiva (RESPALDO_DE_LA_CARGA) no respalda: la carga ya lo hizo al inicio y lo hace al final."""
    import subprocess

    environ = environ if environ is not None else os.environ
    if environ.get("RESPALDO_DE_LA_CARGA"):
        return f"omitido: la carga respaldo al inicio en {environ['RESPALDO_DE_LA_CARGA']}"

    target = backup_dir() / f"{base}_{moment}_{label}_{datetime.now().strftime('%Y%m%d_%H%M%S')}.dump"
    with target.open("wb") as out:
        subprocess.run(tool_command("pg_dump", base, ["-Fc"]), check=True, stdout=out)
    return target


def psql(base, sql):
    """SQL por la entrada estandar (las listas de facturas no caben en la linea de comandos de Windows)."""
    import subprocess

    cmd = tool_command("psql", base, ["-At", "-F", "|", "-v", "ON_ERROR_STOP=1", "-f", "-"])
    return subprocess.run(cmd, check=True, capture_output=True, text=True, input=sql, encoding="utf-8").stdout.strip()


def verify_dump(path):
    """Comprueba que el respaldo se puede leer (pg_restore -l en postgres:18); devuelve cuantas tablas tienen datos."""
    import subprocess

    listing = subprocess.run(["docker", "run", "--rm", "-v", f"{Path(path).resolve()}:/r.dump:ro", IMAGE,
                              "pg_restore", "-l", "/r.dump"], check=True, capture_output=True, text=True).stdout
    return sum(" TABLE DATA " in line for line in listing.splitlines())
