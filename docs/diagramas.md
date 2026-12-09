**Diagramas del Sistema**

Sistema de Compras de Café — Migración de Access a aplicación web

*Cooperativa de Caficultores de Occidente de Nariño — Café Occidente*

| **Dato**                    | **Valor**                                                               |
|-----------------------------|-------------------------------------------------------------------------|
| **Versión**                 | 1.1                                                                     |
| **Fecha**                   | 8 de diciembre de 2026                                                  |
| **Elaborado por**           | Daniers Alexander Solarte Limas — Practicante de Ingeniería de Software |
| **Documento base**          | Requerimientos Funcionales v1.6 y Requerimientos No Funcionales v1.1    |
| **Revisado y aprobado por** | Juan Manuel — revisión visual (sin firma)                               |

# 1. Introducción

Este documento reúne los diagramas de ApliCompras. Los diagramas de casos de uso, componentes y despliegue están escritos en PlantUML (archivos .puml en docs/diagramas del repositorio), así que se pueden corregir como texto y volver a generar la imagen. Ningún diagrama muestra claves ni direcciones internas.

# 2. Casos de uso

Muestra qué hace cada actor. El Usuario (fiel de compra) trabaja en la agencia que eligió al entrar; el Administrador configura el sistema; Operaciones solo publica anuncios.

<img src="img/diagramas/media/image1.png" style="width:6.2in;height:10.36191in" />

*Figura 1. Casos de uso principales*

| **Actor**         | **Qué hace**                                                                                                                                                              |
|-------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **Administrador** | Usuarios y agencias permitidas, permisos temporales, Registro de Control, anuncios, Acceso a Tablas, Historial, anular o corregir, Cupos NESS, simulador y Contabilizado. |
| **Usuario**       | Compras, simulador, compras a futuro y cupos, remisión y remesa, suministros, vendedores y reportes de su agencia.                                                        |
| **Operaciones**   | Actualizar Anuncios (con factor y pasilla).                                                                                                                               |

# 3. Componentes

El navegador habla solo con Caddy por HTTPS. Caddy entrega la aplicación Angular y pasa las llamadas /api al backend. El backend es un monolito modular: cada módulo tiene sus capas y todos guardan en una sola base PostgreSQL. El módulo accounting arma los archivos del Contabilizado. Un contenedor aparte saca el respaldo diario y lo sube a Spaces.

<img src="img/diagramas/media/image2.png" style="width:6.5in;height:2.07893in" />

*Figura 2. Componentes*

# 4. Despliegue

Producción corre en DigitalOcean: un Droplet con Docker (web, backend y respaldo) detrás de un firewall, y la base PostgreSQL administrada en la misma red privada. Los respaldos se guardan en otra región. El dominio compras.cafeoccidente.co se administra en Cloudflare.

<img src="img/diagramas/media/image3.png" style="width:6.4in;height:5.36857in" />

*Figura 3. Despliegue en producción*

| **Elemento**      | **Detalle**                                                                                  |
|-------------------|----------------------------------------------------------------------------------------------|
| **Droplet**       | Ubuntu 24.04, 2 vCPU / 4 GB, región NYC3, usuario «despliegue», solo SSH con llave.          |
| **Firewall**      | HTTP y HTTPS para todos; SSH solo desde las IP autorizadas.                                  |
| **Base de datos** | PostgreSQL 18 administrado (1 GB, 22 conexiones); solo acepta al Droplet; SSL verify-full.   |
| **Respaldos**     | Diario a las 23:00 en Spaces (ATL1), 30 días; más los respaldos propios de la base (7 días). |
| **Alertas**       | CPU 80 %, memoria 85 %, disco 80 %, caída del sitio y vencimiento del certificado.           |

# 5. Arquitectura por capas

Cada capa solo habla con la de abajo. Las reglas de negocio y los cálculos viven en el servidor (capa 3), nunca solo en el navegador; la base solo cambia con migraciones de Flyway.

<img src="img/diagramas/media/image4.png" style="width:6.3in;height:4.1654in" />

*Figura 4. Capas*

# 6. Diagramas que salen del código

Los diagramas de clases (uno por módulo) y el entidad-relación de la base se generan leyendo el código y las migraciones de Flyway, para que coincidan exactamente con lo que corre. Se guardan en docs/diagramas del repositorio (docs/diagramas, clases-\<módulo\>.puml y entidad-relacion.puml) con el script scripts/generar_diagramas.py, para que siempre correspondan a la versión desplegada.

# 7. Control de cambios

| **Versión** | **Cambio**                                                                                                                                                                |
|-------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **1.0**     | Versión inicial (4 de diciembre de 2026): casos de uso, componentes, despliegue y capas.                                                                                  |
| **1.1**     | 8 de diciembre de 2026: Contabilizado en casos de uso y componentes (módulo accounting); migraciones hasta V41; diagramas de clases y entidad-relación en el repositorio. |
