# Actualiza el servidor con main tras el merge del PR develop -> main (#174, #175 y #176; migraciones V37 y V38).
# Lo corre el usuario desde su PC (agente SSH con su llave):
#   ssh despliegue@<IP_SERVIDOR_PRODUCCION> 'bash -s' < deploy/digitalocean/13-actualizar-usuarios-agencias.sh
# Todo "$C exec" lleva </dev/null: si no, docker exec se come el resto de este script (bash -s).
set -euo pipefail
cd ~/cafeoccidente/deploy/digitalocean
C="docker compose -f docker-compose.prod.yml --env-file .env.prod"

# 1. Respaldo antes, a Spaces. Si falla, set -e detiene todo y no se actualiza nada.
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
ls cafeoccidente-backend/src/main/resources/db/migration | grep -E '^V3[78]__' \
  || { echo "main no trae V37 y V38: me detengo antes de reconstruir" >&2; exit 1; }

# 3. Reconstruye y recrea backend y web (postgres no hay: es la base administrada; backup no cambia).
echo "=== Backend y web"
cd deploy/digitalocean
$C build --pull backend web
INICIO=$(date -u +%Y-%m-%dT%H:%M:%SZ)
$C up -d --no-deps backend web
ARRANCO=no
for i in $(seq 1 30); do
  LOG=$($C logs --since "$INICIO" backend 2>&1)
  if echo "$LOG" | grep -q "Started BackendApplication"; then ARRANCO=si; break; fi
  if echo "$LOG" | grep -qE "APPLICATION FAILED|FlywayException|Migration .* failed"; then break; fi
  sleep 10
done

# 4. Flyway: debe aplicar V37 y V38 y quedar en la version 38, sin errores.
echo "=== Flyway"
$C logs --since "$INICIO" backend 2>&1 \
  | grep -iE "flyway|Migrating schema|Successfully applied|now at version|up to date|validated" | cut -c1-220 || true
echo "=== Errores (vacio = ninguno)"
$C logs --since "$INICIO" backend 2>&1 | grep -E " ERROR |APPLICATION FAILED|FlywayException|Exception" | cut -c1-220 || true
$C logs --since "$INICIO" backend 2>&1 | grep -q 'version "37' && echo "V37: aplicada" || echo "V37: NO aparece en el log"
$C logs --since "$INICIO" backend 2>&1 | grep -q 'version "38' && echo "V38: aplicada" || echo "V38: NO aparece en el log"
echo "Backend arranco: $ARRANCO"
echo "=== flyway_schema_history (lo que quedo en la base; success = t)"
$C exec -T backup psql -X -A -F ' | ' -c "SELECT version, description, success, installed_on FROM flyway_schema_history
  WHERE version IN ('36', '37', '38') ORDER BY installed_rank" </dev/null

# 5. Estado de los contenedores y una comprobacion contra el dominio.
echo "=== Contenedores"
$C ps --format '{{.Service}} {{.Status}}'
sleep 5
curl -s -o /dev/null -w "HTTPS %{http_code}\n" https://compras.cafeoccidente.co/
curl -s -o /dev/null -w "/api/me sin sesion %{http_code} (esperado 401)\n" https://compras.cafeoccidente.co/api/me
[ "$ARRANCO" = si ] || { echo "El backend no arranco: revisar el log y, si hace falta, restaurar el respaldo de hoy" >&2; exit 1; }
