"""
Check de bd.py (sin base ni Docker): python scripts/test_bd.py
"""
from pathlib import Path

from bd import backup_dir, dump, remote, tool_command


def check_local():
    # Sin PGHOST: el contenedor local de siempre, como superusuario postgres.
    assert not remote({})
    assert tool_command("pg_dump", "cafeoccidente_test", ["-Fc"], {}) == [
        "docker", "exec", "-i", "cafeoccidente-postgres", "pg_dump", "-U", "postgres", "-d", "cafeoccidente_test", "-Fc"]


def check_remote():
    # 30-nov: con PGHOST, la base de la nube: postgres:18 en docker run con las variables de libpq. La clave pasa por
    # el entorno ("-e PGPASSWORD" sin valor) y nunca aparece en la linea de comandos.
    environ = {"PGHOST": "base.ejemplo.com", "PGPORT": "25060", "PGUSER": "migrador", "PGPASSWORD": "clave-secreta",
               "PGSSLMODE": "verify-full", "PGSSLROOTCERT": "certs/ca.crt"}
    cmd = tool_command("psql", "cafeoccidente", ["-At"], environ)
    assert remote(environ)
    assert cmd[:4] == ["docker", "run", "--rm", "-i"]
    assert ["-e", "PGPASSWORD"] == cmd[cmd.index("PGPASSWORD") - 1:cmd.index("PGPASSWORD") + 1]
    assert not any("clave-secreta" in part for part in cmd)
    assert f"{Path('certs/ca.crt').resolve()}:/certs/ca.crt:ro" in cmd and "PGSSLROOTCERT=/certs/ca.crt" in cmd
    assert cmd[-5:] == ["postgres:18", "psql", "-d", "cafeoccidente", "-At"]


def check_docker_host():
    # Solo para probar en local: el PC llega a la base por localhost y los contenedores por host.docker.internal.
    environ = {"PGHOST": "localhost", "PGHOST_DOCKER": "host.docker.internal", "PGPASSWORD": "x"}
    cmd = tool_command("pg_dump", "b", [], environ)
    assert "PGHOST=host.docker.internal" in cmd and "PGHOST" not in cmd


def check_backup_dir(tmp):
    assert backup_dir({"RESPALDOS_DIR": str(tmp)}) == tmp and tmp.is_dir()


def check_step_backup_skipped():
    # 4-dic: dentro de carga_definitiva cada paso no respalda; la carga ya lo hizo al inicio (y lo hace al final).
    skipped = dump("b", "migrar_punto", environ={"RESPALDO_DE_LA_CARGA": "inicio.dump"})
    assert "omitido" in skipped and "inicio.dump" in skipped


def main():
    import tempfile

    check_local()
    check_remote()
    check_docker_host()
    check_step_backup_skipped()
    with tempfile.TemporaryDirectory() as folder:
        check_backup_dir(Path(folder) / "respaldos")
    print("OK")


if __name__ == "__main__":
    main()
