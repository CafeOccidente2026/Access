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
   - Plan: 1 GiB (22 conexiones) o 2 GiB (47). Producción arrancó el 1-dic-2026 con **1 GiB** y
     `DB_POOL_MAX=10`, que deja margen para Flyway, los respaldos y la carga desde el PC.
   - Nombre: `cafeoccidente-db`.
2. Cuando esté lista, en **Connection details**:
   - Anotar el **host privado** (pestaña *VPC network*, empieza por `private-`), el **host público**, el puerto
     **25060** y el usuario `doadmin`.
   - Descargar el certificado: **Download CA certificate** → `ca-certificate.crt`.
3. **Settings → Trusted sources**:
   - Al principio, solo el **Droplet** (se agrega cuando exista, sección 4). Con fuentes de confianza la base no
     acepta a nadie más, ni siquiera con la clave.
   - El día de la carga, **temporalmente**, la IP pública del PC (sección 9). Se quita al terminar.
4. La base exige SSL. El panel muestra `sslmode=require`, pero el backend y los respaldos usan `sslmode=verify-full`
   con ese certificado: cifran y además comprueban que hablan con la base de DigitalOcean y con ese host.
5. **Respaldos del clúster**: DigitalOcean guarda sus propios respaldos diarios con recuperación a un momento dado
   (7 días). Aparte está el respaldo diario a Spaces (sección 3 y 7), que guarda 30 días fuera del clúster.

## 3. Spaces para los respaldos

1. **Spaces Object Storage → Create Bucket**:
   - Nombre en producción: **`cafeoccidente-compras-respaldos`** (va en `SPACES_BUCKET`).
   - Región: **otra** distinta de la base (recomendada **ATL1**; sección 0). Así un problema regional no se lleva las
     dos copias. El endpoint queda en `SPACES_ENDPOINT` (`https://atl1.digitaloceanspaces.com`).
   - **Sin CDN** y con el listado restringido (privado).
2. **Access Keys → Create Access Key**:
   - Tipo *Limited access*, solo ese bucket, con **Read/Write/Delete** (el borrado quita los de más de 30 días).
   - Anotar la *Access Key* y el *Secret* en el gestor de contraseñas. El secreto se muestra una sola vez.
   - Con una llave limitada a un bucket, rclone **no puede comprobar ni crear el bucket** antes de subir y Spaces
     responde `403 AccessDenied` aunque listar funcione. Por eso el compose lleva
     `RCLONE_CONFIG_SPACES_NO_CHECK_BUCKET: "true"` (el bucket ya existe). La cabecera ACL `private` no es la causa.
   - Si la llave se ve en una captura o un chat, se borra y se crea otra (sección 6, «Llaves de Spaces»).
3. Los respaldos tienen datos reales: el bucket nunca se hace público. Comprobación desde afuera, sin llave:
   `curl -s -o /dev/null -w "%{http_code}" https://BUCKET.atl1.digitaloceanspaces.com/` debe dar `403`.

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

> **La Web Console de DigitalOcean no sirve de respaldo.** Entra por SSH desde la red de DigitalOcean y el firewall
> solo deja SSH desde la IP de administración: no conecta. Si SSH queda mal configurado, la única salida es una
> sesión de root **ya abierta**. Por eso el orden de abajo.

### Huella del servidor y llave con frase

- La primera vez, anotar la huella del servidor en `known_hosts` desde el PC y comprobarla después en cada conexión:

  ```bash
  ssh-keyscan -t ed25519 IP_DEL_DROPLET > hostkey.txt && ssh-keygen -lf hostkey.txt
  cat hostkey.txt >> ~/.ssh/known_hosts
  ```

- Si la llave SSH tiene frase, se carga una vez en un agente de Git Bash con un socket fijo y vencimiento (el agente de
  Windows viene desactivado y activarlo pide administrador). La frase la escribe solo quien administra:

  ```bash
  ssh-agent -a /tmp/cafe-agent.sock -t 4h
  SSH_AUTH_SOCK=/tmp/cafe-agent.sock ssh-add -t 4h ~/.ssh/cafeoccidente_do
  ```

### Orden seguro para cerrar root

1. **Como root:** actualizar Ubuntu, activar las actualizaciones de seguridad y crear `despliegue` con la misma llave.
   Todavía no se toca SSH.

   ```bash
   export DEBIAN_FRONTEND=noninteractive
   apt-get update && apt-get -y -o Dpkg::Options::=--force-confold upgrade
   apt-get install -y unattended-upgrades
   echo 'unattended-upgrades unattended-upgrades/enable_auto_updates boolean true' | debconf-set-selections
   dpkg-reconfigure -f noninteractive unattended-upgrades
   adduser --disabled-password --gecos '' despliegue && usermod -aG sudo despliegue
   install -d -m 700 -o despliegue -g despliegue /home/despliegue/.ssh
   install -m 600 -o despliegue -g despliegue /root/.ssh/authorized_keys /home/despliegue/.ssh/authorized_keys
   ```

   Si aparece `/var/run/reboot-required`, reiniciar ahora (root todavía entra).
2. **Clave de `sudo`** de `despliegue` (la escribe quien administra): `ssh -t root@IP passwd despliegue`.
3. **Comprobar en otra ventana** que `despliegue` entra y que `sudo` funciona:
   `ssh -t despliegue@IP 'whoami && sudo -v && echo SUDO-OK'`.
4. **Abrir una sesión de root y dejarla abierta.** Reiniciar SSH no corta las sesiones que ya existen.
5. **Cerrar root y contraseñas** con un archivo propio. En Ubuntu 24.04 `50-cloud-init.conf` puede volver a activar las
   contraseñas y en `sshd_config.d` gana la **primera** regla: por eso `00-`. Se valida antes de reiniciar:

   ```bash
   CONF=/etc/ssh/sshd_config.d/00-cafeoccidente.conf
   printf '%s\n' 'PermitRootLogin no' 'PasswordAuthentication no' 'KbdInteractiveAuthentication no' > "$CONF"
   if ! sshd -t; then rm -f "$CONF"; echo "Configuracion invalida: no reinicio"; exit 1; fi
   systemctl restart ssh
   sshd -T | grep -Ei '^(permitrootlogin|passwordauthentication|kbdinteractiveauthentication|pubkeyauthentication) '
   ```

6. **Comprobar desde el PC:** `ssh despliegue@IP whoami` entra; `ssh root@IP true` y un intento con contraseña dan
   `Permission denied (publickey)`. **Solo entonces** se cierra la sesión de root.
   Si `despliegue` no entra, desde la sesión de root: `rm /etc/ssh/sshd_config.d/00-cafeoccidente.conf && systemctl restart ssh`.

## 6. Docker y el despliegue de `main`

### Docker, desde el repositorio oficial (como root, antes de cerrarlo, o con `sudo`)

Se comprueba la huella de la llave GPG de Docker contra la oficial y se detiene si no coincide
(https://docs.docker.com/engine/install/ubuntu/):

```bash
OFICIAL=9DC858229FC7DD38854AE2D88D81803C0EBFCD88
LLAVE=/etc/apt/keyrings/docker.asc
install -m 0755 -d /etc/apt/keyrings
curl -fsSL https://download.docker.com/linux/ubuntu/gpg -o "$LLAVE" && chmod a+r "$LLAVE"
HUELLA=$(gpg --show-keys --with-colons "$LLAVE" | awk -F: '/^fpr/ {print $10; exit}')
[ "$HUELLA" = "$OFICIAL" ] || { echo "Huella distinta: me detengo"; rm -f "$LLAVE"; exit 1; }
echo "deb [arch=$(dpkg --print-architecture) signed-by=$LLAVE] https://download.docker.com/linux/ubuntu $(. /etc/os-release && echo "$VERSION_CODENAME") stable" \
  > /etc/apt/sources.list.d/docker.list
apt-get update
apt-get install -y docker-ce docker-ce-cli containerd.io docker-buildx-plugin docker-compose-plugin
usermod -aG docker despliegue
systemctl enable --now docker
```

### `main` con una deploy key de solo lectura (como `despliegue`)

1. En el servidor, una llave sin frase (el servidor hace `git pull` solo) y la huella de github.com comprobada contra la
   publicada por GitHub (`SHA256:+DiY3wvvV6TuJJhbpZisF/zLDA0zPMSvHdkr4UvCOqU`):

   ```bash
   ssh-keygen -q -t ed25519 -N '' -C 'cafeoccidente-web deploy (solo lectura)' -f ~/.ssh/github_cafeoccidente
   ssh-keyscan -t ed25519 github.com > /tmp/gh && ssh-keygen -lf /tmp/gh   # comparar con la oficial
   cat /tmp/gh >> ~/.ssh/known_hosts && rm /tmp/gh
   printf '%s\n' 'Host github.com' '  IdentityFile ~/.ssh/github_cafeoccidente' '  IdentitiesOnly yes' > ~/.ssh/config
   chmod 600 ~/.ssh/config && cat ~/.ssh/github_cafeoccidente.pub
   ```

2. GitHub → repositorio → **Settings → Deploy keys → Add deploy key** con la llave **pública**, **sin** marcar
   *Allow write access*. La privada no sale del servidor.
3. Clonar solo `main` y dejar el push apuntando a ninguna parte:

   ```bash
   git clone --branch main --single-branch git@github.com:CafeOccidente2026/Access.git ~/cafeoccidente
   cd ~/cafeoccidente && git remote set-url --push origin NO_SE_HACE_PUSH_DESDE_EL_SERVIDOR
   ```

### Certificado y `.env.prod`

1. Copiar el certificado desde el PC. En Git Bash, `scp` toma `C:` como si fuera un host: usar la ruta `/c/...`:

   ```bash
   ssh despliegue@IP 'install -d -m 700 ~/cafeoccidente/deploy/digitalocean/certs'
   scp /c/Users/USUARIO/Downloads/ca-certificate.crt despliegue@IP:cafeoccidente/deploy/digitalocean/certs/
   ```

   Comprobarlo contra la base real, sin clave (debe dar `Verify return code: 0 (ok)`):

   ```bash
   HOST=private-cafeoccidente-db-...db.ondigitalocean.com
   openssl s_client -starttls postgres -connect "$HOST:25060" -CAfile certs/ca-certificate.crt \
     -verify_hostname "$HOST" -verify_return_error </dev/null 2>/dev/null | grep 'Verify return code'
   ```

2. Crear `.env.prod` **en el servidor**, con las claves generadas allí y sin mostrarlas. Se usan claves hexadecimales
   (`openssl rand -hex 32`, 64 caracteres): no traen `/`, `+` ni `=`, que rompen `sed`, el `.env` o psql.

   ```bash
   cd ~/cafeoccidente/deploy/digitalocean
   [ -e .env.prod ] && { echo "Ya existe: no lo toco"; exit 1; }
   umask 077 && cp .env.prod.example .env.prod
   clave() { openssl rand -hex 32; }
   sed -i -e "s|^DOMINIO=.*|DOMINIO=compras.cafeoccidente.co|" \
          -e "s|^DB_HOST=.*|DB_HOST=private-...db.ondigitalocean.com|" \
          -e "s|^DB_POOL_MAX=.*|DB_POOL_MAX=10|" \
          -e "s|^FLYWAY_PASSWORD=.*|FLYWAY_PASSWORD=$(clave)|" -e "s|^DB_PASSWORD=.*|DB_PASSWORD=$(clave)|" \
          -e "s|^JWT_SECRET=.*|JWT_SECRET=$(clave)|" -e "s|^ADMIN_PASSWORD=.*|ADMIN_PASSWORD=$(clave)|" .env.prod
   grep -E '=cambiar$' .env.prod | cut -d= -f1        # solo deben quedar SPACES_KEY y SPACES_SECRET
   cd ~/cafeoccidente && git check-ignore -v deploy/digitalocean/.env.prod deploy/digitalocean/certs/ca-certificate.crt
   ```

   Si `git check-ignore` no muestra los dos archivos, **detenerse**: no están ignorados.

### Llaves de Spaces

Las escribe quien administra, en su terminal, sin que se vean. Un script pequeño en el servidor las pide con
`read -rs`, valida que no estén vacías ni traigan espacios, reemplaza solo `SPACES_KEY` y `SPACES_SECRET` (con `awk` y
`ENVIRON`, no en la línea de comandos), deja el archivo en `600` y muestra solo el largo de cada valor:

```bash
printf 'Access Key: '; read -rs KEY; echo; printf 'Secret: '; read -rs SECRET; echo
[ -n "$KEY" ] && [ -n "$SECRET" ] || { echo "Vacio: no cambio nada"; exit 1; }
umask 077; TMP=$(mktemp .env.prod.XXXXXX)
KEY="$KEY" SECRET="$SECRET" awk '/^SPACES_KEY=/ {print "SPACES_KEY=" ENVIRON["KEY"]; next}
  /^SPACES_SECRET=/ {print "SPACES_SECRET=" ENVIRON["SECRET"]; next} {print}' .env.prod > "$TMP" && mv "$TMP" .env.prod
```

Se corre con `ssh -t` (para que `read -rs` no muestre lo que se escribe). Después:
`$C up -d --force-recreate --no-deps backup` para que el contenedor lea la llave nueva.

### Base, DNS y arranque

1. **DNS**: registro `A` del `DOMINIO` → IP pública del Droplet. Esperar a que resuelva
   (`dig +short compras.ejemplo.com`).
2. **Usuarios de la base** (una sola vez; pide la clave de `doadmin`, que no queda guardada). Con `ssh -t`:

   ```bash
   ./crear-usuarios-bd.sh
   ```

   Crea la base `DB_NAME` y dos usuarios, ninguno superusuario:
   - `FLYWAY_USER`: dueño de la base y del esquema.
   - `DB_USER`: la app, con solo filas.

   Se puede correr dos veces sin cambiar nada ni las claves. Al final `\l DB_NAME` no debe tener la línea `=Tc/…`
   (`PUBLIC` sin acceso). Hasta el #159 el `REVOKE` corría como `doadmin`, que no es dueño, y PostgreSQL solo
   avisaba (`no privileges could be revoked`). Una base creada antes se corrige como su dueño, conectado con
   `FLYWAY_USER`:
   `REVOKE ALL ON DATABASE cafeoccidente FROM PUBLIC; GRANT CONNECT ON DATABASE cafeoccidente TO cafeoccidente_migrador, cafeoccidente_app, doadmin;`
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
- **Flyway:** `Successfully applied 36 migrations ... now at version v36` (o `Schema "public" is up to date` si ya
  estaba).
- **Arranque:** `Started BackendApplication`, sin líneas `ERROR`. Una línea `WARN ... InitializeUserDetailsManagerConfigurer`
  aparece en el filtro porque su texto dice «ERROR», pero es solo un aviso: el proyecto usa su propio
  `AuthenticationProvider` a propósito.
- **HTTPS:** `curl -sI https://DOMINIO/` responde `200` con las cabeceras `Strict-Transport-Security`,
  `Content-Security-Policy` y `X-Frame-Options: DENY`.
- **Redirección:** `curl -sI http://DOMINIO/` responde `308` hacia `https://`.
- **API sin sesión:** `curl -s -o /dev/null -w "%{http_code}" https://DOMINIO/api/me` responde `401`.
- **Respaldo:** `$C exec backup respaldo.sh ahora` termina con `Respaldo listo: spaces:...`. Se ve en el bucket
  (`$C exec backup restaurar.sh --lista`) y en el servidor no queda ningún `.dump`.
- **Respaldo diario:** al día siguiente, `$C logs --since 24h backup` debe mostrar `Respaldo listo:` de las 23:00.

### Correr scripts desde el PC

Para que cada paso quede escrito antes de correrlo (y no se corte al copiarlo), se guarda en un archivo **fuera del
repositorio**, se revisa y se manda al servidor por la entrada estándar:

```bash
SSH_AUTH_SOCK=/tmp/cafe-agent.sock ssh despliegue@IP 'bash -s' < /c/Users/USUARIO/Documents/paso.sh
```

Dentro de esos scripts, **todo `docker exec` / `$C exec` lleva `</dev/null`**. `docker exec` lee la entrada estándar y,
con `bash -s`, la entrada es el resto del script: se lo come y el script termina «bien» sin correr lo demás.

## 8. El Administrador

- El backend crea el usuario `ADMIN_USERNAME` con `ADMIN_PASSWORD` en su primer arranque (solo si no existe).
- Entrar a `https://DOMINIO` con ese usuario y **cambiar la clave** en Gestión de usuarios.
- Después se crean los usuarios de los puntos desde la web.
- La clave inicial la lee quien administra, en su terminal (no se manda por chat):
  `ssh despliegue@IP "grep '^ADMIN_PASSWORD=' ~/cafeoccidente/deploy/digitalocean/.env.prod"`.
- `ADMIN_PASSWORD` solo se usa si el usuario no existe (`AdminUserSeeder` no lo valida si ya existe). Después de
  cambiar la clave se deja vacío, sin reiniciar nada:
  `sed -i 's/^ADMIN_PASSWORD=.*/ADMIN_PASSWORD=/' .env.prod && grep -c '^ADMIN_PASSWORD=$' .env.prod` (debe dar `1`).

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
     Se corrige y se sigue con `--puntos` con los que faltan. Un punto que ya tiene compras no se carga dos veces.
   - **Resolución DIAN:** después de cada punto comprueba que su resolución esté vigente el día de abrir
     (`--vigente-al`, por defecto mañana) y que le quede numeración. Si no, **avisa y sigue** (decisión del 9-dic,
     también en la definitiva): lo dice en pantalla y el informe trae la lista con el punto, la resolución y el
     vencimiento. La web no deja facturar en ese punto hasta que el área registre la resolución vigente en su Registro
     de Control.
   - `--medir-primero`: tras el primer punto muestra su tiempo y el estimado de todos, y pide `SI` para seguir.
   - **Ensayo (`--ensayo`):** los mismos pasos sin `--definitiva`. Las correcciones PENDIENTES se aplican como
     PROVISIONALES, y la resolución DIAN solo avisa. Muestra un letrero grande de ENSAYO y pide escribir la palabra
     `ENSAYO` antes de empezar. El informe es `informe_ensayo_*.md`. **El día de la carga definitiva se corre sin
     `--ensayo`.**
   - Para comparar con otra base ya cargada (por ejemplo el ensayo local): `scripts/foto_carga.py` en las dos y
     `diff`. Solo lee.
   - Al final saca el respaldo de después y escribe `informe_carga_definitiva_*.md`, con cada punto y el tiempo total.
   - La carpeta `--trabajo` tiene datos reales (CSV, logs, respaldos). Debe estar **fuera del repositorio**; el
     script no acepta una dentro.
5. Revisar el informe:
   - Las diferencias conocidas están explicadas en `scripts/comparar_punto.py`: Q33, las filas de Caja y Suministros,
     y lo que decide `correcciones.csv`.
   - Si algo más no cuadra, se revisa antes de abrir el sistema.
6. **Quitar la IP del PC** de las *trusted sources* de la base.

## 10. Actualizar después

Después del merge del PR de `develop` a `main`, nunca antes. En el servidor no se cambia código a mano.

```bash
set -euo pipefail
cd ~/cafeoccidente
git status --short                          # debe salir vacío
git switch main && git pull --ff-only       # si no es un avance limpio, se detiene
git log -1 --oneline
cd deploy/digitalocean
C="docker compose -f docker-compose.prod.yml --env-file .env.prod"
$C exec -T backup respaldo.sh ahora </dev/null   # respaldo antes, a Spaces
$C up -d --build
$C logs backend | grep -E "now at version|up to date|Started BackendApplication|ERROR"
```

- Si el PR solo cambia un servicio, se recrea solo ese, sin arrastrar a los demás. Ej., solo el respaldo:
  `$C up -d --build --no-deps backup`, y luego `$C exec -T backup printenv VARIABLE </dev/null` para comprobarlo.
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
- Siempre con el **nombre exacto** del respaldo que sale en la lista, nunca «el último».
- Para volver a un momento exacto de los últimos 7 días está también la restauración del propio clúster
  (*Backups → Restore*). Crea un clúster nuevo; luego se cambia `DB_HOST` en `.env.prod`.

### Prueba de restauración

Se hizo el 1-dic-2026 sobre producción, **sin datos reales todavía** (solo Flyway y `admin`), con el respaldo
`cafeoccidente_20261201_0934.dump`: la base quedó idéntica. Con datos reales se prueba restaurando en otra base, no en
la de producción.

1. Comprobar que el respaldo exacto está en Spaces: `$C exec -T backup restaurar.sh --lista </dev/null | grep -F " NOMBRE.dump"`.
2. **Foto antes**, solo lectura como `FLYWAY_USER`, guardada en un archivo del servidor (solo conteos y una huella):

   ```sql
   -- Filas de todas las tablas
   SELECT 'filas ' || table_name || ' = ' ||
          (xpath('/row/c/text()', query_to_xml(format('SELECT count(*) AS c FROM public.%I', table_name),
                                               false, true, '')))[1]::text
   FROM information_schema.tables WHERE table_schema = 'public' AND table_type = 'BASE TABLE' ORDER BY table_name;
   -- Huella de usuarios (todas las columnas)
   SELECT 'huella usuarios = ' || md5(string_agg(u::text, '|' ORDER BY u.id)) FROM usuarios u;
   -- Version de Flyway
   SELECT 'flyway = ' || version FROM flyway_schema_history
   WHERE success AND version IS NOT NULL ORDER BY installed_rank DESC LIMIT 1;
   -- Lo que afterMigrate.sql le quita a la app (todo f) y lo que si puede (t)
   SELECT 'app ' || t || ' ' || p || ' = ' || has_table_privilege('cafeoccidente_app', t, p)
   FROM (VALUES ('anulaciones','UPDATE'), ('anulaciones','DELETE'), ('anulaciones','TRUNCATE'),
                ('flyway_schema_history','INSERT'), ('flyway_schema_history','UPDATE'),
                ('flyway_schema_history','DELETE'), ('usuarios','SELECT'), ('anulaciones','INSERT')) AS x(t, p);
   ```

3. Restaurar con el procedimiento real: `echo SI | ./restaurar-spaces.sh NOMBRE.dump`.
4. Esperar el arranque y leer solo el log desde la restauración (`$C logs --since <hora UTC> backend`): Flyway
   `up to date` y `Started BackendApplication`, sin errores.
5. **Foto después** y `diff` contra la de antes: debe salir idéntico. Luego borrar los dos archivos por su nombre exacto.
