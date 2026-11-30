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
pg_restore -l "$archivo" > /dev/null
# --clean --if-exists: borra y recrea cada objeto del respaldo. Una sola transaccion: si algo falla, no cambia nada.
pg_restore --clean --if-exists --single-transaction --exit-on-error -d "$PGDATABASE" "$archivo"
rm -f "$archivo"
echo "Base restaurada desde $ORIGEN/$(basename "$1")"
