#!/bin/sh
# Respaldo diario de la base administrada (pg_dump -Fc) subido a DigitalOcean Spaces, fuera del servidor.
# Corre todos los dias a RESPALDO_HORA (TZ del contenedor: America/Bogota) y borra en Spaces los de mas de
# RESPALDO_DIAS dias. "respaldo.sh ahora" hace uno al momento. En el servidor no queda ninguna copia.
# Conexion: PGHOST, PGPORT, PGDATABASE, PGUSER, PGPASSWORD, PGSSLMODE, PGSSLROOTCERT. Destino: el remoto "spaces"
# de rclone (RCLONE_CONFIG_SPACES_*), SPACES_BUCKET y SPACES_CARPETA.
set -u
DIAS="${RESPALDO_DIAS:-30}"
HORA="${RESPALDO_HORA:-23:00}"
DESTINO="spaces:${SPACES_BUCKET}/${SPACES_CARPETA:-respaldos}"

respaldar() {
	nombre="${PGDATABASE}_$(date +%Y%m%d_%H%M).dump"
	temporal="/tmp/$nombre"
	# pg_restore -l comprueba que el archivo se puede leer; rclone copyto verifica tamano y suma al subir.
	if pg_dump -Fc -f "$temporal" && pg_restore -l "$temporal" > /dev/null && rclone copyto "$temporal" "$DESTINO/$nombre"; then
		rm -f "$temporal"
		rclone delete --min-age "${DIAS}d" --include "${PGDATABASE}_*.dump" "$DESTINO"
		echo "Respaldo listo: $DESTINO/$nombre"
	else
		rm -f "$temporal"
		echo "ERROR: fallo el respaldo de $(date)" >&2
		return 1
	fi
}

if [ "${1:-}" = "ahora" ]; then
	respaldar
	exit $?
fi

while true; do
	ahora=$(date +%s)
	siguiente=$(date -d "$HORA" +%s)
	[ "$siguiente" -le "$ahora" ] && siguiente=$((siguiente + 86400))
	sleep $((siguiente - ahora))
	respaldar || true
done
