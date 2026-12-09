#!/bin/sh
# Restaura la base administrada desde un respaldo de Spaces. Corre dentro del contenedor "backup", con el backend
# detenido (lo hace ../restaurar-spaces.sh). Uso: restaurar.sh <nombre.dump>   |   restaurar.sh --lista
set -eu
ORIGEN="spaces:${SPACES_BUCKET}/${SPACES_CARPETA:-respaldos}"
if [ "${1:-}" = "--lista" ] || [ -z "${1:-}" ]; then
	rclone lsl --include "${PGDATABASE}_*.dump" "$ORIGEN" | sort -k2,3
	exit 0
fi
archivo="/tmp/$(basename "$1")"
rclone copyto "$ORIGEN/$(basename "$1")" "$archivo"
indice=$(pg_restore -l "$archivo")
# 9-dic: un respaldo de antes de una migracion no trae las tablas ni las funciones que ella creo, y --clean no las borra:
# una tabla nueva con FK a una del respaldo impide recrearla, y una funcion que sobra hace fallar a Flyway al volver a
# crearla. Se borran (CASCADE) en la misma transaccion de la restauracion; Flyway las crea otra vez al arrancar.
tablas=$(printf '%s\n' "$indice" | awk '$4 == "TABLE" && $5 == "public" {print $6}' | paste -sd, -)
funciones=$(printf '%s\n' "$indice" | awk '$4 == "FUNCTION" && $5 == "public" {sub(/\(.*/, "", $6); print $6}' | paste -sd, -)
sobrantes=$(psql -X -A -t -v ON_ERROR_STOP=1 -v tablas="$tablas" -v funciones="$funciones" <<'SQL'
SELECT format('DROP TABLE IF EXISTS public.%I CASCADE;', tablename) FROM pg_tables
WHERE schemaname = 'public' AND tablename <> ALL (string_to_array(:'tablas', ','))
UNION ALL
SELECT format('DROP FUNCTION IF EXISTS public.%I(%s) CASCADE;', p.proname, pg_get_function_identity_arguments(p.oid))
FROM pg_proc p JOIN pg_namespace n ON n.oid = p.pronamespace
WHERE n.nspname = 'public' AND p.proname <> ALL (string_to_array(:'funciones', ','));
SQL
)
if [ -n "$sobrantes" ]; then
	printf 'No estan en el respaldo (se borran en la misma transaccion):\n%s\n' "$sobrantes"
fi
# --clean --if-exists: borra y recrea cada objeto del respaldo. El SQL se arma completo en un archivo antes de aplicarlo
# (un pg_restore cortado a medias no llega a psql). Una sola transaccion: si algo falla, no cambia nada.
sql="$archivo.sql"
printf '%s\n' "SET client_min_messages = warning;" "$sobrantes" > "$sql"
pg_restore --clean --if-exists -f - "$archivo" >> "$sql"
psql -X -q -v ON_ERROR_STOP=1 --single-transaction -d "$PGDATABASE" -f "$sql" -o /dev/null
rm -f "$archivo" "$sql"
echo "Base restaurada desde $ORIGEN/$(basename "$1")"
