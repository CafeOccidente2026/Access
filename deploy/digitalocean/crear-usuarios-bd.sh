#!/bin/sh
# Crea en la base administrada la base y sus usuarios FLYWAY_USER (dueno del esquema) y DB_USER (la app), con las
# claves de .env.prod. Se corre una vez, desde deploy/digitalocean/, en el Droplet (o en un PC con Docker y la IP
# en las fuentes de confianza de la base). Pide la clave de doadmin: no se guarda en ningun archivo.
#   ./crear-usuarios-bd.sh
set -eu
cd "$(dirname "$0")"
[ -f .env.prod ] || { echo "Falta .env.prod (copie .env.prod.example y llenelo)." >&2; exit 1; }
set -a; . ./.env.prod; set +a
CA="${DB_CA_CERT:-./certs/ca-certificate.crt}"
[ -f "$CA" ] || { echo "Falta el certificado de la base en $CA (Databases > la base > Download CA certificate)." >&2; exit 1; }
printf 'Clave de %s (Databases > la base > Connection details): ' "${DB_ADMIN_USER:-doadmin}"
stty -echo 2>/dev/null || true; read -r clave_admin || true; stty echo 2>/dev/null || true; echo
[ -n "$clave_admin" ] || { echo "Sin clave: no se hizo nada." >&2; exit 1; }

# Las claves y el certificado pasan como variables de entorno (-e NOMBRE sin valor) y el SQL por la entrada estandar:
# nada queda en la linea de comandos y no hace falta montar archivos (igual en Linux y en Windows).
export PGPASSWORD="$clave_admin" CLAVE_MIGRADOR="$FLYWAY_PASSWORD" CLAVE_APP="$DB_PASSWORD" CA_PEM="$(cat "$CA")"
export CONEXION="host=$DB_HOST port=${DB_PORT:-25060} dbname=${DB_ADMIN_BASE:-defaultdb} user=${DB_ADMIN_USER:-doadmin} sslmode=verify-full sslrootcert=/tmp/ca.crt"
docker run --rm -i -e PGPASSWORD -e CLAVE_MIGRADOR -e CLAVE_APP -e CA_PEM -e CONEXION \
	-e BASE="$DB_NAME" -e MIGRADOR="$FLYWAY_USER" -e APP="$DB_USER" postgres:18 \
	sh -c 'echo "$CA_PEM" > /tmp/ca.crt && psql "$CONEXION" -v ON_ERROR_STOP=1 -v base="$BASE" -v migrador="$MIGRADOR" -v app="$APP" -f -' \
	< roles-bd-administrada.sql
