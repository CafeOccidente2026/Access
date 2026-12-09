**Manual de Operación y Entrega**

Sistema de Compras de Café — Migración de Access a aplicación web

*Cooperativa de Caficultores de Occidente de Nariño — Café Occidente*

| **Dato**                    | **Valor**                                                               |
|-----------------------------|-------------------------------------------------------------------------|
| **Versión**                 | 1.2                                                                     |
| **Fecha**                   | 9 de diciembre de 2026                                                  |
| **Elaborado por**           | Daniers Alexander Solarte Limas — Practicante de Ingeniería de Software |
| **Dirigido a**              | Persona de la empresa que recibe y administra ApliCompras               |
| **Documento base**          | docs/despliegue-digitalocean.md del repositorio                         |
| **Revisado y aprobado por** | Juan Manuel — revisión visual (sin firma)                               |

# 1. Para qué sirve este manual

Explica, sin claves, dónde está cada parte de ApliCompras y cómo hacer las tareas de operación: entrar al servidor, actualizar la aplicación, sacar y restaurar respaldos, consultar y corregir datos de configuración en la base y resolver los problemas más comunes. Las claves están en el gestor de contraseñas de la empresa; nunca se escriben en documentos, chats ni capturas.

|                                                                                                                                                                                                                                                                                                                                                 |
|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **Reglas de oro.** 1) Antes de cambiar algo en producción, primero un respaldo. 2) En el servidor no se cambia código a mano: todo entra por Pull Request a main. 3) Los datos de producción no se modifican directo en la base: se usan las pantallas de la aplicación o un script revisado, con respaldo antes. 4) Nunca se borran respaldos. |

# 2. El sistema en una página

<img src="img/manual-de-operacion/media/image1.png" style="width:6.3in;height:5.28469in" />

*Figura 1. Despliegue en producción*

| **Parte**         | **Qué es**                                                                                                                                                           |
|-------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **Aplicación**    | https://compras.cafeoccidente.co (Angular + Spring Boot).                                                                                                            |
| **Servidor**      | Droplet «cafeoccidente-web» en DigitalOcean (NYC3), IP pública \<IP_SERVIDOR_PRODUCCION\> (ver la nota de abajo), Ubuntu 24.04 con Docker: contenedores web (Caddy), backend y backup.                    |
| **Base de datos** | PostgreSQL 18 administrado «cafeoccidente-db» (NYC3). Solo acepta conexiones del Droplet. Mantenimiento de DigitalOcean: sábados de 10:00 a 14:00.                   |
| **Respaldos**     | Bucket privado «cafeoccidente-compras-respaldos» en Spaces (ATL1): uno diario a las 23:00, se guardan 30 días. La base además tiene sus propios respaldos de 7 días. |
| **Dominio**       | cafeoccidente.co en Cloudflare. Registro A «compras» → IP del Droplet, **sin proxy** (nube gris).                                                                    |
| **Código**        | GitHub, organización CafeOccidente2026, repositorio Access. Rama de trabajo develop; producción = main.                                                              |
| **Calidad**       | GitHub Actions (pruebas) y SonarCloud (cobertura y duplicación) en cada Pull Request.                                                                                |

> **Nota:** en este manual y en los scripts del repositorio la IP del servidor aparece como **\<IP_SERVIDOR_PRODUCCION\>**. La IP real está en el gestor de claves de la empresa y en DigitalOcean > Droplets > cafeoccidente-web. Se reemplaza al copiar cada comando.

# 3. Dónde están los accesos

Todas las cuentas están a nombre de la empresa. En el gestor de contraseñas de la empresa deben estar:

| **Acceso**                                  | **Para qué**                                                                                                           |
|---------------------------------------------|------------------------------------------------------------------------------------------------------------------------|
| **DigitalOcean (cuenta de la empresa)**     | Droplet, base, firewall, Spaces, alertas y facturación.                                                                |
| **Cloudflare**                              | DNS del dominio cafeoccidente.co.                                                                                      |
| **GitHub (organización CafeOccidente2026)** | Código, Pull Requests y despliegue.                                                                                    |
| **Llave SSH «cafeoccidente_do» + su frase** | Entrar al servidor como «despliegue». Se guarda el texto completo del archivo de la llave privada y, aparte, la frase. |
| **Clave de sudo de «despliegue»**           | Solo para tareas de sistema (actualizar Ubuntu, reiniciar).                                                            |
| **Usuario doadmin de la base**              | Crear o cambiar roles de la base (Databases → Connection details).                                                     |
| **Rol «consulta» de la base**               | Consultar con pgAdmin o DBeaver, solo lectura.                                                                         |
| **Rol «editor» de la base**                 | Corregir datos de configuración con pgAdmin (sección 10). Su clave queda en el servidor: «cat ~/editor-bd.clave».      |
| **Llave de Spaces (limitada al bucket)**    | La usa el contenedor de respaldo. Si se expone, se borra y se crea otra.                                               |
| **Usuario «admin» de ApliCompras**          | Administrador de la aplicación.                                                                                        |
| **Códigos de verificación (2FA)**           | En el autenticador con el correo de la empresa.                                                                        |

|                                                                                                                                                                   |
|-------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| El archivo **.env.prod** del servidor (~/cafeoccidente/deploy/digitalocean/.env.prod, permiso 600) guarda las claves de la aplicación. No se copia ni se muestra. |

# 4. Entrar al servidor

## 4.1 Preparar la llave (una vez por sesión, en Git Bash)

El agente guarda la llave 4 horas para no escribir la frase a cada rato:

> rm -f /tmp/cafe-agent.sock; ssh-agent -a /tmp/cafe-agent.sock -t 4h
>
> SSH_AUTH_SOCK=/tmp/cafe-agent.sock ssh-add -t 4h ~/.ssh/cafeoccidente_do

## 4.2 Entrar

> SSH_AUTH_SOCK=/tmp/cafe-agent.sock ssh despliegue@\<IP_SERVIDOR_PRODUCCION\>

## 4.3 Si no deja entrar: agregar la IP al firewall

El servidor solo acepta SSH desde las IP autorizadas. Si se trabaja desde otra red (por ejemplo, desde la casa) o el proveedor cambió la IP, la conexión se queda esperando. Se arregla en un minuto:

> **1.** Ver la IP pública actual en https://ifconfig.me (o «curl ifconfig.me» en Git Bash).
>
> **2.** DigitalOcean → Networking → Firewalls → «cafeoccidente-web-fw» → Rules.
>
> **3.** En la regla SSH (puerto 22) agregar la IP nueva en Sources y guardar.
>
> **4.** Quitar las IP que ya no se usen. Nunca abrir el puerto 22 a «All IPv4».

|                                                                                                      |
|------------------------------------------------------------------------------------------------------|
| La Web Console de DigitalOcean no sirve de respaldo: también entra por SSH y el firewall la bloquea. |

# 5. Revisión rápida del estado

> cd ~/cafeoccidente/deploy/digitalocean
>
> C="docker compose -f docker-compose.prod.yml --env-file .env.prod"
>
> \$C ps \# backend, web y backup deben estar "Up"
>
> \$C logs --since 1h backend \| grep -E " ERROR \|Exception" \# vacío = bien
>
> \$C logs --since 24h backup \| grep "Respaldo listo" \# respaldo de las 23:00
>
> df -h / \# espacio en disco

Las alertas de DigitalOcean avisan por correo si la CPU pasa de 80 %, la memoria de 85 %, el disco de 80 %, si el sitio se cae o si el certificado está por vencer.

# 6. Actualizar la aplicación

> **1.** El cambio se hace en una rama, entra a develop por Pull Request con todos los checks en verde (CI y Sonar).
>
> **2.** Se abre el Pull Request de develop a main; con los checks en verde se hace el merge.
>
> **3.** Se avisa al área: el sistema se detiene unos 3 a 5 minutos.
>
> **4.** Desde el PC se corre el script de actualización (plantilla: 14-actualizar-anuncios.sh en deploy/digitalocean/scripts del repositorio):
>
> SSH_AUTH_SOCK=/tmp/cafe-agent.sock ssh despliegue@\<IP_SERVIDOR_PRODUCCION\> 'bash -s' \< actualizar.sh

El script hace, en orden y deteniéndose si algo falla: respaldo a Spaces → revisa que no haya cambios locales → «git pull --ff-only» en main → reconstruye backend y web → espera «Started BackendApplication» → muestra errores (vacío = ninguno), la versión de Flyway, los contenedores, HTTPS 200 y /api/me 401.

|                                                                                                                                             |
|---------------------------------------------------------------------------------------------------------------------------------------------|
| Dentro de los scripts que se mandan con «bash -s», todo «docker exec» lleva «\</dev/null». No usar «bash -x»: mostraría claves en pantalla. |

# 7. Respaldos y restauración

## 7.1 Respaldo manual

> \$C exec -T backup respaldo.sh ahora \</dev/null \# termina con "Respaldo listo: spaces:..."
>
> \$C exec -T backup restaurar.sh --lista \</dev/null \# lista los respaldos guardados

## 7.2 Restaurar un respaldo de Spaces

> cd ~/cafeoccidente/deploy/digitalocean
>
> ./restaurar-spaces.sh \# lista los respaldos
>
> ./restaurar-spaces.sh cafeoccidente_AAAAMMDD_HHMM.dump \# pide escribir SI
>
> • Siempre con el nombre exacto del respaldo, nunca «el último».
>
> • Detiene el backend y restaura en una sola transacción: si algo falla, la base queda como estaba.
>
> • Para volver a un momento exacto de los últimos 7 días: DigitalOcean → Databases → Backups → Restore. Crea una base nueva; luego se cambia DB_HOST en .env.prod.

# 8. Consultar la base con pgAdmin o DBeaver

La base no se abre a internet. Se entra con el rol «consulta» (solo lectura, máximo 5 conexiones, consultas de hasta 2 minutos) por un túnel SSH a través del servidor.

| **Pestaña de pgAdmin** | **Valor**                                                                                                                            |
|------------------------|--------------------------------------------------------------------------------------------------------------------------------------|
| **Connection**         | Host: el host de la base (Databases → Connection details). Puerto 25060. Maintenance database: **cafeoccidente**. Usuario: consulta. |
| **Parameters**         | SSL mode: **verify-ca**; Root certificate: el ca-certificate.crt descargado de DigitalOcean.                                         |
| **SSH Tunnel**         | Host \<IP_SERVIDOR_PRODUCCION\>, puerto 22, usuario despliegue, Identity file: la llave cafeoccidente_do.                                          |

> • Expandir solo la base cafeoccidente y abrir una sola pestaña de Query Tool.
>
> • Al terminar: clic derecho en el servidor → Disconnect Server.
>
> • «too many connections for role consulta»: cerrar las pestañas de Query, hacer Disconnect Server o cerrar pgAdmin del todo, esperar un minuto y volver a entrar.
>
> • Para otra persona: crear su propio rol de solo lectura con el script 12-rol-consulta-bd.sh (lo corre quien tenga la clave de doadmin). Cada persona con su rol y su clave.

# 9. Contabilizado y datos de cada punto

El Contabilizado (solo Administrador) genera ArchPlano.xlsx y ArchPlanoDS.xlsx con las compras nuevas. Para que un punto se contabilice debe tener completo lo siguiente; si le falta algo, ese punto queda pendiente y sale en un aviso, y los demás siguen normal.

| **Dato**                        | **Dónde se completa**                                                                                                                                                          |
|---------------------------------|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **Códigos contables del punto** | Contabilizado › Códigos por agencia: CCosto, SCCosto, CodVend, CodCiudad, CodBodega, TipoComp, CodComp y CodComp del documento soporte. Al 7-dic faltan Buesaco 2 y Las Lajas. |
| **Cuentas contables**           | Contabilizado › Cuentas (27 líneas, copiadas del Access central). Solo se cambian si contabilidad lo pide.                                                                     |
| **% de retención**              | Registro de Control activo de cada agencia.                                                                                                                                    |
| **Cédula de quien registra**    | Usuarios › Editar: todo usuario que compra debe tener cédula.                                                                                                                  |
| **Iniciales del punto**         | Usuarios › Agencias (prefijo del punto). Sin él no hay remisiones ni anuncios.                                                                                                 |

Para revisar qué falta, correr en pgAdmin (rol consulta, base cafeoccidente) la consulta 20-faltantes-contabilizado.sql, que solo lee.

# 10. Editar datos en pgAdmin

Para corregir **datos de configuración** que la aplicación no deja cambiar se entra con el rol «editor». Se conecta igual que el rol consulta (sección 8), con usuario **editor**. Ese rol puede leer todo menos las claves de los usuarios. Solo puede agregar o modificar filas en estas seis tablas:

| **Tabla**                     | **Para qué**                                                                       |
|-------------------------------|------------------------------------------------------------------------------------|
| **agencias**                  | Nombre, nombre de Access, prefijo del punto, activa.                               |
| **codigos_contables_agencia** | Códigos del Contabilizado de cada agencia (CCosto, CodComp, CodComp DS…).          |
| **cuentas_contabilizado**     | Cuentas, descripciones y débito/crédito de ArchPlano y ArchPlanoDS.                |
| **terceros**                  | Datos de un vendedor (ciudad, dirección, teléfono…).                               |
| **registros_control**         | Parámetros del Registro de Control (% de retención, resolución DIAN, fiel…).       |
| **productos**                 | Agregar o corregir un código de producto (la aplicación no tiene pantalla).        |

No puede borrar filas ni vaciar tablas, ni crear o cambiar tablas. Tampoco puede escribir en compras, remisiones, remesas, anulaciones, usuarios, historial ni en el historial de Flyway. Tiene máximo 3 conexiones y cada consulta se cancela a los 2 minutos.

**Reglas:**

> 1\. **Respaldo antes**, siempre, aunque sea un solo dato. Entrar al servidor (sección 4) y correr «\$C exec -T backup respaldo.sh ahora \</dev/null». Anotar el nombre del respaldo que muestra («Respaldo listo: spaces:...»).
>
> 2\. **Solo configuración.** Todo lo demás se hace **desde la aplicación**: compras, anulaciones, correcciones, remisiones, remesas, anuncios, cupos, usuarios y permisos, suministros, caja y el Contabilizado. La aplicación valida, calcula y deja la huella en el Historial; pgAdmin no hace nada de eso.
>
> 3\. Primero la pantalla de la aplicación: el prefijo del punto (Usuarios), los códigos y cuentas (Contabilizado), los terceros (Vendedores) y el Registro de Control se editan ahí, y ahí sí quedan en el Historial; pgAdmin es solo para lo que la pantalla no permite.
>
> 4\. Un cambio a la vez, en el Query Tool, con «WHERE id = …» exacto. Nunca un UPDATE sin WHERE. Antes del UPDATE, correr el mismo WHERE con un SELECT y revisar que salga solo la fila esperada.
>
> 5\. No cambiar columnas «id» ni «agencia_id», ni el código de un producto que ya tiene compras: otras tablas dependen de ellos.
>
> 6\. Anotar en la bitácora qué se cambió, por qué, quién lo pidió y el nombre del respaldo. El cambio no queda en el Historial de la aplicación.
>
> 7\. Si algo sale mal, no intentar arreglarlo a mano: restaurar el respaldo del paso 1 (sección 7.2).

**Crear el rol** (una vez; lo corre quien tenga la clave de doadmin):

> scp deploy/digitalocean/21-rol-editor-bd.sh despliegue@\<IP_SERVIDOR_PRODUCCION\>:~/
>
> ssh -t despliegue@\<IP_SERVIDOR_PRODUCCION\> 'sh ~/21-rol-editor-bd.sh' \# pide la clave de doadmin
>
> ssh despliegue@\<IP_SERVIDOR_PRODUCCION\> 'cat ~/editor-bd.clave' \# la clave del rol: va al gestor de contraseñas

# 11. Puntos de retorno

| **Tag de git**               | **Qué deja volver atrás**                                |
|------------------------------|----------------------------------------------------------|
| **v1.0-antes-prefijos**      | El código antes de las iniciales del punto (V40, 7-dic). |
| **v1.1-antes-contabilizado** | El código antes del Contabilizado (V41, 7-dic).          |

|                                                                                                                                                                                                                                                          |
|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Un tag regresa solo el código. Los datos se regresan con el respaldo que el script de despliegue saca antes de actualizar (sección 7.2). Las migraciones de Flyway no se deshacen solas: volver atrás de una migración se hace restaurando ese respaldo. |

# 12. Problemas comunes

| **Problema**                                     | **Qué hacer**                                                                                                                                                                  |
|--------------------------------------------------|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **La página no abre y por IP tampoco**           | Revisar el estado (sección 5). Si un contenedor no está «Up»: «\$C up -d». Ver el log del backend.                                                                             |
| **La página no abre pero el servidor está bien** | Revisar el dominio: que cafeoccidente.co esté al día en el registrador y que el registro A «compras» apunte a la IP, sin proxy.                                                |
| **Un usuario no puede entrar**                   | En Usuarios: si está bloqueado por intentos, Desbloquear; si está inactivo, marcar Activo; si olvidó la clave, poner una Nueva contraseña.                                     |
| **Un fiel trabaja en otro punto**                | Editar el usuario y marcar la agencia en «También trabaja en». Al entrar elige la agencia del día.                                                                             |
| **Resolución DIAN vencida o por agotarse**       | El Administrador la actualiza en Registro de Control de la agencia.                                                                                                            |
| **Disco o memoria alta (alerta)**                | Revisar «df -h» y «docker system df». No borrar respaldos ni volúmenes.                                                                                                        |
| **El Contabilizado deja un punto pendiente**     | Leer el aviso: completar los códigos, el % de retención o la cédula del usuario (sección 9) y volver a Generar.                                                                |
| **Error después de actualizar**                  | Leer el log del backend. Si no se resuelve, restaurar el respaldo que el script tomó antes (sección 7.2) y volver al commit anterior de main con un Pull Request de reversión. |

# 13. Lo que queda pendiente

| **Tema**                | **Detalle**                                                                                                                                         |
|-------------------------|-----------------------------------------------------------------------------------------------------------------------------------------------------|
| **VPN**                 | Cambiar el acceso SSH por IP a una VPN (Tailscale) para no depender de la IP de cada red.                                                           |
| **Endurecimiento**      | Subir el índice de Lynis (60/100) con los ajustes de SSH sugeridos.                                                                                 |
| **Repositorio privado** | Pasar el repositorio a privado y revisar SonarCloud (gratis hasta 50.000 líneas en privado). La llave de despliegue del servidor sigue funcionando. |
| **Carga definitiva**    | Domingo 13-dic en la noche: limpieza del ensayo y carga de todos los puntos; salida el lunes 14.                                                    |
| **Archivos de remesa**  | Confirmar con Operaciones, Open y Almacafé que los cuatro archivos cargan bien.                                                                     |
| **Decisiones del área** | Puntos del RF-35: fondo LF de Access, reimpresión con la resolución de la fecha, usuario admin como creador de lo cargado.                          |

# 14. Control de cambios

| **Versión** | **Cambio**                                                                                                                                   |
|-------------|----------------------------------------------------------------------------------------------------------------------------------------------|
| **1.0**     | Versión inicial (4 de diciembre de 2026).                                                                                                    |
| **1.1**     | 8 de diciembre de 2026: Contabilizado y datos de cada punto, puntos de retorno, nuevas migraciones V39 a V41 y fecha de la carga definitiva. |
| **1.2**     | 9 de diciembre de 2026: sección 10, Editar datos en pgAdmin con el rol «editor».                                                              |
