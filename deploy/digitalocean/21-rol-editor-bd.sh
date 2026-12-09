#!/bin/sh
# Rol «editor» para quien administra el sistema: corrige datos de CONFIGURACIÓN con pgAdmin (túnel SSH, igual que el
# rol consulta). Pedido del 9-dic. Lee todo (salvo la clave y el token de los usuarios) y solo puede agregar o modificar
# filas en: agencias, codigos_contables_agencia, cuentas_contabilizado, terceros, registros_control y productos
# (la aplicacion no tiene pantalla para agregar o corregir un codigo de producto).
# No borra (sin DELETE ni TRUNCATE), no crea ni cambia tablas, y no escribe en compras, remisiones, remesas,
# anulaciones, historial ni flyway_schema_history. Lo de la operación diaria se hace siempre desde la aplicación.
#
# Lo corre el USUARIO en su propia terminal, porque pide la clave de doadmin (no se guarda en ningún archivo):
#   1) Copiar al Droplet:   scp deploy/digitalocean/21-rol-editor-bd.sh despliegue@<IP_SERVIDOR_PRODUCCION>:~/
#   2) Correr con terminal: ssh -t despliegue@<IP_SERVIDOR_PRODUCCION> 'sh ~/21-rol-editor-bd.sh'
# La clave del rol nuevo se GENERA AQUÍ, en el servidor, y queda solo en ~/editor-bd.clave (permiso 600) para
# leerla en la terminal con:  ssh despliegue@<IP_SERVIDOR_PRODUCCION> 'cat ~/editor-bd.clave'
# Idempotente: repetirlo deja la misma clave (la del archivo) y vuelve a aplicar los permisos.
set -eu
cd ~/cafeoccidente/deploy/digitalocean
set -a; . ./.env.prod; set +a
CA="${DB_CA_CERT:-./certs/ca-certificate.crt}"
[ -f "$CA" ] || { echo "Falta el certificado de la base en $CA" >&2; exit 1; }
ROL=editor

# 1. Clave del rol: 32 caracteres aleatorios, solo en el servidor (umask 077 = solo «despliegue» la lee).
CLAVE_ARCHIVO=~/editor-bd.clave
if [ ! -f "$CLAVE_ARCHIVO" ]; then
  (umask 077; openssl rand -base64 48 | tr -dc 'A-Za-z0-9' | cut -c1-32 > "$CLAVE_ARCHIVO")
fi
chmod 600 "$CLAVE_ARCHIVO"

printf 'Clave de %s (Databases > la base > Connection details): ' "${DB_ADMIN_USER:-doadmin}"
stty -echo 2>/dev/null || true; read -r clave_admin || true; stty echo 2>/dev/null || true; echo
[ -n "$clave_admin" ] || { echo "Sin clave: no se hizo nada." >&2; exit 1; }

# 2. Igual que 12-rol-consulta-bd.sh: claves y certificado por variables de entorno, el SQL por la entrada estándar.
export PGPASSWORD="$clave_admin" CLAVE_EDITOR="$(cat "$CLAVE_ARCHIVO")" CA_PEM="$(cat "$CA")"
export CONEXION="host=$DB_HOST port=${DB_PORT:-25060} dbname=$DB_NAME user=${DB_ADMIN_USER:-doadmin} sslmode=verify-full sslrootcert=/tmp/ca.crt"
docker run --rm -i -e PGPASSWORD -e CLAVE_EDITOR -e CA_PEM -e CONEXION \
  -e BASE="$DB_NAME" -e MIGRADOR="$FLYWAY_USER" -e ROL="$ROL" postgres:18 \
  sh -c 'echo "$CA_PEM" > /tmp/ca.crt && psql "$CONEXION" -v ON_ERROR_STOP=1 -v base="$BASE" -v migrador="$MIGRADOR" -v rol="$ROL" -f -' <<'SQL'
\getenv clave CLAVE_EDITOR
-- Rol sin superusuario, sin crear bases ni roles, sin heredar; máximo 3 conexiones.
SELECT format('CREATE ROLE %I LOGIN', :'rol')
WHERE NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = :'rol') \gexec
SELECT format('ALTER ROLE %I LOGIN NOINHERIT NOCREATEDB NOCREATEROLE CONNECTION LIMIT 3 PASSWORD %L', :'rol', :'clave') \gexec
-- Ninguna sentencia se queda corriendo más de 2 minutos, ni una transacción abierta sin hacer nada más de 5.
SELECT format('ALTER ROLE %I SET statement_timeout = %L', :'rol', '120s') \gexec
SELECT format('ALTER ROLE %I SET idle_in_transaction_session_timeout = %L', :'rol', '5min') \gexec

-- Los permisos los da el migrador (dueño de la base y de las tablas). Repetir el script deja exactamente estos.
SET ROLE :"migrador";
SELECT format('GRANT CONNECT ON DATABASE %I TO %I', :'base', :'rol') \gexec
-- USAGE sin CREATE: no puede crear tablas, vistas ni funciones en el esquema.
GRANT USAGE ON SCHEMA public TO :"rol";
REVOKE CREATE ON SCHEMA public FROM :"rol";
REVOKE ALL ON ALL TABLES IN SCHEMA public FROM :"rol";
REVOKE ALL ON ALL SEQUENCES IN SCHEMA public FROM :"rol";

-- Lectura: todas las tablas, salvo usuarios, donde ve todas las columnas menos contrasena_hash y version_token.
GRANT SELECT ON ALL TABLES IN SCHEMA public TO :"rol";
REVOKE SELECT ON usuarios FROM :"rol";
SELECT format('GRANT SELECT (%s) ON usuarios TO %I', string_agg(quote_ident(column_name), ', ' ORDER BY ordinal_position), :'rol')
FROM information_schema.columns
WHERE table_schema = 'public' AND table_name = 'usuarios' AND column_name NOT IN ('contrasena_hash', 'version_token') \gexec
-- Las tablas que creen migraciones futuras también quedan legibles (nunca escribibles).
ALTER DEFAULT PRIVILEGES FOR ROLE :"migrador" IN SCHEMA public GRANT SELECT ON TABLES TO :"rol";

-- Escritura: solo agregar y modificar, solo en la configuración. Sin DELETE ni TRUNCATE en ninguna tabla.
-- Las que existan (codigos_contables_agencia y cuentas_contabilizado llegan con la V41).
SELECT format('GRANT INSERT, UPDATE ON %I TO %I', t, :'rol')
FROM unnest(ARRAY['agencias', 'codigos_contables_agencia', 'cuentas_contabilizado', 'terceros', 'registros_control',
                   'productos']) t
WHERE to_regclass('public.' || t) IS NOT NULL \gexec
-- El id nuevo de una fila agregada sale de la secuencia de su tabla: solo esas secuencias.
SELECT format('GRANT USAGE ON SEQUENCE %s TO %I', pg_get_serial_sequence('public.' || t, 'id'), :'rol')
FROM unnest(ARRAY['agencias', 'cuentas_contabilizado', 'terceros', 'registros_control', 'productos']) t
WHERE to_regclass('public.' || t) IS NOT NULL AND pg_get_serial_sequence('public.' || t, 'id') IS NOT NULL \gexec
RESET ROLE;

-- 3. Comprobación: lee, edita la configuración, no toca compras ni historial, no borra, no ve la clave de usuarios.
SELECT r.rolname AS rol, r.rolsuper AS superusuario, r.rolcreaterole AS crea_roles, r.rolcreatedb AS crea_bases,
       r.rolconnlimit AS max_conexiones
FROM pg_roles r WHERE r.rolname = :'rol';
SELECT has_table_privilege(:'rol', 'agencias', 'UPDATE') AS edita_agencias,
       has_table_privilege(:'rol', 'terceros', 'INSERT') AS agrega_terceros,
       has_table_privilege(:'rol', 'productos', 'UPDATE') AS edita_productos,
       has_table_privilege(:'rol', 'agencias', 'DELETE') AS borra_agencias,
       has_table_privilege(:'rol', 'compras_cafe_seco', 'SELECT') AS lee_compras,
       has_table_privilege(:'rol', 'compras_cafe_seco', 'UPDATE') AS modifica_compras,
       has_table_privilege(:'rol', 'historial_cambios', 'INSERT') AS escribe_historial,
       has_table_privilege(:'rol', 'flyway_schema_history', 'UPDATE') AS modifica_flyway,
       has_schema_privilege(:'rol', 'public', 'CREATE') AS crea_tablas,
       has_column_privilege(:'rol', 'usuarios', 'contrasena_hash', 'SELECT') AS lee_clave_usuarios;
-- Tablas donde puede escribir (deben ser solo las 6 de configuración).
SELECT string_agg(DISTINCT table_name, ', ' ORDER BY table_name) AS escribe_en
FROM information_schema.role_table_grants
WHERE grantee = :'rol' AND privilege_type IN ('INSERT', 'UPDATE', 'DELETE', 'TRUNCATE');
SQL
echo "Listo. La clave del rol \"$ROL\" está en $CLAVE_ARCHIVO (léala con: cat ~/editor-bd.clave)."
