# Despliegue en DigitalOcean

Producción con un **Droplet** (Ubuntu) que corre la web (Caddy, con HTTPS) y el backend en Docker, y la base en
**DigitalOcean Managed PostgreSQL**, los dos en la **misma región** y la misma red privada (VPC); los respaldos van a
Spaces en **otra región**. Recomendado: **NYC3** y Spaces en **ATL1** (sección 0). Los archivos están en
`deploy/digitalocean/`. El día del arranque solo se carga Access con `scripts/carga_definitiva.py` (sección 9).

> Nada de esta guía lleva claves ni datos reales. Las claves viven en `deploy/digitalocean/.env.prod` en el Droplet
> (git lo ignora) y en un gestor de contraseñas. No se mandan por chat ni por correo.

## 0. Región

La región se elige al crear la base, el Droplet y el bucket. En el código no está fija: sale del host de la base
(`DB_HOST`) y del endpoint de Spaces (`SPACES_ENDPOINT`). `REGION` en `.env.prod` solo deja anotada la que se eligió.

Medido desde el PC de trabajo (Colombia) el 30-nov-2026: 20 `ping` y 15 peticiones HTTPS por región, contra
el endpoint oficial de Spaces de cada centro de datos (`<región>.digitaloceanspaces.com`). Los antiguos
`speedtest-<región>.digitalocean.com` ya no existen.

| Región | Ping (mediana) | HTTPS total (mediana) | PostgreSQL administrado | Spaces |
|---|---|---|---|---|
| NYC3 (Nueva York) | 92 ms | 325 ms | Sí | Sí |
| ATL1 (Atlanta) | 103 ms | 414 ms | Parcial (solo CPU Premium) | Sí |
| TOR1 (Toronto) | 121 ms | 537 ms | Sí | Sí |
| NYC1 (Nueva York) | sin endpoint para medir | — | Sí | No |

- **Droplet y base:** **NYC3**. Es la más cercana, tiene todos los planes de PostgreSQL y Droplet, y además Spaces.
  NYC1 tiene PostgreSQL pero no Spaces.
- **Spaces:** **ATL1**. Es otra región (un problema en Nueva York no se lleva las dos copias) y es la siguiente más
  cercana, así restaurar es rápido. La alternativa es TOR1.
- Para cambiar de región basta crear la base, el Droplet y el bucket allá y poner sus valores en `.env.prod`.

Disponibilidad por región: https://docs.digitalocean.com/platform/regional-availability/

## 1. Lo que se necesita

- Cuenta de DigitalOcean con un proyecto («CaféOccidente»).
- **Forma de pago:** DigitalOcean **no acepta tarjetas prepago** (ni virtuales ni Electron). Hay que usar:
  - una tarjeta de crédito o débito tradicional (Visa, Mastercard, Amex…); o
  - **PayPal**, que al vincularlo pide un pequeño **prepago** para verificar la cuenta. Una tarjeta prepago solo sirve
    si se agrega a PayPal y PayPal la acepta. Los pagos por PayPal pueden quedar pendientes hasta 72 horas.
  - Referencia: https://docs.digitalocean.com/support/why-was-my-card-declined/
- **Alerta de gasto, antes de crear la base y el Droplet:** **Billing → Spend alerts → Create alert**, por
  **60 USD** sobre el gasto total de la cuenta, con el correo de quien paga. Es solo un aviso por correo y **no corta
  el servicio** ni pone un tope: si llega, se revisa qué está gastando. Referencia:
  https://docs.digitalocean.com/platform/billing/spend-alerts/
- Un dominio y acceso a su DNS (ej. `compras.cafeoccidente.co`).
- En el PC de la carga: Docker Desktop, Python 3 con `scripts/requirements.txt`, el driver ODBC de Access y Git.
- Una llave SSH: `ssh-keygen -t ed25519 -C "cafeoccidente-produccion"`. La llave privada no sale del PC.

## 2. La base: Managed PostgreSQL

1. **Databases → Create Database Cluster**:
   - Motor **PostgreSQL 18**, la misma versión que usamos (contenedor `postgres:18`, CI y `deploy/`).
   - Región: la elegida en la sección 0 (recomendada **NYC3**). El Droplet va en la misma.
   - Red: la **VPC** de esa región.
   - Plan: para empezar, 1 vCPU / 2 GiB (47 conexiones).
   - Nombre: `cafeoccidente-db`.
2. Cuando esté lista, en **Connection details**:
   - Anotar el **host privado** (pestaña *VPC network*, empieza por `private-`), el **host público**, el puerto
     **25060** y el usuario `doadmin`.
   - Descargar el certificado: **Download CA certificate** → `ca-certificate.crt`.
3. **Settings → Trusted sources**:
   - Al principio, solo el **Droplet** (se agrega cuando exista, sección 4). Con fuentes de confianza la base no
     acepta a nadie más, ni siquiera con la clave.
   - El día de la carga, **temporalmente**, la IP pública del PC (sección 9). Se quita al terminar.
4. La base exige SSL. El backend y los respaldos usan `sslmode=verify-full` con ese certificado: cifran y además
   comprueban que hablan con la base de DigitalOcean.
5. **Respaldos del clúster**: DigitalOcean guarda sus propios respaldos diarios con recuperación a un momento dado
   (7 días). Aparte está el respaldo diario a Spaces (sección 3 y 7), que guarda 30 días fuera del clúster.

## 3. Spaces para los respaldos

1. **Spaces Object Storage → Create Bucket**:
   - Nombre: `cafeoccidente-respaldos`.
   - Región: **otra** distinta de la base (recomendada **ATL1**; sección 0). Así un problema regional no se lleva las
     dos copias. El endpoint queda en `SPACES_ENDPOINT` (`https://atl1.digitaloceanspaces.com`).
   - **Sin CDN** y con el listado restringido (privado).
2. **Access Keys → Create Access Key**:
   - Tipo *Limited access*, solo ese bucket, con lectura, escritura y borrado.
   - Anotar la *Access Key* y el *Secret*. El secreto se muestra una sola vez.
3. Los respaldos tienen datos reales: el bucket nunca se hace público.

## 4. El Droplet

1. **Create → Droplets**:
   - Ubuntu 24.04 LTS, la **misma región** de la base (sección 0) y la **misma VPC**.
   - Plan: 2 vCPU / 4 GiB (el build de Angular y de Maven necesita memoria).
   - Autenticación: **SSH key** (la del paso 1), nunca contraseña.
   - Activar *Monitoring*. Nombre: `cafeoccidente-web`.
2. Volver a la base → **Trusted sources** → agregar el Droplet `cafeoccidente-web`.

## 5. Firewall

**Networking → Firewalls → Create Firewall** (`cafeoccidente-web-fw`), aplicado al Droplet.

| Entrada | Puerto | Origen |
|---|---|---|
| HTTP | 80 | Todos (Caddy lo usa para el certificado y redirige a HTTPS) |
| HTTPS | 443 | Todos |
| SSH | 22 | **Solo la IP de la oficina o del PC de administración** |

- Salida: todo (Docker, Let's Encrypt, la base, Spaces).
- La base no necesita reglas aquí: la protegen sus *trusted sources* (solo el Droplet y, el día de la carga, la IP del PC).

En el Droplet, SSH solo con llave y con un usuario propio:

```bash
ssh root@IP_DEL_DROPLET
adduser despliegue && usermod -aG sudo despliegue
mkdir -p /home/despliegue/.ssh && cp ~/.ssh/authorized_keys /home/despliegue/.ssh/
chown -R despliegue:despliegue /home/despliegue/.ssh && chmod 700 /home/despliegue/.ssh
# En /etc/ssh/sshd_config: PasswordAuthentication no y PermitRootLogin no. Luego:
systemctl restart ssh
apt update && apt upgrade -y && apt install -y unattended-upgrades && dpkg-reconfigure -plow unattended-upgrades
```

Antes de cerrar la sesión de root, comprobar en otra terminal que `ssh despliegue@IP_DEL_DROPLET` entra.

## 6. Docker y el despliegue de `main`

```bash
# Docker oficial (https://docs.docker.com/engine/install/ubuntu/)
curl -fsSL https://get.docker.com | sh
sudo usermod -aG docker despliegue   # salir y volver a entrar

git clone https://github.com/CafeOccidente2026/Access.git cafeoccidente && cd cafeoccidente
git switch main
cd deploy/digitalocean
cp .env.prod.example .env.prod && chmod 600 .env.prod
nano .env.prod                                     # llenar todo; claves nuevas: openssl rand -base64 33
mkdir -p certs && nano certs/ca-certificate.crt   # pegar el certificado de la base (paso 2)
```

1. **DNS**: registro `A` del `DOMINIO` → IP pública del Droplet. Esperar a que resuelva
   (`dig +short compras.ejemplo.com`).
2. **Usuarios de la base** (una sola vez; pide la clave de `doadmin`, que no queda guardada):

   ```bash
   ./crear-usuarios-bd.sh
   ```

   Crea la base `DB_NAME` y dos usuarios, ninguno superusuario:
   - `FLYWAY_USER`: dueño de la base y del esquema.
   - `DB_USER`: la app, con solo filas.

   Se puede correr dos veces sin cambiar nada ni las claves.
3. **Arrancar**:

   ```bash
   docker compose -f docker-compose.prod.yml --env-file .env.prod up -d --build
   ```

## 7. Verificar

```bash
C="docker compose -f docker-compose.prod.yml --env-file .env.prod"
$C ps                                  # backend, web y backup arriba
$C logs backend | grep -E "now at version|up to date|Started BackendApplication|ERROR"
```

Lo que debe aparecer:
- **Flyway:** `Successfully applied 36 migrations ... now at version v36` (o `Current version ... 36` si ya estaba).
- **Arranque:** `Started BackendApplication`, sin líneas `ERROR`.
- **HTTPS:** `curl -sI https://DOMINIO/` responde `200` con las cabeceras `Strict-Transport-Security`,
  `Content-Security-Policy` y `X-Frame-Options: DENY`.
- **Redirección:** `curl -sI http://DOMINIO/` responde `308` hacia `https://`.
- **API sin sesión:** `curl -s -o /dev/null -w "%{http_code}" https://DOMINIO/api/me` responde `401`.
- **Respaldo:** `$C exec backup respaldo.sh ahora` termina con `Respaldo listo: spaces:...`. Se ve en el bucket.

## 8. El Administrador

- El backend crea el usuario `ADMIN_USERNAME` con `ADMIN_PASSWORD` en su primer arranque (solo si no existe).
- Entrar a `https://DOMINIO` con ese usuario y **cambiar la clave** en Gestión de usuarios.
- Después se crean los usuarios de los puntos desde la web.
- `ADMIN_PASSWORD` solo se usa si el usuario no existe. Después del primer arranque se puede dejar en blanco en el
  `.env.prod`.

## 9. Día de la carga definitiva (desde el PC)

1. `correcciones.csv` **sin nada PENDIENTE**: la carga no empieza si hay alguna, y las lista.
2. Los `.accdb` de todos los puntos en **una carpeta**, con el nombre del punto y el año (`ElTambo2026.accdb`). Así
   los reconoce `correcciones.csv` («ElTambo» = «El Tambo»).
3. Base → **Trusted sources** → agregar la **IP pública del PC** (`curl ifconfig.me`).
4. En el PC, desde la raíz del repositorio en `main`, en PowerShell. Las claves que falten (`PGPASSWORD` del
   `FLYWAY_USER` y `ADMIN_PASSWORD`) se piden por teclado y no se guardan:

   ```powershell
   $env:PGHOST = "cafeoccidente-db-do-user-...db.ondigitalocean.com"   # host PUBLICO: el PC no esta en la VPC
   $env:PGPORT = "25060"
   $env:PGUSER = "cafeoccidente_migrador"                               # FLYWAY_USER
   $env:PGSSLMODE = "verify-full"
   $env:PGSSLROOTCERT = "C:\ruta\ca-certificate.crt"
   $env:ADMIN_USERNAME = "admin"
   python scripts/carga_definitiva.py --accdb "C:\ruta\accdb" --trabajo "C:\ruta\carga-definitiva" `
       --correcciones "C:\ruta\correcciones.csv" --base cafeoccidente --api "https://DOMINIO/api"
   ```

   **Lo que hace la carga:**
   - Comprueba la base: Flyway en la última versión, que exista el Administrador y que no haya compras.
   - Saca un **respaldo antes** y comprueba que se puede leer.
   - Por cada `.accdb`:
     1. Lo exporta y compara el `.accdb` contra el CSV.
     2. Carga el punto con `--definitiva` y `correcciones.csv`.
     3. Carga las remesas, ajusta el contador de remisión y el prefijo del anuncio.
     4. Compara el punto contra su `.accdb`: filas, saldos por fondo y consecutivos.
   - **Si un paso falla, se detiene** y dice el punto, el paso y su log. Lo cargado de los puntos anteriores queda.
     Se corrige y se sigue con `--puntos` desde ese punto.
   - Al final saca el respaldo de después y escribe `informe_carga_definitiva_*.md`, con cada punto y el tiempo total.
   - La carpeta `--trabajo` tiene datos reales (CSV, logs, respaldos). Debe estar **fuera del repositorio**; el
     script no acepta una dentro.
5. Revisar el informe:
   - Las diferencias conocidas están explicadas en `scripts/comparar_punto.py`: Q33, las filas de Caja y Suministros,
     y lo que decide `correcciones.csv`.
   - Si algo más no cuadra, se revisa antes de abrir el sistema.
6. **Quitar la IP del PC** de las *trusted sources* de la base.

## 10. Actualizar después

```bash
cd ~/cafeoccidente && git switch main && git pull
cd deploy/digitalocean
C="docker compose -f docker-compose.prod.yml --env-file .env.prod"
$C exec backup respaldo.sh ahora            # respaldo antes, a Spaces
$C up -d --build
$C logs backend | grep -E "now at version|up to date|Started BackendApplication|ERROR"
```

- Si el PR trae migraciones, Flyway las aplica al arrancar. Ver la sección «Al desplegar» del PR de `develop` a `main`.
- Los navegadores toman la versión nueva solos (README, sección 4).

## 11. Restaurar un respaldo de Spaces

```bash
./restaurar-spaces.sh                                   # lista los respaldos
./restaurar-spaces.sh cafeoccidente_AAAAMMDD_HHMM.dump   # pide escribir SI
```

- Detiene el backend y restaura en **una sola transacción**: si algo falla, la base queda como estaba.
- Luego vuelve a arrancar el backend. Al arrancar, Flyway (`afterMigrate.sql`) vuelve a quitarle a la app los
  permisos de cambiar `anulaciones` y el historial de Flyway (`pg_restore` los devuelve por los privilegios por defecto).
- Para volver a un momento exacto de los últimos 7 días está también la restauración del propio clúster
  (*Backups → Restore*). Crea un clúster nuevo; luego se cambia `DB_HOST` en `.env.prod`.
