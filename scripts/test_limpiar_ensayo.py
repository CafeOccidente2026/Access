"""
Prueba de deploy/digitalocean/limpiar-ensayo.sh en local (9-dic), contra una base temporal del contenedor
cafeoccidente-postgres y el backend del repositorio. Nunca toca produccion. Datos reales: los respaldos de produccion se
pasan por ruta y nunca entran al repositorio.

  python scripts/test_limpiar_ensayo.py --jar <backend.jar> --trabajo <carpeta fuera del repo>
      simulada: "antes" = cafeoccidente_test sin compras; "actual" = cafeoccidente_test con cambios a mano despues.
  python scripts/test_limpiar_ensayo.py --jar <backend.jar> --trabajo <carpeta> --antes <antes.dump> --actual <actual.dump>
      con dos respaldos de produccion (ej. cafeoccidente_20261201_1133.dump y el mas reciente).

Comprueba: sin compras; Flyway en la ultima version; usuarios, permisos, usuarios_agencias, agencias (con prefijo_punto y
activa), codigos_contables_agencia, cuentas_contabilizado, cupos_ness y cargas_cupos_ness iguales a lo que habia antes de
limpiar; el historial de esas entidades; las filas de prueba borradas por id; y sin el esquema conservar.
"""
import argparse
import os
import shutil
import subprocess
import sys
import time
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
CONTAINER = "cafeoccidente-postgres"
DB = "limpieza_prueba"
KEPT = ["agencias", "codigos_contables_agencia", "cuentas_contabilizado", "usuarios", "permisos", "usuarios_agencias",
        "cupos_ness", "cargas_cupos_ness"]
PORT = "8094"


def env_values():
    values = {}
    for line in (ROOT / "cafeoccidente-backend/.env").read_text(encoding="utf-8").splitlines():
        if "=" in line and not line.lstrip().startswith("#"):
            k, v = line.split("=", 1)
            values[k.strip()] = v.strip()
    return values


ENV = env_values()


def psql(sql, db=DB):
    out = subprocess.run(["docker", "exec", "-i", CONTAINER, "psql", "-X", "-q", "-A", "-t", "-v", "ON_ERROR_STOP=1",
                          "-U", ENV["DB_USER"], "-d", db], input=sql, capture_output=True, text=True, encoding="utf-8")
    if out.returncode:
        raise SystemExit(f"psql fallo:\n{out.stderr}\n{sql[:300]}")
    return out.stdout.strip()


def restore(dump, db=DB):
    psql(f"DROP DATABASE IF EXISTS {db}", "postgres")
    # Como en produccion (roles-bd-administrada.sql): la base es del migrador, que asi puede crear en public.
    psql(f"CREATE DATABASE {db} OWNER cafeoccidente_migrador", "postgres")
    with open(dump, "rb") as f:
        subprocess.run(["docker", "exec", "-i", CONTAINER, "pg_restore", "-U", ENV["DB_USER"], "-d", db, "--no-owner"],
                       stdin=f, capture_output=True)


def dump(db, target):
    with open(target, "wb") as out:
        subprocess.run(["docker", "exec", CONTAINER, "pg_dump", "-U", ENV["DB_USER"], "-Fc", db], stdout=out, check=True)


def simulated(work):
    """antes = cafeoccidente_test sin compras (como produccion antes del ensayo); actual = cafeoccidente_test con lo que
    se hizo a mano despues: prefijo y activa de agencias, un codigo contable, una cuenta, un usuario y un permiso."""
    base = work / "test.dump"
    dump("cafeoccidente_test", base)
    restore(base, "limpieza_antes")
    psql("TRUNCATE compras_cafe_seco, compras_pasilla, compras_cafe_verde, remesas, remisiones, inventarios,"
         " compras_anunciadas, movimientos_caja, suministros CASCADE", "limpieza_antes")
    antes = work / "cafeoccidente_20261201_1133.dump"
    dump("limpieza_antes", antes)
    psql("DROP DATABASE limpieza_antes", "postgres")
    restore(base)
    psql("""UPDATE agencias SET prefijo_punto = 'ML' WHERE nombre_access = 'MALLAMA';
            UPDATE agencias SET activa = false WHERE nombre_access = 'BUESACO2';
            UPDATE codigos_contables_agencia SET ccosto = 28, sccosto = 202, cod_vend = 1, cod_ciudad = 28,
              cod_bodega = 2802, tipo_comp = 'P' WHERE nombre_plano = 'BUESACO2 OCCIDENTE';
            UPDATE cuentas_contabilizado SET descripcion = 'COMPRA CAFE RP (editada)' WHERE archivo = 'PLANO'
              AND tipo = 'RP' AND secuencia = 6;
            INSERT INTO historial_cambios (fecha, usuario_id, entidad, entidad_id, accion, agencia_id, antes, despues)
              SELECT now(), min(id), 'PARAMETRO_CONTABLE', 22, 'MODIFICAR', 22, '{}'::jsonb, '{"ccosto":"28"}'::jsonb
              FROM usuarios;
            INSERT INTO usuarios (usuario, contrasena_hash, activo, rol_id, agencia_id, cedula)
              SELECT 'prueba_limpieza_borrar', 'x', true, rol_id, agencia_id, NULL FROM usuarios ORDER BY id LIMIT 1;""")
    return antes


def snapshot():
    """Por tabla conservada: filas y md5 de su contenido (ordenado por su llave)."""
    result = {}
    for t in KEPT:
        key = "agencia_id" if t == "codigos_contables_agencia" else "id"
        result[t] = psql(f"SELECT count(*) || ' ' || md5(COALESCE(string_agg(x::text, '|' ORDER BY x.{key}), ''))"
                         f" FROM {t} x")
    result["historial"] = psql("SELECT count(*) FROM historial_cambios WHERE entidad IN"
                               " ('USUARIO', 'PERMISO', 'AGENCIA', 'PARAMETRO_CONTABLE')")
    return result


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--jar", required=True)
    parser.add_argument("--trabajo", required=True)
    parser.add_argument("--antes")
    parser.add_argument("--actual")
    parser.add_argument("--dejar-base", action="store_true",
                        help=f"si pasa, deja {DB} limpia para ensayar la carga encima (se borra a mano despues)")
    args = parser.parse_args()
    work = Path(args.trabajo).resolve()
    if ROOT in work.parents or work == ROOT:
        raise SystemExit("La carpeta de trabajo debe estar FUERA del repositorio.")
    created_work = not work.exists()
    work.mkdir(parents=True, exist_ok=True)

    if args.antes and args.actual:
        antes = work / Path(args.antes).name
        if Path(args.antes).resolve() != antes:
            shutil.copyfile(args.antes, antes)
        restore(args.actual)
        test_user = None
    else:
        antes = simulated(work)
        test_user = psql("SELECT id FROM usuarios WHERE usuario = 'prueba_limpieza_borrar'")
    # Con datos reales se compara todo; en la simulada se borra una fila de prueba y se revisan los cambios a mano.
    before = None if test_user else snapshot()

    # limpiar-ensayo.sh expande estos comandos sin comillas: cada uno es un script de una linea, sin espacios en la ruta.
    log = work / "backend_limpieza.log"
    jar = Path(args.jar).resolve()
    java = (Path(os.environ["JAVA_HOME"]) / "bin" / "java").as_posix() if os.environ.get("JAVA_HOME") else "java"
    helpers = {
        "arrancar.sh": f'nohup "{java}" -jar "{jar.as_posix()}" --server.port={PORT} > "{log.as_posix()}" 2>&1 &\n',
        # Por linea de comandos, no por puerto: un backend que aun arranca no escucha todavia.
        "parar.sh": "powershell -NoProfile -Command \"Get-CimInstance Win32_Process -Filter \\\"Name='java.exe'\\\""
                    f" | Where-Object {{ \\$_.CommandLine -like '*server.port={PORT}*' }}"
                    " | ForEach-Object { Stop-Process -Id \\$_.ProcessId -Force }\"\n",
        # El restaurar.sh del contenedor backup, de verdad, con un rclone falso que toma el respaldo de /tmp/limpieza.
        "restaurar.sh": f'MSYS_NO_PATHCONV=1 docker exec -i -e PGDATABASE={DB} -e PGUSER={ENV["DB_USER"]} -e PATH=/tmp/limpieza:/usr/bin:/bin'
                        f' -e SPACES_BUCKET=local {CONTAINER} sh /tmp/limpieza/restaurar.sh "$1"\n',
        "log.sh": f'cat "{log.as_posix()}" 2>/dev/null; true\n',
    }
    subprocess.run(["docker", "exec", CONTAINER, "sh", "-c", "rm -rf /tmp/limpieza && mkdir /tmp/limpieza"], check=True)
    fake_rclone = '#!/bin/sh\n[ "$1" = copyto ] && cp "/tmp/limpieza/$(basename "$2")" "$3"\n'
    subprocess.run(["docker", "exec", "-i", CONTAINER, "sh", "-c",
                    "cat > /tmp/limpieza/rclone && chmod +x /tmp/limpieza/rclone"], input=fake_rclone.encode(), check=True)
    subprocess.run(["docker", "cp", str(ROOT / "deploy/digitalocean/respaldo/restaurar.sh"),
                    f"{CONTAINER}:/tmp/limpieza/restaurar.sh"], check=True)
    subprocess.run(["docker", "cp", str(antes), f"{CONTAINER}:/tmp/limpieza/{antes.name}"], check=True)
    # restaurar.sh conserva los dueños del respaldo: en local se crean (sin login) los roles de produccion que falten.
    owners = subprocess.run(["docker", "exec", CONTAINER, "sh", "-c", f"pg_restore -l /tmp/limpieza/{antes.name}"
                             " | awk '$1 ~ /;$/ && NF > 6 {print $NF}' | sort -u"], capture_output=True, text=True).stdout
    for owner in owners.split():
        psql(f"DO $$ BEGIN IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = '{owner}') THEN"
             f" CREATE ROLE \"{owner}\" NOLOGIN; END IF; END $$", "postgres")
    for name, body in helpers.items():
        (work / name).write_text(body, encoding="utf-8", newline="\n")
    helper = lambda name: f"sh {(work / name).as_posix()}"
    if " " in str(work):
        raise SystemExit("La carpeta de trabajo no puede tener espacios (limpiar-ensayo.sh no pone comillas).")
    script_env = {**os.environ,
                  "PSQL": f"docker exec -i {CONTAINER} psql -X -q -v ON_ERROR_STOP=1 -U {ENV['DB_USER']} -d {DB}",
                  "RESPALDAR": "true",
                  "RESTAURAR": helper("restaurar.sh"),
                  "PARAR_BACKEND": helper("parar.sh"),
                  "ARRANCAR_BACKEND": helper("arrancar.sh"),
                  "LOG_BACKEND": helper("log.sh"),
                  "MIGRACIONES": str(ROOT / "cafeoccidente-backend/src/main/resources/db/migration"),
                  "DB_URL": f"jdbc:postgresql://localhost:5433/{DB}", "DB_USER": ENV["DB_USER"],
                  "DB_PASSWORD": ENV["DB_PASSWORD"], "JWT_SECRET": ENV.get("JWT_SECRET", ""),
                  "ADMIN_USERNAME": ENV.get("ADMIN_USERNAME", ""), "ADMIN_PASSWORD": ENV.get("ADMIN_PASSWORD", "")}
    stop = ["sh", str(work / "parar.sh")]
    ids = [f"usuarios:{test_user}"] if test_user else []
    started = time.monotonic()
    # En bytes: en Windows el modo texto mandaria "LIMPIAR\r\n" y el script no lo aceptaria.
    raw = subprocess.run(["sh", str(ROOT / "deploy/digitalocean/limpiar-ensayo.sh"), antes.name, *ids],
                         input=b"LIMPIAR\n", capture_output=True, env=script_env)
    run = subprocess.CompletedProcess(raw.args, raw.returncode, raw.stdout.decode("utf-8", "replace"),
                                      raw.stderr.decode("utf-8", "replace"))
    subprocess.run(stop)
    print(run.stdout[-3000:])
    if run.returncode:
        print(run.stderr[-3000:])
        raise SystemExit(f"limpiar-ensayo.sh fallo (codigo {run.returncode})")

    problems = []
    purchases = psql("SELECT (SELECT count(*) FROM compras_cafe_seco) + (SELECT count(*) FROM compras_pasilla)"
                     " + (SELECT count(*) FROM compras_cafe_verde)")
    if purchases != "0":
        problems.append(f"quedaron {purchases} compras")
    expected = max(int(p.name[1:].split("__")[0]) for p in (ROOT / "cafeoccidente-backend/src/main/resources/db/migration")
                   .glob("V*__*.sql"))
    version = psql("SELECT max(version::int) FROM flyway_schema_history WHERE success AND version IS NOT NULL")
    if version != str(expected):
        problems.append(f"Flyway en V{version}, esperado V{expected}")
    if psql("SELECT count(*) FROM pg_namespace WHERE nspname = 'conservar'") != "0":
        problems.append("quedo el esquema conservar")
    after = snapshot()
    if before is not None:
        for t, v in before.items():
            if after.get(t) != v:
                problems.append(f"{t}: antes {v}, despues {after.get(t)}")
    else:
        checks = {
            "prefijo de Mallama ML": "SELECT prefijo_punto FROM agencias WHERE nombre_access = 'MALLAMA'",
            "Buesaco 2 inactiva": "SELECT activa::text FROM agencias WHERE nombre_access = 'BUESACO2'",
            "codigos de Buesaco 2": "SELECT ccosto || '/' || cod_bodega FROM codigos_contables_agencia"
                                    " WHERE nombre_plano = 'BUESACO2 OCCIDENTE'",
            "cuenta editada": "SELECT descripcion FROM cuentas_contabilizado WHERE archivo = 'PLANO' AND tipo = 'RP'"
                              " AND secuencia = 6",
            "historial de parametros": "SELECT count(*) FROM historial_cambios WHERE entidad = 'PARAMETRO_CONTABLE'",
            "usuario de prueba borrado": "SELECT count(*) FROM usuarios WHERE usuario = 'prueba_limpieza_borrar'",
        }
        expected_values = {"prefijo de Mallama ML": "ML", "Buesaco 2 inactiva": "false",
                           "codigos de Buesaco 2": "28/2802", "cuenta editada": "COMPRA CAFE RP (editada)",
                           "historial de parametros": "1", "usuario de prueba borrado": "0"}
        for name, sql in checks.items():
            got = psql(sql)
            if got != expected_values[name]:
                problems.append(f"{name}: esperado {expected_values[name]}, quedo {got}")
    print(f"Tiempo: {time.monotonic() - started:.0f} s")
    if problems:
        print("FALLA:\n  " + "\n  ".join(problems))
        return 1
    print("OK: sin compras, Flyway V%s, se conservo todo lo pedido y no quedo el esquema conservar." % version)
    for t in KEPT:
        print(f"  {t}: {psql(f'SELECT count(*) FROM {t}')}")
    print(f"  historial (usuarios, permisos, agencias, parametros contables): {after['historial']}")
    # Si pasa, no queda nada: la base temporal, lo copiado al contenedor y la carpeta de trabajo (si la creo esta prueba).
    if args.dejar_base:
        print(f"La base {DB} queda limpia para ensayar la carga (borrarla al terminar).")
        return 0
    psql(f"DROP DATABASE {DB}", "postgres")
    subprocess.run(["docker", "exec", CONTAINER, "rm", "-rf", "/tmp/limpieza"], check=True)
    if created_work:
        shutil.rmtree(work)
    return 0


if __name__ == "__main__":
    sys.exit(main())
