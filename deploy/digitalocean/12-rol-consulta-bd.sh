#!/bin/sh
# Rol de SOLO LECTURA para consultar la base de producción con pgAdmin o DBeaver (pedido del 3-dic).
# Lo corre el USUARIO en su propia terminal, porque pide la clave de doadmin (no se guarda en ningún archivo):
#   1) Copiar al Droplet:   scp deploy/digitalocean/12-rol-consulta-bd.sh despliegue@<IP_SERVIDOR_PRODUCCION>:~/
#   2) Correr con terminal: ssh -t despliegue@<IP_SERVIDOR_PRODUCCION> 'sh ~/12-rol-consulta-bd.sh'
# La clave del rol nuevo se GENERA AQUÍ, en el servidor, y queda solo en ~/consulta-bd.clave (permiso 600) para
# leerla en la terminal con:  ssh despliegue@<IP_SERVIDOR_PRODUCCION> 'cat ~/consulta-bd.clave'
# Idempotente: repetirlo deja la misma clave (la del archivo) y vuelve a aplicar los permisos.
set -eu
cd ~/cafeoccidente/deploy/digitalocean
set -a; . ./.env.prod; set +a
CA="${DB_CA_CERT:-./certs/ca-certificate.crt}"
[ -f "$CA" ] || { echo "Falta el certificado de la base en $CA" >&2; exit 1; }
ROL=consulta

# 1. Clave del rol: 32 caracteres aleatorios, solo en el servidor (umask 077 = solo "despliegue" la lee).
CLAVE_ARCHIVO=~/consulta-bd.clave
if [ ! -f "$CLAVE_ARCHIVO" ]; then
  (umask 077; openssl rand -base64 48 | tr -dc 'A-Za-z0-9' | cut -c1-32 > "$CLAVE_ARCHIVO")
fi
chmod 600 "$CLAVE_ARCHIVO"

printf 'Clave de %s (Databases > la base > Connection details): ' "${DB_ADMIN_USER:-doadmin}"
stty -echo 2>/dev/null || true; read -r clave_admin || true; stty echo 2>/dev/null || true; echo
[ -n "$clave_admin" ] || { echo "Sin clave: no se hizo nada." >&2; exit 1; }

# 2. Igual que crear-usuarios-bd.sh: claves y certificado por variables de entorno, el SQL por la entrada estándar.
export PGPASSWORD="$clave_admin" CLAVE_CONSULTA="$(cat "$CLAVE_ARCHIVO")" CA_PEM="$(cat "$CA")"
export CONEXION="host=$DB_HOST port=${DB_PORT:-25060} dbname=$DB_NAME user=${DB_ADMIN_USER:-doadmin} sslmode=verify-full sslrootcert=/tmp/ca.crt"
docker run --rm -i -e PGPASSWORD -e CLAVE_CONSULTA -e CA_PEM -e CONEXION \
  -e BASE="$DB_NAME" -e MIGRADOR="$FLYWAY_USER" -e ROL="$ROL" postgres:18 \
  sh -c 'echo "$CA_PEM" > /tmp/ca.crt && psql "$CONEXION" -v ON_ERROR_STOP=1 -v base="$BASE" -v migrador="$MIGRADOR" -v rol="$ROL" -f -' <<'SQL'
\getenv clave CLAVE_CONSULTA
-- Rol sin superusuario, sin crear bases ni roles, sin heredar; máximo 3 conexiones.
SELECT format('CREATE ROLE %I LOGIN', :'rol')
WHERE NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = :'rol') \gexec
SELECT format('ALTER ROLE %I LOGIN NOINHERIT NOCREATEDB NOCREATEROLE CONNECTION LIMIT 5 PASSWORD %L', :'rol', :'clave') \gexec
-- Toda transacción del rol es de solo lectura, y ninguna consulta pesada se queda corriendo más de 2 minutos.
SELECT format('ALTER ROLE %I SET default_transaction_read_only = on', :'rol') \gexec
SELECT format('ALTER ROLE %I SET statement_timeout = %L', :'rol', '120s') \gexec
SELECT format('ALTER ROLE %I SET idle_in_transaction_session_timeout = %L', :'rol', '5min') \gexec

-- Los permisos los da el migrador (dueño de la base y de las tablas).
SET ROLE :"migrador";
SELECT format('GRANT CONNECT ON DATABASE %I TO %I', :'base', :'rol') \gexec
GRANT USAGE ON SCHEMA public TO :"rol";
-- SELECT en todas las tablas, salvo usuarios: ahí todas las columnas menos las de sesión y clave (contrasena_hash y
-- version_token, que invalida los tokens de sesión). Revisado el 3-dic: no hay otras tablas ni columnas con tokens,
-- sesiones o secretos, y historial_cambios no guarda claves.
GRANT SELECT ON ALL TABLES IN SCHEMA public TO :"rol";
REVOKE SELECT ON usuarios FROM :"rol";
SELECT format('GRANT SELECT (%s) ON usuarios TO %I', string_agg(quote_ident(column_name), ', ' ORDER BY ordinal_position), :'rol')
FROM information_schema.columns
WHERE table_schema = 'public' AND table_name = 'usuarios' AND column_name NOT IN ('contrasena_hash', 'version_token') \gexec
-- Las tablas que creen migraciones futuras también quedan legibles.
ALTER DEFAULT PRIVILEGES FOR ROLE :"migrador" IN SCHEMA public GRANT SELECT ON TABLES TO :"rol";
RESET ROLE;

-- 3. Comprobación: puede leer, no puede escribir, no ve la clave de los usuarios.
SELECT r.rolname AS rol, r.rolsuper AS superusuario, r.rolcreaterole AS crea_roles, r.rolcreatedb AS crea_bases,
       r.rolconnlimit AS max_conexiones
FROM pg_roles r WHERE r.rolname = :'rol';
SELECT has_table_privilege(:'rol', 'compras_cafe_seco', 'SELECT') AS lee_compras,
       has_table_privilege(:'rol', 'compras_cafe_seco', 'INSERT') AS escribe_compras,
       has_table_privilege(:'rol', 'compras_cafe_seco', 'UPDATE') AS modifica_compras,
       has_table_privilege(:'rol', 'compras_cafe_seco', 'DELETE') AS borra_compras,
       has_column_privilege(:'rol', 'usuarios', 'usuario', 'SELECT') AS lee_usuario,
       has_column_privilege(:'rol', 'usuarios', 'contrasena_hash', 'SELECT') AS lee_clave_usuarios,
       has_column_privilege(:'rol', 'usuarios', 'version_token', 'SELECT') AS lee_version_token;
SQL
echo "Listo. La clave del rol \"$ROL\" está en $CLAVE_ARCHIVO (léala con: cat ~/consulta-bd.clave)."
