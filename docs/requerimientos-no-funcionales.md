**Especificación de Requerimientos No Funcionales**

Sistema de Compras de Café — Migración de Access a aplicación web

*Cooperativa de Caficultores de Occidente de Nariño — Café Occidente*

| **Dato**                    | **Valor**                                                                                                                                                                         |
|-----------------------------|-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **Versión**                 | 1.2                                                                                                                                                                               |
| **Fecha**                   | 8 de diciembre de 2026                                                                                                                                                            |
| **Elaborado por**           | Daniers Alexander Solarte Limas — Practicante de Ingeniería de Software                                                                                                           |
| **Fuente**                  | Arquitectura y decisiones de la migración; pruebas locales de ZAP y k6 (24 de noviembre de 2026); despliegue y pruebas en producción en DigitalOcean (1 y 2 de diciembre de 2026) |
| **Revisado y aprobado por** | Juan Manuel — revisión visual (sin firma)                                                                                                                                         |

# 1. Introducción

## 1.1 Propósito

Este documento define los requerimientos no funcionales (calidad, seguridad, rendimiento, disponibilidad, usabilidad, mantenibilidad y cumplimiento) del nuevo sistema web de compras de café de Café Occidente, que reemplaza la aplicación en Microsoft Access. Complementa la Especificación de Requerimientos Funcionales v1.5 y las Historias de Usuario v1.2.

## 1.2 Alcance

Aplica a la aplicación web (frontend Angular), al servidor (backend Spring Boot), a la base de datos PostgreSQL y al proceso de construcción, pruebas y despliegue en la nube.

## 1.3 Convenciones

- **RNF-XX:** identificador del requerimiento no funcional.

- **Criterio de aceptación:** forma medible de comprobar que el requerimiento se cumple.

- **Estado:** Cumplido (implementado y probado), En verificación (implementado, falta prueba final) o Pendiente.

# 2. Índice de requerimientos no funcionales

| **ID**     | **Requerimiento**                                      | **Categoría**     | **Estado**      |
|------------|--------------------------------------------------------|-------------------|-----------------|
| **RNF-01** | Arquitectura y tecnología                              | Arquitectura      | Cumplido        |
| **RNF-02** | Autenticación y sesiones                               | Seguridad         | Cumplido        |
| **RNF-03** | Autorización por rol, agencia y permiso                | Seguridad         | Cumplido        |
| **RNF-04** | Protección de contraseñas y datos sensibles            | Seguridad         | Cumplido        |
| **RNF-05** | Seguridad de la aplicación web                         | Seguridad         | Cumplido        |
| **RNF-06** | Trazabilidad y auditoría                               | Seguridad         | Cumplido        |
| **RNF-07** | Rendimiento y tiempos de respuesta                     | Rendimiento       | Cumplido        |
| **RNF-08** | Concurrencia y consistencia                            | Rendimiento       | Cumplido        |
| **RNF-09** | Integridad y conservación de los datos                 | Datos             | Cumplido        |
| **RNF-10** | Exactitud de los cálculos                              | Datos             | Cumplido        |
| **RNF-11** | Respaldo y recuperación                                | Disponibilidad    | Cumplido        |
| **RNF-12** | Disponibilidad y despliegue en la nube                 | Disponibilidad    | Cumplido        |
| **RNF-13** | Usabilidad y operación con teclado                     | Usabilidad        | Cumplido        |
| **RNF-14** | Formato, idioma y zona horaria                         | Usabilidad        | Cumplido        |
| **RNF-15** | Compatibilidad de navegadores y pantallas              | Compatibilidad    | Cumplido        |
| **RNF-16** | Interoperabilidad (archivos de remesa y exportaciones) | Interoperabilidad | En verificación |
| **RNF-17** | Calidad del código y pruebas                           | Mantenibilidad    | Cumplido        |
| **RNF-18** | Control de versiones y flujo de trabajo                | Mantenibilidad    | Cumplido        |
| **RNF-19** | Migración de datos desde Access                        | Datos             | En verificación |
| **RNF-20** | Cumplimiento DIAN y documentos soporte                 | Legal             | Cumplido        |
| **RNF-21** | Seguridad de la infraestructura                        | Seguridad         | Cumplido        |
| **RNF-22** | Consulta de la base de producción                      | Seguridad         | Cumplido        |
| **RNF-23** | Operación y continuidad                                | Disponibilidad    | Cumplido        |

# 3. Requerimientos no funcionales

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RNF-01 | Arquitectura y tecnología</strong></td>
</tr>
<tr class="even">
<td><strong>Categoría</strong></td>
<td>Arquitectura</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Cumplido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>El sistema es una aplicación web de tres capas que reemplaza la base Access distribuida por una base centralizada.</td>
</tr>
<tr class="odd">
<td><strong>Requisitos</strong></td>
<td><p><strong>RNF-01.1</strong> Frontend en Angular 22 (aplicación de una sola página) que solo muestra y captura datos.</p>
<p><strong>RNF-01.2</strong> Backend en Spring Boot 4.1.2 (Java) con API REST; todas las reglas de negocio y los cálculos de la compra se hacen en el servidor, nunca solo en el navegador.</p>
<p><strong>RNF-01.3</strong> Base de datos PostgreSQL única para todos los puntos de compra; cada registro lleva su agencia.</p>
<p><strong>RNF-01.4</strong> Los cambios de estructura de la base se hacen solo con migraciones versionadas de Flyway (hoy hasta V31); los scripts de corrección de datos van aparte (carpeta scripts/) y nunca dentro de Flyway.</p>
<p><strong>RNF-01.5</strong> Ningún parámetro de negocio (base de carga, muestra, porcentajes, precios) queda fijo en el código: se lee del Registro de Control de la agencia.</p></td>
</tr>
<tr class="even">
<td><strong>Criterio de aceptación</strong></td>
<td>Revisión de código y pruebas: ningún cálculo de compra depende del frontend; el esquema de la base coincide con la última migración de Flyway.</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RNF-02 | Autenticación y sesiones</strong></td>
</tr>
<tr class="even">
<td><strong>Categoría</strong></td>
<td>Seguridad</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Cumplido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Solo usuarios registrados y activos pueden entrar, con protección contra intentos repetidos.</td>
</tr>
<tr class="odd">
<td><strong>Requisitos</strong></td>
<td><p><strong>RNF-02.1</strong> Ingreso con usuario y contraseña.</p>
<p><strong>RNF-02.2</strong> Después de 5 intentos fallidos seguidos la cuenta se bloquea 15 minutos; además, máximo 30 intentos por equipo en 15 minutos. El Administrador puede desbloquear.</p>
<p><strong>RNF-02.3</strong> La sesión dura 8 horas.</p>
<p><strong>RNF-02.4</strong> Si el Administrador cambia la contraseña, el rol o la agencia de un usuario, o lo desactiva, la sesión de ese usuario deja de servir en su siguiente acción.</p>
<p><strong>RNF-02.5</strong> Los campos de usuario y contraseña no ofrecen autocompletar del navegador.</p></td>
</tr>
<tr class="even">
<td><strong>Criterio de aceptación</strong></td>
<td>Pruebas automáticas y manuales del bloqueo, la expiración y la invalidación de sesión.</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RNF-03 | Autorización por rol, agencia y permiso</strong></td>
</tr>
<tr class="even">
<td><strong>Categoría</strong></td>
<td>Seguridad</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Cumplido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Cada usuario solo puede ver y hacer lo que su rol, su agencia y sus permisos le permiten, y el servidor lo valida siempre.</td>
</tr>
<tr class="odd">
<td><strong>Requisitos</strong></td>
<td><p><strong>RNF-03.1</strong> Roles: Administrador y Usuario. El menú muestra solo las opciones del rol.</p>
<p><strong>RNF-03.2</strong> Un Usuario solo ve y registra información de su agencia (anuncios, compras, inventario, suministros); el servidor rechaza cualquier intento de acceder a otra agencia aunque se haga a mano.</p>
<p><strong>RNF-03.3</strong> Las pantallas restringidas (Acceso a Tablas, Corregir Compra, Anular Documento, Registro de Control, Anular Remisión) solo se usan con permiso del Administrador.</p>
<p><strong>RNF-03.4</strong> Siempre debe quedar al menos un Administrador activo; nadie puede quitarse a sí mismo el rol ni desactivarse.</p>
<p><strong>Verificado en producción (2-dic-2026):</strong> prueba de IDOR con usuarios de dos agencias: ninguna consulta por id devuelve datos de otra agencia. La agencia de trabajo va firmada en el token y se valida en cada petición (RF-34).</p></td>
</tr>
<tr class="even">
<td><strong>Criterio de aceptación</strong></td>
<td>Pruebas de aislamiento por agencia y de acceso sin permiso (respuesta de rechazo del servidor). Revisión a mano del 24-nov-2026 (30 casos): compras, consultas, remesas, Registro de Control, Historial y permisos responden 403/404 entre agencias; se encontraron dos consultas por id (movimiento de inventario y remisión) que dejaban leer datos de otra agencia, en corrección antes de pasar a producción.</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RNF-04 | Protección de contraseñas y datos sensibles</strong></td>
</tr>
<tr class="even">
<td><strong>Categoría</strong></td>
<td>Seguridad</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Cumplido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Las contraseñas y los datos personales de los caficultores se protegen.</td>
</tr>
<tr class="odd">
<td><strong>Requisitos</strong></td>
<td><p><strong>RNF-04.1</strong> Las contraseñas se guardan cifradas con un algoritmo de hash seguro; nunca en texto plano.</p>
<p><strong>RNF-04.2</strong> La contraseña tiene mínimo 8 caracteres y combina letras y números.</p>
<p><strong>RNF-04.3</strong> La columna de contraseña nunca se muestra en pantallas, reportes ni en el Historial (solo «cambiada»).</p>
<p><strong>RNF-04.4</strong> Los datos reales nunca se suben al repositorio de código ni se usan en las pruebas automáticas.</p>
<p><strong>RNF-04.5</strong> Las credenciales del servidor y de la base se manejan con variables de entorno, no en el código.</p></td>
</tr>
<tr class="even">
<td><strong>Criterio de aceptación</strong></td>
<td>Revisión del repositorio y de la base: no hay contraseñas legibles ni datos reales en git.</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RNF-05 | Seguridad de la aplicación web</strong></td>
</tr>
<tr class="even">
<td><strong>Categoría</strong></td>
<td>Seguridad</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Cumplido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>La aplicación resiste los ataques web comunes.</td>
</tr>
<tr class="odd">
<td><strong>Requisitos</strong></td>
<td><p><strong>RNF-05.1</strong> Validación de todos los datos en el servidor y consultas parametrizadas (sin inyección SQL).</p>
<p><strong>RNF-05.2</strong> Cabeceras de seguridad y CORS restringido al dominio de la aplicación.</p>
<p><strong>RNF-05.3</strong> Comunicación por HTTPS en producción.</p>
<p><strong>RNF-05.4</strong> Antes de salir a producción se repite el escaneo de seguridad con OWASP ZAP y se corrigen los hallazgos de riesgo medio o alto.</p>
<p><strong>Verificado en producción (2-dic-2026):</strong> OWASP ZAP pasivo sin fallas (FAIL 0) y ZAP activo parcial sin alertas. TLS válido con redirección de HTTP a HTTPS y cabeceras HSTS, CSP y X-Frame-Options. Desde internet solo responden los puertos 22, 80 y 443. Lynis: índice 60/100.</p></td>
</tr>
<tr class="even">
<td><strong>Criterio de aceptación</strong></td>
<td>Informe de ZAP sin hallazgos de riesgo alto ni medio abiertos. Resultado del 24-nov-2026: escaneo activo de la API (Administrador, Usuario y sin sesión) y de la web con el Caddyfile de producción sin ningún FAIL; avisos aceptados: CSP con style-src unsafe-inline (Angular) y sin Cross-Origin-Embedder-Policy (visor de PDF). Bloqueo de ingreso (429), invalidación de sesión (401), CORS y errores sin trazas verificados. Repetir en el servidor real con HTTPS.</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RNF-06 | Trazabilidad y auditoría</strong></td>
</tr>
<tr class="even">
<td><strong>Categoría</strong></td>
<td>Seguridad</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Cumplido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Los cambios sensibles quedan registrados con quién, cuándo y qué cambió.</td>
</tr>
<tr class="odd">
<td><strong>Requisitos</strong></td>
<td><p><strong>RNF-06.1</strong> Se registran en el Historial: Registro de Control, anuncios, usuarios y permisos, registro, corrección y anulación de compras, y anulación de remisiones y desmarcado de remesas.</p>
<p><strong>RNF-06.2</strong> Cada registro guarda el usuario, la fecha y hora, la agencia y el valor antes y después.</p>
<p><strong>RNF-06.3</strong> Los documentos anulados no se borran: cambian de estado (ANULADA) y siguen consultables.</p></td>
</tr>
<tr class="even">
<td><strong>Criterio de aceptación</strong></td>
<td>Cada acción sensible probada deja su fila en el Historial.</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RNF-07 | Rendimiento y tiempos de respuesta</strong></td>
</tr>
<tr class="even">
<td><strong>Categoría</strong></td>
<td>Rendimiento</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Cumplido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>El sistema responde rápido en la operación diaria de los puntos de compra.</td>
</tr>
<tr class="odd">
<td><strong>Requisitos</strong></td>
<td><p><strong>RNF-07.1</strong> Registrar una compra y generar su documento soporte toma menos de 3 segundos en condiciones normales (meta propuesta, por confirmar con el área).</p>
<p><strong>RNF-07.2</strong> Las consultas de Acceso a Tablas se detienen a los 5 segundos con un mensaje que pide más filtros.</p>
<p><strong>RNF-07.3</strong> Los reportes en PDF muestran «Generando PDF…» y no congelan la pantalla.</p>
<p><strong>RNF-07.4</strong> Antes de producción se repite la prueba de carga con k6 simulando todos los puntos de compra trabajando a la vez.</p>
<p><strong>Verificado en producción (2-dic-2026):</strong> k6 con 20 usuarios simultáneos: 0 % de errores y p95 de 704 ms. Pico de 40 usuarios: 0 % de errores y p95 cercano a 630 ms.</p></td>
</tr>
<tr class="even">
<td><strong>Criterio de aceptación</strong></td>
<td>Resultado de k6 dentro de los tiempos definidos y sin errores bajo la carga simulada. Resultado del 24-nov-2026 con los 22 puntos de compra: carga normal de 66 usuarios (3 por punto) durante 10 minutos con 0 % de errores del sistema; p95: iniciar sesión 0,6 s, factura 0,25 s, compras por fecha 0,65 s, Reporte Anuncio 0,7 s, guardar remisión 0,2 s. Pico de 132 usuarios: 0 % de errores del sistema; factura p95 1,2 s; los informes de 30 días suben a unos 7 s porque la prueba generó unas 1.500 compras por punto (un punto real hace unas 90). Repetir en el servidor real.</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RNF-08 | Concurrencia y consistencia</strong></td>
</tr>
<tr class="even">
<td><strong>Categoría</strong></td>
<td>Rendimiento</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Cumplido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Varios usuarios pueden trabajar al tiempo sin duplicar números ni perder datos.</td>
</tr>
<tr class="odd">
<td><strong>Requisitos</strong></td>
<td><p><strong>RNF-08.1</strong> Los consecutivos de facturas (documento soporte) y de remisión/remesa son únicos por agencia, aunque dos usuarios guarden al mismo tiempo.</p>
<p><strong>RNF-08.2</strong> Un doble clic en Imprimir o Guardar genera un solo documento.</p>
<p><strong>RNF-08.3</strong> Cada compra queda con el anuncio con que empezó, aunque el Administrador publique otro mientras tanto.</p>
<p><strong>RNF-08.4</strong> Las operaciones que tocan varias tablas (compra, inventario, caja, remisión, empaques) se hacen en una sola transacción: o se guarda todo o nada.</p></td>
</tr>
<tr class="even">
<td><strong>Criterio de aceptación</strong></td>
<td>Pruebas de guardado simultáneo sin números repetidos ni registros a medias. Prueba de carga del 24-nov-2026: 33.055 facturas y 9.885 remisiones/remesas sin ningún número repetido y ninguna factura en dos remisiones vigentes.</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RNF-09 | Integridad y conservación de los datos</strong></td>
</tr>
<tr class="even">
<td><strong>Categoría</strong></td>
<td>Datos</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Cumplido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>La información histórica se conserva completa.</td>
</tr>
<tr class="odd">
<td><strong>Requisitos</strong></td>
<td><p><strong>RNF-09.1</strong> La base de datos nunca se borra, mueve ni copia por el cambio de año; todo queda con su fecha (RF-32).</p>
<p><strong>RNF-09.2</strong> Las correcciones de datos se hacen con scripts que funcionan primero en modo prueba, piden confirmación (--aplicar), sacan respaldo antes y borran solo por id.</p>
<p><strong>RNF-09.3</strong> Restricciones en la base (llaves, únicos y columnas calculadas como «anio») evitan datos inconsistentes.</p></td>
</tr>
<tr class="even">
<td><strong>Criterio de aceptación</strong></td>
<td>Revisión de scripts y migraciones; ningún proceso borra datos históricos.</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RNF-10 | Exactitud de los cálculos</strong></td>
</tr>
<tr class="even">
<td><strong>Categoría</strong></td>
<td>Datos</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Cumplido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Los cálculos dan los mismos resultados que Access y que la hoja FormulaFactorr.xlsx.</td>
</tr>
<tr class="odd">
<td><strong>Requisitos</strong></td>
<td><p><strong>RNF-10.1</strong> Los valores intermedios se calculan y guardan con 5 decimales.</p>
<p><strong>RNF-10.2</strong> La plata se redondea al peso (desde ,50 sube) y se muestra sin decimales; kilos y factor se muestran con sus decimales solo si los tienen.</p>
<p><strong>RNF-10.3</strong> Las fórmulas (factor, precio, retención acumulada, aporte, descuentos, neto) tienen pruebas automáticas con los ejemplos del documento de requerimientos.</p></td>
</tr>
<tr class="even">
<td><strong>Criterio de aceptación</strong></td>
<td>Pruebas automáticas en verde y comparación con compras reales de Access.</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RNF-11 | Respaldo y recuperación</strong></td>
</tr>
<tr class="even">
<td><strong>Categoría</strong></td>
<td>Disponibilidad</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Cumplido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>La información se puede recuperar ante un error o una falla.</td>
</tr>
<tr class="odd">
<td><strong>Requisitos</strong></td>
<td><p><strong>RNF-11.1</strong> Antes de cada migración de la base o de un script de corrección se saca un respaldo completo (pg_dump).</p>
<p><strong>RNF-11.2</strong> En producción se programa un respaldo diario automático, con copias guardadas fuera del servidor.</p>
<p><strong>RNF-11.3</strong> Se prueba periódicamente que un respaldo se puede restaurar.</p>
<p><strong>Verificado en producción (1-dic-2026):</strong> respaldo diario a las 23:00 en un bucket privado de DigitalOcean Spaces en otra región (ATL1), guardado 30 días; además los respaldos propios de la base administrada (7 días). Prueba de restauración completa: la base quedó idéntica. Antes de cada actualización se toma un respaldo manual.</p></td>
</tr>
<tr class="even">
<td><strong>Criterio de aceptación</strong></td>
<td>Restauración exitosa de un respaldo en un ambiente de prueba.</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RNF-12 | Disponibilidad y despliegue en la nube</strong></td>
</tr>
<tr class="even">
<td><strong>Categoría</strong></td>
<td>Disponibilidad</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Cumplido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>La aplicación está disponible para todos los puntos de compra en su horario de trabajo.</td>
</tr>
<tr class="odd">
<td><strong>Requisitos</strong></td>
<td><p><strong>RNF-12.1</strong> La aplicación se despliega en la nube, accesible desde cualquier punto de compra con internet.</p>
<p><strong>RNF-12.2</strong> Disponibilidad objetivo del 99 % en el horario de compras (meta propuesta, por confirmar).</p>
<p><strong>RNF-12.3</strong> Las actualizaciones se publican fuera del horario de compras.</p>
<p><strong>RNF-12.4</strong> Se sigue una lista de chequeo del servidor (HTTPS, variables de entorno, respaldos, monitoreo) antes de salir a producción.</p>
<p><strong>Cumplido (1-dic-2026):</strong> Droplet Ubuntu 24.04 en NYC3 con Docker (backend, web con Caddy y respaldo), PostgreSQL 18 administrado en la misma red privada y dominio compras.cafeoccidente.co con HTTPS automático. Los servicios se reinician solos; la prueba de reinicio del servidor fue correcta. Alertas de CPU (80 %), memoria (85 %), disco (80 %), caída del sitio y vencimiento del certificado.</p></td>
</tr>
<tr class="even">
<td><strong>Criterio de aceptación</strong></td>
<td>Lista de chequeo del servidor completa y aprobada.</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RNF-13 | Usabilidad y operación con teclado</strong></td>
</tr>
<tr class="even">
<td><strong>Categoría</strong></td>
<td>Usabilidad</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Cumplido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>El fiel puede trabajar rápido con el teclado, como en Access.</td>
</tr>
<tr class="odd">
<td><strong>Requisitos</strong></td>
<td><p><strong>RNF-13.1</strong> Enter avanza al siguiente campo y cada campo se valida al dar Enter o salir de él; el error sale de inmediato.</p>
<p><strong>RNF-13.2</strong> Todos los mensajes se cierran con Enter o Esc; en acciones irreversibles el foco inicial queda en «No» / «Cancelar».</p>
<p><strong>RNF-13.3</strong> Después de guardar una compra, el cursor vuelve al primer campo para la siguiente.</p>
<p><strong>RNF-13.4</strong> Las pantallas de registro que lo pidió el área se cierran al guardar (Conductores, Terceros, Caja y Empaque de Suministros).</p>
<p><strong>RNF-13.5</strong> Los mensajes de error dicen qué está mal y cómo corregirlo.</p></td>
</tr>
<tr class="even">
<td><strong>Criterio de aceptación</strong></td>
<td>Prueba a mano completa con el área usando solo el teclado.</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RNF-14 | Formato, idioma y zona horaria</strong></td>
</tr>
<tr class="even">
<td><strong>Categoría</strong></td>
<td>Usabilidad</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Cumplido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>La aplicación usa el formato colombiano.</td>
</tr>
<tr class="odd">
<td><strong>Requisitos</strong></td>
<td><p><strong>RNF-14.1</strong> Toda la interfaz está en español.</p>
<p><strong>RNF-14.2</strong> Fechas dd/mm/aaaa; plata con puntos de miles y sin decimales; los campos de plata muestran los puntos mientras se digita.</p>
<p><strong>RNF-14.3</strong> Los textos digitados se guardan en mayúsculas, excepto correo, contraseñas y usuario de ingreso.</p>
<p><strong>RNF-14.4</strong> Las fechas y horas se manejan en la hora de Colombia (America/Bogota).</p></td>
</tr>
<tr class="even">
<td><strong>Criterio de aceptación</strong></td>
<td>Revisión de pantallas, reportes y exportaciones.</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RNF-15 | Compatibilidad de navegadores y pantallas</strong></td>
</tr>
<tr class="even">
<td><strong>Categoría</strong></td>
<td>Compatibilidad</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Cumplido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>La aplicación funciona en los equipos de los puntos de compra.</td>
</tr>
<tr class="odd">
<td><strong>Requisitos</strong></td>
<td><p><strong>RNF-15.1</strong> Funciona en las versiones actuales de Google Chrome y Microsoft Edge.</p>
<p><strong>RNF-15.2</strong> Las pantallas y menús se ven completos, sin scroll innecesario, en resolución de 1366 × 768 o mayor.</p>
<p><strong>RNF-15.3</strong> La impresión de facturas, remisiones y reportes funciona desde el navegador.</p></td>
</tr>
<tr class="even">
<td><strong>Criterio de aceptación</strong></td>
<td>Prueba en Chrome y Edge a 1366 × 768.</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RNF-16 | Interoperabilidad (archivos de remesa y exportaciones)</strong></td>
</tr>
<tr class="even">
<td><strong>Categoría</strong></td>
<td>Interoperabilidad</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>En verificación</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Los archivos que se envían a otras áreas y sistemas se pueden cargar sin cambios.</td>
</tr>
<tr class="odd">
<td><strong>Requisitos</strong></td>
<td><p><strong>RNF-16.1</strong> Los cuatro archivos de la remesa (Genera Plano, Para Almacafé, Para Open y Para Operaciones) salen con el mismo formato, columnas, orden, separadores y formatos de fecha y número que los de Access.</p>
<p><strong>RNF-16.2</strong> Las exportaciones a Excel (.xlsx) y Word (.docx) conservan las columnas y totales del reporte en PDF.</p>
<p><strong>RNF-16.3</strong> La carga de cupos NESS acepta el archivo Excel con el formato acordado.</p></td>
</tr>
<tr class="even">
<td><strong>Criterio de aceptación</strong></td>
<td>Comparación byte a byte o columna a columna contra los archivos reales de Access y confirmación de las áreas que los reciben.</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RNF-17 | Calidad del código y pruebas</strong></td>
</tr>
<tr class="even">
<td><strong>Categoría</strong></td>
<td>Mantenibilidad</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Cumplido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>El código se mantiene fácil de cambiar y con pruebas.</td>
</tr>
<tr class="odd">
<td><strong>Requisitos</strong></td>
<td><p><strong>RNF-17.1</strong> Cada cambio pasa por integración continua: pruebas del backend y del frontend.</p>
<p><strong>RNF-17.2</strong> Análisis de SonarCloud en backend y frontend: cobertura del código nuevo de al menos 80 % y duplicación menor de 3 %.</p>
<p><strong>RNF-17.3</strong> Primero se escriben las pruebas del cambio y luego el código.</p>
<p><strong>RNF-17.4</strong> Las pruebas usan una base de prueba propia, nunca la base de trabajo.</p></td>
</tr>
<tr class="even">
<td><strong>Criterio de aceptación</strong></td>
<td>Ningún cambio se integra con la integración continua o Sonar en rojo.</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RNF-18 | Control de versiones y flujo de trabajo</strong></td>
</tr>
<tr class="even">
<td><strong>Categoría</strong></td>
<td>Mantenibilidad</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Cumplido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Los cambios se controlan y se pueden revisar.</td>
</tr>
<tr class="odd">
<td><strong>Requisitos</strong></td>
<td><p><strong>RNF-18.1</strong> El código está en Git con ramas develop (desarrollo) y main (producción); no se sube directo a develop.</p>
<p><strong>RNF-18.2</strong> Cada tarea se hace en su propia rama y se integra con un pull request revisado por el responsable.</p>
<p><strong>RNF-18.3</strong> Commits pequeños con mensajes en español.</p></td>
</tr>
<tr class="even">
<td><strong>Criterio de aceptación</strong></td>
<td>Historial del repositorio con pull requests aprobados.</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RNF-19 | Migración de datos desde Access</strong></td>
</tr>
<tr class="even">
<td><strong>Categoría</strong></td>
<td>Datos</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>En verificación</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>La información de Access pasa completa y correcta a la nueva base.</td>
</tr>
<tr class="odd">
<td><strong>Requisitos</strong></td>
<td><p><strong>RNF-19.1</strong> Un script migra cada punto de compra (migrar_punto.py) y se puede repetir.</p>
<p><strong>RNF-19.2</strong> Se comparan los conteos de cada tabla entre Access y la nueva base; las diferencias deben estar explicadas.</p>
<p><strong>RNF-19.3</strong> Los consecutivos continúan desde Access (facturas, remisiones y remesas; ej.: El Tambo sigue en TA0969).</p>
<p><strong>RNF-19.4</strong> Antes de la migración definitiva se saca respaldo y se valida con el área.</p></td>
</tr>
<tr class="even">
<td><strong>Criterio de aceptación</strong></td>
<td>Informe de conteos sin diferencias sin explicar y aprobación del área.</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RNF-20 | Cumplimiento DIAN y documentos soporte</strong></td>
</tr>
<tr class="even">
<td><strong>Categoría</strong></td>
<td>Legal</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Cumplido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>La facturación respeta la resolución DIAN de cada agencia.</td>
</tr>
<tr class="odd">
<td><strong>Requisitos</strong></td>
<td><p><strong>RNF-20.1</strong> El documento soporte usa el prefijo y el rango de la resolución vigente de la agencia.</p>
<p><strong>RNF-20.2</strong> El sistema avisa 10 días antes del vencimiento de la resolución y bloquea la facturación al vencer o al agotar el rango (RF-30).</p>
<p><strong>RNF-20.3</strong> La retención en la fuente se calcula con el porcentaje vigente sobre el acumulado diario (RF-16).</p></td>
</tr>
<tr class="even">
<td><strong>Criterio de aceptación</strong></td>
<td>Pruebas de alerta, bloqueo y numeración.</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RNF-21 | Seguridad de la infraestructura</strong></td>
</tr>
<tr class="even">
<td><strong>Categoría</strong></td>
<td>Seguridad</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Cumplido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>El servidor y la base de producción están cerrados a todo lo que no sea necesario.</td>
</tr>
<tr class="odd">
<td><strong>Requisitos</strong></td>
<td><p><strong>RNF-21.1</strong> SSH solo con llave (sin contraseñas ni root), desde las IP autorizadas en el firewall de DigitalOcean; el usuario de trabajo es «despliegue».</p>
<p><strong>RNF-21.2</strong> La base solo acepta conexiones del servidor web (fuentes de confianza) y siempre con SSL verificado (verify-full).</p>
<p><strong>RNF-21.3</strong> Usuarios de base separados y sin superusuario: dueño de la base para Flyway y usuario de la aplicación con permisos solo sobre filas.</p>
<p><strong>RNF-21.4</strong> Las claves viven solo en el servidor (.env.prod con permiso 600) y en el gestor de contraseñas de la empresa; nunca en el repositorio, chats ni capturas.</p>
<p><strong>RNF-21.5</strong> El servidor descarga el código con una llave de solo lectura y no puede subir cambios al repositorio. Actualizaciones de seguridad de Ubuntu automáticas.</p></td>
</tr>
<tr class="even">
<td><strong>Criterio de aceptación</strong></td>
<td>Escaneo de puertos con solo 22, 80 y 443; intento de SSH con contraseña o como root rechazado; conexión a la base desde otra IP rechazada.</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RNF-22 | Consulta de la base de producción</strong></td>
</tr>
<tr class="even">
<td><strong>Categoría</strong></td>
<td>Seguridad</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Cumplido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Las personas autorizadas pueden consultar la base con pgAdmin o DBeaver sin riesgo de dañar datos.</td>
</tr>
<tr class="odd">
<td><strong>Requisitos</strong></td>
<td><p><strong>RNF-22.1</strong> Rol de solo lectura «consulta»: lee todas las tablas, no puede insertar, modificar ni borrar, y no ve la contraseña cifrada ni el token de sesión de los usuarios.</p>
<p><strong>RNF-22.2</strong> Máximo 5 conexiones; una consulta se corta a los 2 minutos para no cargar la base de la web.</p>
<p><strong>RNF-22.3</strong> Se entra por un túnel SSH a través del servidor: la base no se abre a internet.</p></td>
</tr>
<tr class="even">
<td><strong>Criterio de aceptación</strong></td>
<td>Comprobación del rol: lee = t; escribe, modifica y borra = f; lee la clave = f.</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RNF-23 | Operación y continuidad</strong></td>
</tr>
<tr class="even">
<td><strong>Categoría</strong></td>
<td>Disponibilidad</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Cumplido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>El sistema se puede actualizar, respaldar y recuperar siguiendo procedimientos escritos.</td>
</tr>
<tr class="odd">
<td><strong>Requisitos</strong></td>
<td><p><strong>RNF-23.1</strong> Toda actualización pasa por Pull Request con CI en verde, se fusiona a main y se despliega con un script que toma el respaldo primero y comprueba Flyway, el arranque, HTTPS y la API.</p>
<p><strong>RNF-23.2</strong> El procedimiento de operación (accesos, actualizar, respaldar, restaurar, consultar) está en el Manual de operación y entrega.</p>
<p><strong>RNF-23.3</strong> Las cuentas (DigitalOcean, GitHub, Cloudflare) y sus claves están a nombre de la empresa.</p>
<p><strong>RNF-23.4</strong> Antes de cada cambio grande queda un punto de retorno del código (tags v1.0-antes-prefijos y v1.1-antes-contabilizado) y el script de despliegue compara una foto de las compras antes y después de las migraciones: si algo cambia, se detiene. Así se verificaron V39, V40 y V41 el 7-dic-2026 (compras idénticas).</p>
<p><strong>RNF-23.5</strong> Toda consulta SQL del backend usa parámetros; SonarCloud lo exige en cada Pull Request (Quality Gate de seguridad en A).</p></td>
</tr>
<tr class="even">
<td><strong>Criterio de aceptación</strong></td>
<td>Una persona de la empresa puede actualizar y restaurar siguiendo solo el manual.</td>
</tr>
</tbody>
</table>

# 4. Puntos pendientes

| **\#** | **Tema**            | **Detalle**                                                                                                 |
|--------|---------------------|-------------------------------------------------------------------------------------------------------------|
| **1**  | Archivos de remesa  | Confirmar con Operaciones, Open y Almacafé que los cuatro archivos cargan bien.                             |
| **2**  | Endurecimiento SSH  | Subir el índice de Lynis (hoy 60/100) y cambiar el acceso por IP a una VPN (Tailscale).                     |
| **3**  | Repositorio privado | Pasar el repositorio a privado y revisar el análisis de SonarCloud (gratis hasta 50.000 líneas en privado). |
| **4**  | Carga definitiva    | Verificar RNF-19 con la carga de la noche del 13 de diciembre de 2026.                                      |

# 5. Control de cambios

| **Versión** | **Cambio**                                                                                                                                                                     |
|-------------|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **1.0**     | Versión inicial (24 de noviembre de 2026), con los resultados de ZAP y k6.                                                                                                     |
| **1.1**     | 4 de diciembre de 2026: RNF-03, 05, 07, 11 y 12 pasan a Cumplido con las pruebas en producción; nuevos RNF-21 a RNF-23; pendientes actualizados; autor corregido y aprobación. |
| **1.2**     | 8 de diciembre de 2026: RNF-23.4 puntos de retorno y foto de las compras en cada despliegue; RNF-23.5 consultas con parámetros; la carga definitiva pasa al 13-dic.            |
