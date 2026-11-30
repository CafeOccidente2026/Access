#!/bin/sh
# Reemplaza la base de produccion con un respaldo de DigitalOcean Spaces. Desde deploy/digitalocean/:
#   ./restaurar-spaces.sh                 lista los respaldos que hay en Spaces
#   ./restaurar-spaces.sh <nombre.dump>   restaura ese respaldo (pide escribir SI)
set -eu
cd "$(dirname "$0")"
compose="docker compose -f docker-compose.prod.yml --env-file .env.prod"
if [ -z "${1:-}" ]; then
	$compose exec -T backup restaurar.sh --lista
	exit 0
fi
printf 'Se borra la base actual y se reemplaza con %s.\nEscriba SI para seguir: ' "$1"
read -r respuesta
[ "$respuesta" = "SI" ] || { echo "Cancelado."; exit 1; }
$compose stop backend
if $compose exec -T backup restaurar.sh "$1"; then
	$compose start backend
	echo "Listo. Revise el log del backend: $compose logs --tail 50 backend"
else
	$compose start backend
	echo "ERROR: la restauracion fallo; la base quedo como estaba (una sola transaccion)." >&2
	exit 1
fi
