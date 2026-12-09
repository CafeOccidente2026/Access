# Solo lee: agencias de produccion que todavia no tienen compras (las que faltan por cargar el lunes 7).
# Lo corre el usuario desde su PC (agente SSH con su llave):
#   ssh despliegue@<IP_SERVIDOR_PRODUCCION> 'bash -s' < deploy/digitalocean/15-agencias-sin-compras.sh
set -euo pipefail
cd ~/cafeoccidente/deploy/digitalocean
C="docker compose -f docker-compose.prod.yml --env-file .env.prod"
# PostgreSQL no admite un alias dentro de una expresion del ORDER BY ("compras = 0"): se calcula en una subconsulta.
$C exec -T backup psql -X -A -F ' | ' -c "
SELECT id, nombre, nombre_access, activa, compras FROM (
  SELECT a.id, a.nombre, a.nombre_access, a.activa,
         (SELECT count(*) FROM compras_cafe_seco c WHERE c.agencia_id = a.id)
       + (SELECT count(*) FROM compras_pasilla c WHERE c.agencia_id = a.id)
       + (SELECT count(*) FROM compras_cafe_verde c WHERE c.agencia_id = a.id) AS compras
  FROM agencias a) t
ORDER BY compras = 0 DESC, id" </dev/null
