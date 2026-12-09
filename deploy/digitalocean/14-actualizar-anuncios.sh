# Actualiza el servidor con main tras el merge del PR develop -> main del #178 (Aplicar todos y Guardar todos en
# "Actualizar Anuncio con Factor"). Sin migraciones nuevas: la base debe seguir en la version 38.
# Lo corre el usuario desde su PC (agente SSH con su llave):
#   ssh despliegue@<IP_SERVIDOR_PRODUCCION> 'bash -s' < deploy/digitalocean/14-actualizar-anuncios.sh
# Todo "$C exec" lleva </dev/null: si no, docker exec se come el resto de este script (bash -s).
set -euo pipefail
cd ~/cafeoccidente/deploy/digitalocean
C="docker compose -f docker-compose.prod.yml --env-file .env.prod"

# 1. Respaldo antes, a Spaces. Si falla, no se actualiza nada.
echo "=== Respaldo antes"
if ! $C exec -T backup respaldo.sh ahora </dev/null; then
  echo "El respaldo fallo: no se actualiza nada." >&2
  exit 1
fi

# 2. Codigo: solo fast-forward de main y sin cambios locales.
echo "=== Codigo"
cd ~/cafeoccidente
if [ -n "$(git status --porcelain)" ]; then
  echo "Hay cambios locales en el servidor: me detengo" >&2
  git status --short >&2
  exit 1
fi
ANTES=$(git rev-parse --short HEAD)
git switch main
git pull --ff-only
echo "main: $ANTES -> $(git rev-parse --short HEAD)"
git diff --stat "$ANTES" HEAD | tail -1

# 3. Reconstruye y recrea backend y web (la base es la administrada; backup no cambia).
echo "=== Backend y web"
cd deploy/digitalocean
$C build --pull backend web
INICIO=$(date -u +%Y-%m-%dT%H:%M:%SZ)
$C up -d --no-deps backend web
ARRANCO=no
for i in $(seq 1 30); do
  LOG=$($C logs --since "$INICIO" backend 2>&1)
  if echo "$LOG" | grep -q "Started BackendApplication"; then ARRANCO=si; break; fi
  if echo "$LOG" | grep -qE "APPLICATION FAILED|FlywayException"; then break; fi
  sleep 10
done
echo "Backend arranco: $ARRANCO"

# 4. Errores del arranque y version de Flyway (debe seguir en 38: este cambio no trae migraciones).
echo "=== Errores (vacio = ninguno)"
$C logs --since "$INICIO" backend 2>&1 | grep -E " ERROR |APPLICATION FAILED|FlywayException|Exception" | cut -c1-220 || true
echo "=== Ultima version de flyway_schema_history (debe ser 38, success = t)"
$C exec -T backup psql -X -A -F ' | ' -c "SELECT version, description, success, installed_on FROM flyway_schema_history
  WHERE version IS NOT NULL ORDER BY installed_rank DESC LIMIT 1" </dev/null

# 5. Estado de los contenedores y comprobacion contra el dominio.
echo "=== Contenedores"
$C ps --format '{{.Service}} {{.Status}}'
sleep 5
curl -s -o /dev/null -w "HTTPS %{http_code} (esperado 200)\n" https://compras.cafeoccidente.co/
curl -s -o /dev/null -w "/api/me sin sesion %{http_code} (esperado 401)\n" https://compras.cafeoccidente.co/api/me
[ "$ARRANCO" = si ] || { echo "El backend no arranco: revisar el log y, si hace falta, restaurar el respaldo de hoy" >&2; exit 1; }
