-- DigitalOcean Managed PostgreSQL (30-nov): crea la base y sus dos usuarios, separados como hoy (S2).
--   * migrador (FLYWAY_USER): dueno de la base y del esquema; solo lo usan Flyway y los respaldos.
--   * app (DB_USER): lee y escribe filas; sin DDL, sin crear bases ni roles.
-- En la base administrada nadie es superusuario: se corre como "doadmin" (CREATEDB y CREATEROLE), conectado a
-- "defaultdb". Lo llama crear-usuarios-bd.sh. Idempotente: correrlo dos veces no cambia nada ni las claves.
--   CLAVE_MIGRADOR=... CLAVE_APP=... psql "sslmode=verify-full ..." -v ON_ERROR_STOP=1 -v base=NOMBRE \
--        -v migrador=NOMBRE -v app=NOMBRE -f roles-bd-administrada.sql
-- Las claves llegan por variables de entorno (\getenv), no en la linea de comandos: no quedan a la vista en ps.
\getenv clave_migrador CLAVE_MIGRADOR
\getenv clave_app CLAVE_APP

SELECT format('CREATE ROLE %I LOGIN PASSWORD %L', :'migrador', :'clave_migrador')
WHERE NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = :'migrador') \gexec
-- NOINHERIT: aunque algun dia se le conceda otro rol, la app no hereda sus permisos sin SET ROLE.
SELECT format('CREATE ROLE %I LOGIN NOINHERIT PASSWORD %L', :'app', :'clave_app')
WHERE NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = :'app') \gexec

-- doadmin necesita poder actuar como el migrador para crearle la base (PostgreSQL 16+: SET sin heredar).
SELECT format('GRANT %I TO CURRENT_USER WITH INHERIT FALSE, SET TRUE', :'migrador') \gexec

-- La base, del migrador. En PostgreSQL 15+ el esquema public es del dueno de la base (pg_database_owner).
SELECT format('CREATE DATABASE %I OWNER %I', :'base', :'migrador')
WHERE NOT EXISTS (SELECT 1 FROM pg_database WHERE datname = :'base') \gexec
-- Los permisos de la base los da su dueno: doadmin no es superusuario y, como el mismo, PostgreSQL solo avisa
-- ("no privileges could be revoked") y no cambia nada; PUBLIC seguiria con CONNECT y TEMP.
-- SESSION_USER (doadmin) tambien conecta: SET ROLE no sirve para entrar y sin CONNECT no se llega al \connect.
SET ROLE :"migrador";
SELECT format('REVOKE ALL ON DATABASE %I FROM PUBLIC', :'base') \gexec
SELECT format('GRANT CONNECT ON DATABASE %I TO %I, %I, SESSION_USER', :'base', :'migrador', :'app') \gexec
RESET ROLE;

\connect :base
-- Si PUBLIC todavia puede conectarse, el REVOKE no se aplico: se detiene con error en vez de seguir con un aviso.
DO $$
BEGIN
    IF has_database_privilege('public', current_database(), 'CONNECT') THEN
        RAISE EXCEPTION 'PUBLIC todavia puede conectarse a %: el REVOKE no se aplico', current_database();
    END IF;
END $$;
SET ROLE :"migrador";
-- Nadie mas crea objetos en el esquema; la app solo lo usa.
REVOKE ALL ON SCHEMA public FROM PUBLIC;
GRANT USAGE ON SCHEMA public TO :"app";
-- La app: filas de las tablas y secuencias que cree Flyway (todas son del migrador).
ALTER DEFAULT PRIVILEGES FOR ROLE :"migrador" IN SCHEMA public GRANT SELECT, INSERT, UPDATE, DELETE ON TABLES TO :"app";
ALTER DEFAULT PRIVILEGES FOR ROLE :"migrador" IN SCHEMA public GRANT USAGE, SELECT, UPDATE ON SEQUENCES TO :"app";
RESET ROLE;

SELECT r.rolname AS usuario, r.rolsuper AS superusuario, r.rolcreaterole AS crea_roles, r.rolcreatedb AS crea_bases,
       pg_get_userbyid(d.datdba) = r.rolname AS dueno_de_la_base
FROM pg_roles r CROSS JOIN pg_database d
WHERE d.datname = current_database() AND r.rolname IN (:'migrador', :'app') ORDER BY 1;
