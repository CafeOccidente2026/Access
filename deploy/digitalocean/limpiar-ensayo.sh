#!/bin/sh
# Limpieza del ensayo (8-dic), antes de la carga definitiva. Deja la base como el respaldo de ANTES del ensayo y le
# vuelve a poner lo que se hizo a mano desde entonces: agencias (con prefijo_punto y activa), codigos contables de las
# agencias y cuentas del contabilizado (V41), usuarios, permisos, agencias permitidas, el historial de usuarios,
# permisos, agencias y parametros contables, y los cupos NESS con sus cargas. Todo con su mismo id.
# Desde deploy/digitalocean/, en el servidor:
#   ./limpiar-ensayo.sh <respaldo de antes.dump> [tabla:id ...]
#     tabla:id   filas de prueba que se borran al final, por id exacto (ej. usuarios_agencias:102 usuarios:33250)
#   ./limpiar-ensayo.sh --solo-reponer [tabla:id ...]
#     si el paso 5 fallo: la base ya esta restaurada y lo guardado sigue en el esquema "conservar"
#
# Pasos: 1. respaldo a Spaces del estado actual; 2. guarda lo que se conserva en el esquema "conservar" de la misma
# base (no sale a ningun archivo: lleva las claves cifradas de los usuarios); 3. restaura el respaldo de antes
# (restaurar.sh: una sola transaccion); 4. arranca el backend y espera a Flyway (ultima version del codigo);
# 5. repone lo guardado, borra las filas de prueba, setval, comprueba y borra "conservar", en una sola transaccion.
#
# Para probarlo en local (contra un PostgreSQL desechable) se cambian estos comandos por variables de entorno.
set -eu
cd "$(dirname "$0")"
C="docker compose -f docker-compose.prod.yml --env-file .env.prod"
PSQL="${PSQL:-$C exec -T backup psql -X -q -v ON_ERROR_STOP=1}"
RESPALDAR="${RESPALDAR:-$C exec -T backup respaldo.sh ahora}"
RESTAURAR="${RESTAURAR:-$C exec -T backup restaurar.sh}"
PARAR_BACKEND="${PARAR_BACKEND:-$C stop backend}"
ARRANCAR_BACKEND="${ARRANCAR_BACKEND:-$C start backend}"
LOG_BACKEND="${LOG_BACKEND:-$C logs backend --since}"
MIGRACIONES="${MIGRACIONES:-../../cafeoccidente-backend/src/main/resources/db/migration}"

# Se conservan completas, en este orden (las que dependen de otras, despues).
TABLAS="agencias codigos_contables_agencia cuentas_contabilizado usuarios permisos usuarios_agencias cupos_ness cargas_cupos_ness"
# Del historial solo se conservan estas entidades (lo demas era del ensayo).
HISTORIAL="'USUARIO', 'PERMISO', 'AGENCIA', 'PARAMETRO_CONTABLE'"

bd() { $PSQL "$@" </dev/null; }

# Filas de prueba "tabla:id": se validan antes de tocar nada y se borran en el paso 5, por id exacto.
validar_ids() {
  BORRAR=""
  IDS=" $* "
  for par in "$@"; do
    tabla="${par%%:*}"
    id="${par#*:}"
    case "$tabla" in
      usuarios|permisos|usuarios_agencias|cupos_ness|cargas_cupos_ness|historial_cambios) ;;
      *) echo "Tabla no permitida para borrar: $tabla" >&2; exit 1 ;;
    esac
    case "$id" in ''|*[!0-9]*) echo "Id no valido: $par" >&2; exit 1 ;; esac
    BORRAR="$BORRAR DELETE FROM $tabla WHERE id = $id;"
  done
}

reponer() {
  echo "=== 5. Reponer lo guardado (una sola transaccion)"
  if [ "$(bd -A -t -c "SELECT count(*) FROM pg_namespace WHERE nspname = 'conservar'")" = "0" ]; then
    echo "No existe el esquema conservar: no hay nada guardado que reponer." >&2
    return 1
  fi
  $PSQL -1 <<SQL
-- La llave de cada tabla es id, salvo codigos_contables_agencia (una fila por agencia: agencia_id).
CREATE FUNCTION pg_temp.llave(t text) RETURNS text LANGUAGE sql AS
  \$\$ SELECT CASE t WHEN 'codigos_contables_agencia' THEN 'agencia_id' ELSE 'id' END \$\$;
CREATE FUNCTION pg_temp.reponer(t text) RETURNS void LANGUAGE plpgsql AS \$\$
DECLARE cols text; k text := pg_temp.llave(t);
BEGIN
  SELECT string_agg(format('%I = EXCLUDED.%I', column_name, column_name), ', ') INTO cols
  FROM information_schema.columns WHERE table_schema = 'public' AND table_name = t AND column_name <> k;
  EXECUTE format('INSERT INTO public.%I SELECT * FROM conservar.%I ON CONFLICT (%I) DO UPDATE SET %s', t, t, k, cols);
END \$\$;
CREATE FUNCTION pg_temp.sobrantes(t text) RETURNS void LANGUAGE plpgsql AS \$\$
DECLARE ids bigint[]; k text := pg_temp.llave(t);
BEGIN
  EXECUTE format('SELECT array_agg(%I ORDER BY %I) FROM public.%I WHERE %I NOT IN (SELECT %I FROM conservar.%I)',
                 k, k, t, k, k, t) INTO ids;
  IF ids IS NOT NULL THEN
    RAISE NOTICE '% del respaldo que no estaban el dia de la limpieza (se borran por %): %', t, k, ids;
    EXECUTE format('DELETE FROM public.%I WHERE %I = ANY (\$1)', t, k) USING ids;
  END IF;
END \$\$;

-- Un usuario o agencia del respaldo que no esta en lo guardado no se puede borrar (tiene datos): se detiene.
DO \$\$ BEGIN
  IF EXISTS (SELECT 1 FROM usuarios WHERE id NOT IN (SELECT id FROM conservar.usuarios))
     OR EXISTS (SELECT 1 FROM agencias WHERE id NOT IN (SELECT id FROM conservar.agencias)) THEN
    RAISE EXCEPTION 'El respaldo tiene usuarios o agencias que no estan en lo guardado: no se cambio nada';
  END IF;
END \$\$;

DO \$\$ BEGIN
  PERFORM pg_temp.reponer('agencias');
  -- La V41 siembra los codigos y las cuentas: se dejan exactamente como estaban el dia de la limpieza.
  PERFORM pg_temp.sobrantes('codigos_contables_agencia');
  PERFORM pg_temp.reponer('codigos_contables_agencia');
  PERFORM pg_temp.sobrantes('cuentas_contabilizado');
  PERFORM pg_temp.reponer('cuentas_contabilizado');
  PERFORM pg_temp.reponer('usuarios');
  -- La V38 crea una agencia permitida por usuario: las del respaldo que no esten guardadas se borran antes de reponer.
  PERFORM pg_temp.sobrantes('cargas_cupos_ness');
  PERFORM pg_temp.sobrantes('cupos_ness');
  PERFORM pg_temp.sobrantes('usuarios_agencias');
  PERFORM pg_temp.sobrantes('permisos');
  PERFORM pg_temp.reponer('permisos');
  PERFORM pg_temp.reponer('usuarios_agencias');
  PERFORM pg_temp.reponer('cupos_ness');
  PERFORM pg_temp.reponer('cargas_cupos_ness');
END \$\$;
INSERT INTO historial_cambios SELECT * FROM conservar.historial_cambios ON CONFLICT (id) DO NOTHING;

-- Filas de prueba, por id exacto.
$BORRAR

DO \$\$ DECLARE t text; BEGIN
  FOREACH t IN ARRAY ARRAY['agencias', 'cuentas_contabilizado', 'usuarios', 'permisos', 'usuarios_agencias',
                           'cupos_ness', 'cargas_cupos_ness', 'historial_cambios'] LOOP
    EXECUTE format('SELECT setval(pg_get_serial_sequence(%L, ''id''), (SELECT COALESCE(max(id), 1) FROM %I))', t, t);
  END LOOP;
END \$\$;

DO \$\$ DECLARE n bigint; t text; BEGIN
  SELECT (SELECT count(*) FROM compras_cafe_seco) + (SELECT count(*) FROM compras_pasilla)
       + (SELECT count(*) FROM compras_cafe_verde) INTO n;
  IF n <> 0 THEN RAISE EXCEPTION 'La base quedo con % compras: no se cambio nada', n; END IF;
  FOREACH t IN ARRAY string_to_array('$TABLAS', ' ') LOOP
    EXECUTE format('SELECT count(*) FROM (SELECT * FROM conservar.%I EXCEPT SELECT * FROM public.%I) x', t, t) INTO n;
    -- Las filas de prueba borradas a proposito no cuentan como diferencia.
    IF n > (SELECT count(*) FROM regexp_matches('$IDS', ' ' || t || ':[0-9]+', 'g')) THEN
      RAISE EXCEPTION '%: % filas guardadas no quedaron iguales: no se cambio nada', t, n;
    END IF;
  END LOOP;
END \$\$;

SET LOCAL client_min_messages = warning;
DROP SCHEMA conservar CASCADE;
SQL
}

resumen() {
  echo "=== Resultado"
  bd -A -F ' | ' -c "SELECT 'Flyway', max(version::int)::text FROM flyway_schema_history WHERE success AND version IS NOT NULL
    UNION ALL SELECT 'compras', ((SELECT count(*) FROM compras_cafe_seco) + (SELECT count(*) FROM compras_pasilla)
      + (SELECT count(*) FROM compras_cafe_verde))::text
    UNION ALL SELECT 'agencias', count(*)::text FROM agencias UNION ALL SELECT 'usuarios', count(*)::text FROM usuarios
    UNION ALL SELECT 'agencias activas', count(*)::text FROM agencias WHERE activa
    UNION ALL SELECT 'agencias con prefijo_punto', count(*)::text FROM agencias WHERE prefijo_punto IS NOT NULL
    UNION ALL SELECT 'codigos_contables_agencia', count(*)::text FROM codigos_contables_agencia
    UNION ALL SELECT 'cuentas_contabilizado', count(*)::text FROM cuentas_contabilizado
    UNION ALL SELECT 'permisos', count(*)::text FROM permisos
    UNION ALL SELECT 'usuarios_agencias', count(*)::text FROM usuarios_agencias
    UNION ALL SELECT 'cupos_ness', count(*)::text FROM cupos_ness
    UNION ALL SELECT 'cargas_cupos_ness', count(*)::text FROM cargas_cupos_ness
    UNION ALL SELECT 'esquema conservar', count(*)::text FROM pg_namespace WHERE nspname = 'conservar'"
}

if [ "${1:-}" = "--solo-reponer" ]; then
  shift
  validar_ids "$@"
  reponer
  resumen
  exit 0
fi

ANTES="${1:?Uso: ./limpiar-ensayo.sh <respaldo de antes.dump> [tabla:id ...]}"
shift
validar_ids "$@"
case "$ANTES" in cafeoccidente_[0-9]*_[0-9]*.dump) ;; *) echo "Nombre de respaldo no valido: $ANTES" >&2; exit 1 ;; esac
printf 'Se borra TODO lo del ensayo y la base vuelve a %s (se conservan usuarios, agencias, codigos contables, cuentas y NESS).\n' "$ANTES"
printf 'Escriba LIMPIAR para seguir: '
read -r respuesta
[ "$respuesta" = "LIMPIAR" ] || { echo "Cancelado: no se hizo nada."; exit 1; }

echo "=== 1. Respaldo del estado actual"
$RESPALDAR </dev/null || { echo "El respaldo fallo: no se hizo nada." >&2; exit 1; }

echo "=== 2. Guardar lo que se conserva (esquema conservar)"
if [ "$(bd -A -t -c "SELECT count(*) FROM pg_namespace WHERE nspname = 'conservar'")" != "0" ]; then
  echo "Ya existe el esquema conservar (una limpieza anterior no termino): use --solo-reponer o reviselo." >&2
  exit 1
fi
{
  echo "BEGIN; CREATE SCHEMA conservar;"
  for t in $TABLAS; do echo "CREATE TABLE conservar.$t AS SELECT * FROM public.$t;"; done
  echo "CREATE TABLE conservar.historial_cambios AS SELECT * FROM public.historial_cambios WHERE entidad IN ($HISTORIAL);"
  echo "COMMIT;"
} | $PSQL
bd -A -F ' | ' -c "SELECT 'guardadas', (SELECT count(*) FROM conservar.usuarios) AS usuarios,
  (SELECT count(*) FROM conservar.permisos) AS permisos, (SELECT count(*) FROM conservar.usuarios_agencias) AS permitidas,
  (SELECT count(*) FROM conservar.agencias) AS agencias, (SELECT count(*) FROM conservar.cupos_ness) AS ness,
  (SELECT count(*) FROM conservar.cargas_cupos_ness) AS cargas, (SELECT count(*) FROM conservar.historial_cambios) AS historial,
  (SELECT count(*) FROM conservar.codigos_contables_agencia) AS codigos, (SELECT count(*) FROM conservar.cuentas_contabilizado) AS cuentas"

echo "=== 3. Restaurar $ANTES"
$PARAR_BACKEND
if ! $RESTAURAR "$ANTES" </dev/null; then
  # La restauracion es una sola transaccion: la base quedo como estaba y lo guardado sobra.
  bd -c "SET client_min_messages = warning" -c "DROP SCHEMA conservar CASCADE"
  $ARRANCAR_BACKEND
  echo "La restauracion fallo: la base quedo como estaba." >&2
  exit 1
fi

echo "=== 4. Backend y Flyway"
INICIO=$(date -u +%Y-%m-%dT%H:%M:%SZ)
$ARRANCAR_BACKEND
ESPERADA=$(ls "$MIGRACIONES" | sed -n 's/^V\([0-9]*\)__.*/\1/p' | sort -n | tail -1)
ARRANCO=no
for i in $(seq 1 30); do
  if $LOG_BACKEND "$INICIO" 2>&1 | grep -q "Started BackendApplication"; then ARRANCO=si; break; fi
  sleep 10
done
VERSION=$(bd -A -t -c "SELECT max(version::int) FROM flyway_schema_history WHERE success AND version IS NOT NULL")
echo "Backend arranco: $ARRANCO. Flyway V$VERSION (codigo V$ESPERADA)."
if [ "$ARRANCO" != si ] || [ "$VERSION" != "$ESPERADA" ]; then
  echo "Me detengo: lo guardado sigue en el esquema conservar. Corrija y corra ./limpiar-ensayo.sh --solo-reponer." >&2
  exit 1
fi

reponer || {
  echo "Reponer fallo y no cambio nada: lo guardado sigue en conservar. Corrija y corra --solo-reponer." >&2
  exit 1
}
resumen
