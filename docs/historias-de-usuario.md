**Historias de Usuario**

Sistema de Compras de Café — Migración de Access a aplicación web

*Cooperativa de Caficultores de Occidente de Nariño — Café Occidente*

| **Dato**                    | **Valor**                                                               |
|-----------------------------|-------------------------------------------------------------------------|
| **Versión**                 | 1.4                                                                     |
| **Fecha**                   | 8 de diciembre de 2026                                                  |
| **Elaborado por**           | Daniers Alexander Solarte Limas — Practicante de Ingeniería de Software |
| **Documento base**          | Especificación de Requerimientos Funcionales v1.7                       |
| **Revisado y aprobado por** | Juan Manuel — revisión visual (sin firma)                               |

# 1. Introducción

## 1.1 Propósito

Este documento presenta las historias de usuario del nuevo sistema web de compras de café de Café Occidente.

## 1.2 Estructura de cada historia

| **Elemento**                | **Contenido**                                                                     |
|-----------------------------|-----------------------------------------------------------------------------------|
| **ID**                      | HU-XX, consecutivo de la historia.                                                |
| **Épica**                   | Módulo funcional al que pertenece.                                                |
| **Origen**                  | Requerimiento(s) funcional(es) del que se deriva (RF-XX).                         |
| **Rol**                     | Rol del sistema que usa la funcionalidad.                                         |
| **Prioridad**               | Prioridad tomada del requerimiento de origen.                                     |
| **Historia**                | Como \[rol\], quiero \[acción\], para \[beneficio\].                              |
| **Criterios de aceptación** | Escenarios CA-n en formato Dado que / Cuando / Entonces, verificables en pruebas. |
| **Validaciones**            | Reglas cortas del formulario (campos automáticos, numéricos, no editables, etc.). |
| **Notas**                   | Aclaraciones y puntos por confirmar con el área de compras.                       |
| **Fórmulas**                | Cálculos de la historia con ejemplo numérico, cuando aplica.                      |

## 1.3 Roles

| **Rol**           | **Descripción**                                                                         |
|-------------------|-----------------------------------------------------------------------------------------|
| **Administrador** | Configura el sistema y puede operar en la agencia que seleccione con el botón Agencias. |
| **Usuario**       | Fiel de compra o comprador de una agencia (punto de compra).                            |
| **Operaciones**   | Solo publica anuncios de precios.                                                       |
| **Sistema**       | Cálculos y procesos automáticos que el sistema ejecuta sin intervención del usuario.    |

## 1.4 Convenciones

- Los parámetros (BaseCarga, TamMuestra, KgExcelso, FactorBase, PasillaRef, Costos, PorcAporte, PorcDescCoop, BaseRete, PorcRete, BasePasilla) se leen del Registro de Control de la agencia; ningún valor se escribe fijo en el código.

- Los Id de transacción siguen el formato PREFIJO DE AGENCIA + DÍGITO + CÓDIGO + CONSECUTIVO. Dígitos: 1 caja LF, 2 caja RP, 3 bancos RP, 4 bancos LF, 5 empaques usados, 6 empaques nuevos, 7 caja menor. Códigos: SUM (suministros), PRE (préstamo de empaques), CHQ (cheques girados), ING (ingresos de caja menor) y GAS (gastos de caja menor). Ej.: BU5SUM001. Cada pantalla lleva su propio consecutivo, así que los números nunca se repiten.

- Los ejemplos numéricos se toman de la hoja "Hoja1" del archivo FormulaFactorr.xlsx (punto de compra Ancuya).

- Los puntos por confirmar con el área se listan en la sección 5 y en la Especificación de Requerimientos Funcionales v1.5 (sección 5).

- En todas las historias aplican las convenciones de la v1.5 del RF: plata en pesos enteros sin decimales, fechas dd/mm/aaaa, puntos de miles al digitar, textos en mayúsculas (salvo correo y contraseñas), validación al dar Enter y mensajes que se cierran con Enter o Esc.

# 2. Épicas

| **Épica**                           | **Descripción**                                                                                                                        | **Historias**                     |
|-------------------------------------|----------------------------------------------------------------------------------------------------------------------------------------|-----------------------------------|
| **E1 — Seguridad y Administración** | Control de acceso, navegación, selección de agencia, parámetros por agencia, usuarios y agencias.                                      | HU-01 a HU-09, HU-66 a HU-68 (12) |
| **E2 — Anuncios de precios**        | Publicación de los anuncios de precios con factor y de pasilla.                                                                        | HU-10 a HU-12, HU-69 (4)          |
| **E3 — Compras**                    | Remesa generada con la remisión, compra de café seco, café verde y pasilla, liquidación, facturación, anulación, reportes y consultas. | HU-13 a HU-28, HU-70, HU-71 (18)  |
| **E4 — Compras a Futuro**           | Cupos por anuncio, compras anunciadas con productores, facturación contra saldo e informes.                                            | HU-29 a HU-35 (7)                 |
| **E5 — Suministros**                | Caja, cuenta corriente, cheques, empaques y caja menor del punto de compra.                                                            | HU-36 a HU-49 (14)                |
| **E6 — Vendedores y Terceros**      | Catalogación de terceros, consultas, reportes por beneficiario y cupos NESS.                                                           | HU-50 a HU-55, HU-63, HU-64 (8)   |
| **E7 — Inventarios y Remisión**     | Salida de café con remisión y remesa, reimpresión, anulación, desmarcar remesas viejas, reportes de inventario y conductores.          | HU-56 a HU-60, HU-73 (6)          |
| **E8 — Control y Auditoría**        | Alerta y bloqueo por resolución DIAN, historial de cambios y contabilizado.                                                            | HU-61, HU-62, HU-72 (3)           |
| **E9 — Manejo por año**             | Trabajo por año sin cierre ni borrado: filtro de año y saldos con toda la historia.                                                    | HU-65 (1)                         |

# 3. Índice de historias de usuario

| **ID**    | **Historia**                                                | **Épica** | **Origen**                           | **Prioridad** |
|-----------|-------------------------------------------------------------|-----------|--------------------------------------|---------------|
| **HU-01** | Ver solo las opciones de mi rol                             | E1        | RF-01, RF-05                         | Alta          |
| **HU-02** | Navegar los submenús de cada módulo                         | E1        | RF-10, RF-21, RF-27, RF-27.12, RF-28 | Alta          |
| **HU-03** | Conceder y retirar permisos temporales                      | E1        | RF-02                                | Alta          |
| **HU-04** | Consultar las tablas de información                         | E1        | RF-03                                | Alta          |
| **HU-05** | Habilitar y corregir una compra con errores                 | E1        | RF-04                                | Alta          |
| **HU-06** | Seleccionar la agencia de trabajo                           | E1        | RF-05.1                              | Alta          |
| **HU-07** | Configurar el Registro de Control de una agencia            | E1        | RF-06                                | Alta          |
| **HU-08** | Crear usuarios del sistema                                  | E1        | RF-07                                | Alta          |
| **HU-09** | Crear agencias                                              | E1        | RF-07                                | Alta          |
| **HU-10** | Publicar el anuncio de precios con factor                   | E2        | RF-08                                | Alta          |
| **HU-11** | Modificar precio, bonificación y pasilla por tipo de café   | E2        | RF-08                                | Alta          |
| **HU-12** | Publicar el anuncio de pasilla                              | E2        | RF-09                                | Alta          |
| **HU-13** | Generar la remesa al guardar la remisión                    | E3        | RF-11, RF-22.1                       | Alta          |
| **HU-14** | Descargar los archivos de la remesa                         | E3        | RF-12                                | Alta          |
| **HU-15** | Iniciar una compra de café seco con el anuncio vigente      | E3        | RF-13                                | Alta          |
| **HU-16** | Cargar los datos del vendedor por cédula                    | E3        | RF-13                                | Alta          |
| **HU-17** | Calcular la calidad de la muestra                           | E3        | RF-14                                | Alta          |
| **HU-18** | Calcular el valor del kilo y el valor bruto                 | E3        | RF-14                                | Alta          |
| **HU-19** | Aplicar descuentos y obtener el neto a pagar                | E3        | RF-15                                | Alta          |
| **HU-20** | Aplicar la retención en la fuente acumulada del día         | E3        | RF-16                                | Alta          |
| **HU-21** | Registrar las formas de pago                                | E3        | RF-17                                | Alta          |
| **HU-22** | Guardar la compra y generar las facturas                    | E3        | RF-18                                | Alta          |
| **HU-23** | Registrar una compra de café verde                          | E3        | RF-19                                | Alta          |
| **HU-24** | Registrar una compra de pasilla                             | E3        | RF-20                                | Alta          |
| **HU-25** | Anular una compra                                           | E3        | RF-23                                | Alta          |
| **HU-26** | Generar el reporte de compras por anuncio                   | E3        | RF-24                                | Alta          |
| **HU-27** | Consultar compras por rango de fechas                       | E3        | RF-25                                | Alta          |
| **HU-28** | Consultar el detalle de una compra y reimprimir su factura  | E3        | RF-26                                | Alta          |
| **HU-29** | Asignar cupo a un anuncio                                   | E4        | RF-21.1                              | Alta          |
| **HU-30** | Facturar una compra con anuncio con cupo                    | E4        | RF-21.2                              | Alta          |
| **HU-31** | Ver las compras a futuro de hoy (Anunciadas de Hoy)         | E4        | RF-21.3                              | Alta          |
| **HU-32** | Registrar una compra a futuro con un productor              | E4        | RF-21.4                              | Alta          |
| **HU-33** | Facturar las entregas de una compra anunciada               | E4        | RF-21.5                              | Alta          |
| **HU-34** | Generar el informe de un anuncio a futuro                   | E4        | RF-21.6                              | Alta          |
| **HU-35** | Generar el informe de saldo de un anuncio                   | E4        | RF-21.7                              | Alta          |
| **HU-36** | Registrar un suministro de efectivo a caja                  | E5        | RF-27.1                              | Alta          |
| **HU-37** | Consultar el movimiento de caja                             | E5        | RF-27.2                              | Alta          |
| **HU-38** | Generar la relación de cheques nuevos                       | E5        | RF-27.3                              | Alta          |
| **HU-39** | Consultar cheques por rango de fechas                       | E5        | RF-27.4                              | Alta          |
| **HU-40** | Consultar movimientos por forma de pago                     | E5        | RF-27.5                              | Alta          |
| **HU-41** | Registrar el suministro de empaques al fiel                 | E5        | RF-27.6                              | Alta          |
| **HU-42** | Registrar el préstamo de empaques a un caficultor           | E5        | RF-27.7                              | Alta          |
| **HU-43** | Consultar el movimiento de empaques                         | E5        | RF-27.8                              | Alta          |
| **HU-44** | Ingresar los suministros de Tesorería a la cuenta corriente | E5        | RF-27.9                              | Alta          |
| **HU-45** | Registrar un cheque girado                                  | E5        | RF-27.10                             | Alta          |
| **HU-46** | Consultar el movimiento de la cuenta corriente              | E5        | RF-27.11                             | Alta          |
| **HU-47** | Ingresar recursos a la caja menor                           | E5        | RF-27.12, RF-27.12.1                 | Alta          |
| **HU-48** | Registrar un gasto de caja menor                            | E5        | RF-27.12, RF-27.12.2                 | Alta          |
| **HU-49** | Consultar el movimiento de caja menor                       | E5        | RF-27.12.3                           | Alta          |
| **HU-50** | Catalogar un tercero persona natural                        | E6        | RF-28.1                              | Alta          |
| **HU-51** | Catalogar un tercero persona jurídica                       | E6        | RF-28.1                              | Alta          |
| **HU-52** | Generar el reporte de ventas de un beneficiario             | E6        | RF-28.2                              | Alta          |
| **HU-53** | Consultar la información de los terceros                    | E6        | RF-28.3                              | Alta          |
| **HU-54** | Actualizar los cupos NESS desde un archivo Excel            | E6        | RF-28.4                              | Alta          |
| **HU-55** | Consultar los cupos NESS                                    | E6        | RF-28.5                              | Alta          |
| **HU-56** | Registrar una salida de café (remisión)                     | E7        | RF-22.1, RF-11                       | Alta          |
| **HU-57** | Reimprimir y anular una remisión                            | E7        | RF-22.2                              | Alta          |
| **HU-58** | Desmarcar una remesa antigua sin remisión                   | E7        | RF-22.2                              | Media         |
| **HU-59** | Consultar el inventario por especial o por código           | E7        | RF-22.3                              | Media         |
| **HU-60** | Registrar o actualizar un conductor                         | E7        | RF-22.4                              | Media         |
| **HU-61** | Recibir la alerta de vencimiento de la resolución DIAN      | E8        | RF-30                                | Alta          |
| **HU-62** | Consultar el historial de cambios                           | E8        | RF-31                                | Media         |
| **HU-63** | Generar el informe de ventas de beneficiario por fechas     | E6        | RF-28.2.1                            | Media         |
| **HU-64** | Consultar los saldos de cupos NESS                          | E6        | RF-28.5                              | Media         |
| **HU-65** | Trabajar por año sin cierre                                 | E9        | RF-32                                | Alta          |
| **HU-66** | Editar y eliminar usuarios                                  | E1        | RF-07                                | Alta          |
| **HU-67** | Trabajar en varias agencias                                 | E1        | RF-34                                | Alta          |
| **HU-68** | Ver la contraseña que escribo                               | E1        | RF-07                                | Media         |
| **HU-69** | Aplicar un valor a todos los tipos de café                  | E2        | RF-08                                | Alta          |
| **HU-70** | Simular una compra                                          | E3        | RF-33                                | Media         |
| **HU-71** | Seguir trabajando con lo migrado de Access                  | E3        | RF-35                                | Alta          |
| **HU-72** | Generar el contabilizado                                    | E8        | RF-29                                | Alta          |
| **HU-73** | Remisión y anuncio con las iniciales del punto              | E7        | RF-08, RF-11, RF-12                  | Alta          |

# 4. Historias de usuario

## E1 — Seguridad y Administración

Control de acceso, navegación, selección de agencia, parámetros por agencia, usuarios y agencias.

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-01 │ Ver solo las opciones de mi rol</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E1 — Seguridad y Administración</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-01, RF-05</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador, Usuario, Operaciones</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> usuario del sistema, <strong>quiero</strong> ver en el menú principal solo las opciones permitidas para mi rol, <strong>para</strong> trabajar únicamente con lo que me corresponde.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Administrador</strong></p>
<blockquote>
<p><strong>Dado que</strong> el Administrador inició sesión</p>
<p><strong>Cuando</strong> abre el menú principal</p>
<p><strong>Entonces</strong> ve todas las opciones, incluidas las exclusivas de su rol: Agencias, Permisos, Acceso a tablas, Menú Habilitación, Registro de Control y Usuarios.</p>
</blockquote>
<p><strong>CA-2. Usuario</strong></p>
<blockquote>
<p><strong>Dado que</strong> un Usuario inició sesión</p>
<p><strong>Cuando</strong> abre el menú principal</p>
<p><strong>Entonces</strong> no ve las opciones exclusivas del Administrador, sí ve Compras, y solo puede consultar y registrar información de la agencia a la que está asignado.</p>
</blockquote>
<p><strong>CA-3. Operaciones</strong></p>
<blockquote>
<p><strong>Dado que</strong> un usuario con rol Operaciones inició sesión</p>
<p><strong>Cuando</strong> abre el menú principal</p>
<p><strong>Entonces</strong> solo ve la opción Actualizar Anuncios.</p>
</blockquote>
<p><strong>CA-4. Permiso temporal</strong></p>
<blockquote>
<p><strong>Dado que</strong> el Administrador le concedió a un Usuario un permiso temporal a una pantalla restringida (HU-03)</p>
<p><strong>Cuando</strong> el Usuario abre el menú</p>
<p><strong>Entonces</strong> puede ver y usar esa pantalla mientras el permiso esté vigente.</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>El menú principal tiene las opciones: Agencias, Registro de Control, Usuarios, Actualizar Anuncios, Compras, Suministros, Vendedores, Contabilizado y Volver Acceso Principal.</p></li>
<li><p>"Volver Acceso Principal" regresa a la pantalla de acceso inicial del sistema.</p></li>
</ul></td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-02 │ Navegar los submenús de cada módulo</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E1 — Seguridad y Administración</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-10, RF-21, RF-27, RF-27.12, RF-28</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> Administrador o Usuario, <strong>quiero</strong> entrar a cada módulo y ver sus opciones, <strong>para</strong> llegar rápido a la pantalla que necesito.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Menú de Compras</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario está en el menú principal</p>
<p><strong>Cuando</strong> entra a Compras</p>
<p><strong>Entonces</strong> ve: Genera Remesa, Compras Café Seco, Compras Café Verde, Compra Pasilla, Compras a Futuro, Inventarios, Anular Documento, Generar Reporte Anuncio, Consulta compras por fecha y Consultar Compras.</p>
</blockquote>
<p><strong>CA-2. Menú de Compras a Futuro</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario está en el menú de Compras</p>
<p><strong>Cuando</strong> entra a Compras a Futuro</p>
<p><strong>Entonces</strong> ve: Asignar Cupo a Anuncios, Facturar Anuncios con Cupos, Anunciadas Hoy, Ingresar Compras a Futuro, Facturar Compras Anunciadas, Generar Informe Anuncios a Futuro, Generar Informe Saldo Anuncios y Volver al Panel de Control Compras, que regresa al menú de Compras.</p>
</blockquote>
<p><strong>CA-3. Menú de Suministros</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario está en el menú principal</p>
<p><strong>Cuando</strong> entra a Suministros</p>
<p><strong>Entonces</strong> ve: Registrar Suministro Efectivo, Informe Caja, Relación Cheques, Rel Cheques Especial, Rel Formas de Pago, Suministro Empaques, Préstamo Empaques, Informe Empaques, Ingresar Suministros, Cheques Girados, Informe Suministros RP, Informe Suministros LF y Caja Menor.</p>
</blockquote>
<p><strong>CA-4. Menú de Caja Menor</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario está en el menú de Suministros</p>
<p><strong>Cuando</strong> entra a Caja Menor</p>
<p><strong>Entonces</strong> ve: Ingresar Suministros Caja Menor, Registrar Gastos Caja Menor e Informe Caja Menor.</p>
</blockquote>
<p><strong>CA-5. Menú de Vendedores</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario está en el menú principal</p>
<p><strong>Cuando</strong> entra a Vendedores</p>
<p><strong>Entonces</strong> ve: Catalogar Terceros (antes "Ingresar Vendedores"), Genera Inf Ventas Benef, Consultar Asociados, Actualiza Cupos NESS y Consulta Cupos Ness.</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>Inf Ventas Benef por Fechas, Actualizar Vendedores y Consulta Saldos Cupos Ness del sistema actual no se migran.</p></li>
<li><p>Actualiza Cupos NESS solo aparece para el Administrador (ver HU correspondiente).</p></li>
</ul></td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-03 │ Conceder y retirar permisos temporales</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E1 — Seguridad y Administración</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-02</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> Administrador, <strong>quiero</strong> dar a un usuario acceso temporal a pantallas específicas y quitárselo cuando ya no lo necesite, <strong>para</strong> atender necesidades puntuales sin cambiar su rol.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Ver pantallas</strong></p>
<blockquote>
<p><strong>Dado que</strong> el Administrador está en Permisos</p>
<p><strong>Cuando</strong> abre la pantalla</p>
<p><strong>Entonces</strong> el sistema muestra la lista de todas las pantallas existentes en la aplicación.</p>
</blockquote>
<p><strong>CA-2. Conceder permiso</strong></p>
<blockquote>
<p><strong>Dado que</strong> el Administrador seleccionó un usuario y una o varias pantallas</p>
<p><strong>Cuando</strong> guarda el permiso</p>
<p><strong>Entonces</strong> el usuario puede ver esas pantallas, y el permiso queda activo hasta que el Administrador lo retire.</p>
</blockquote>
<p><strong>CA-3. Retirar permiso</strong></p>
<blockquote>
<p><strong>Dado que</strong> un usuario tiene un permiso vigente</p>
<p><strong>Cuando</strong> el Administrador lo retira manualmente</p>
<p><strong>Entonces</strong> el usuario vuelve a su acceso normal según su rol.</p>
</blockquote></td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-04 │ Consultar las tablas de información</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E1 — Seguridad y Administración</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-03</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> Administrador, <strong>quiero</strong> consultar el contenido de las tablas donde se guarda la información, <strong>para</strong> revisar cómo se está manejando la información de la agencia.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Listar tablas</strong></p>
<blockquote>
<p><strong>Dado que</strong> el Administrador está en Acceso a tablas</p>
<p><strong>Cuando</strong> abre la pantalla</p>
<p><strong>Entonces</strong> el sistema lista las tablas de información disponibles para consulta.</p>
</blockquote>
<p><strong>CA-2. Consultar una tabla</strong></p>
<blockquote>
<p><strong>Dado que</strong> el Administrador eligió una tabla</p>
<p><strong>Cuando</strong> la abre</p>
<p><strong>Entonces</strong> ve la información de la agencia seleccionada en el botón Agencias, en modo de solo lectura.</p>
</blockquote>
<p><strong>CA-3. Buscar y ordenar</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario abrió una tabla</p>
<p><strong>Cuando</strong> escribe en Buscar o da clic en un encabezado</p>
<p><strong>Entonces</strong> el sistema filtra en todas las columnas u ordena por esa columna y muestra «Registro X de N»; no hay fila de filtros ni se puede editar nada.</p>
</blockquote>
<p><strong>CA-4. Usuario con permiso</strong></p>
<blockquote>
<p><strong>Dado que</strong> un Usuario tiene el permiso Acceso a Tablas</p>
<p><strong>Cuando</strong> abre la pantalla</p>
<p><strong>Entonces</strong> solo ve las tablas que tienen agencia y solo las filas de su agencia; no ve Usuarios, Permisos ni Historial.</p>
</blockquote>
<p><strong>CA-5. Año de la compra</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario abre una tabla de compras</p>
<p><strong>Cuando</strong> revisa sus columnas</p>
<p><strong>Entonces</strong> ve la columna «anio», calculada por el sistema a partir de la fecha de compra.</p>
</blockquote></td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-05 │ Habilitar y corregir una compra con errores</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E1 — Seguridad y Administración</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-04</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador, Usuario (fiel de compra)</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> Administrador, <strong>quiero</strong> habilitar a un fiel de compra para que corrija una compra que registró con errores, <strong>para</strong> que la información quede bien en todas las tablas y se sepa que fue corregida.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Habilitar corrección</strong></p>
<blockquote>
<p><strong>Dado que</strong> un fiel se equivocó al registrar una compra</p>
<p><strong>Cuando</strong> el Administrador le habilita la corrección en el Menú Habilitación</p>
<p><strong>Entonces</strong> el fiel puede abrir el formulario de corrección.</p>
</blockquote>
<p><strong>CA-2. Cargar la compra</strong></p>
<blockquote>
<p><strong>Dado que</strong> el fiel tiene la corrección habilitada</p>
<p><strong>Cuando</strong> abre el formulario de corrección y selecciona la compra</p>
<p><strong>Entonces</strong> el formulario, similar al de Compras, se carga con todos los valores de la compra tomados de Caja y de todas las tablas donde se guardó.</p>
</blockquote>
<p><strong>CA-3. Guardar la corrección</strong></p>
<blockquote>
<p><strong>Dado que</strong> el fiel modificó los valores de la compra</p>
<p><strong>Cuando</strong> guarda</p>
<p><strong>Entonces</strong> el sistema actualiza la compra en COMPRAS, INVENTARIO, CAJA y SUMINISTROS, y la marca con el indicador "Corregido" para efectos de auditoría.</p>
</blockquote>
<p><strong>CA-4. Antes y después</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario busca una factura en Corregir Compra</p>
<p><strong>Cuando</strong> cambia, por ejemplo, Kilos Brutos y guarda</p>
<p><strong>Entonces</strong> el sistema recalcula con los precios del anuncio original, la factura conserva su número y el Historial guarda el antes y el después.</p>
</blockquote>
<p><strong>CA-5. Compra que no se corrige</strong></p>
<blockquote>
<p><strong>Dado que</strong> la compra está anulada o ya salió en una remisión</p>
<p><strong>Cuando</strong> intenta corregirla</p>
<p><strong>Entonces</strong> el sistema no lo permite.</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>Solo el Administrador puede habilitar la corrección.</p></li>
</ul></td>
</tr>
<tr class="odd">
<td><strong>Tablas afectadas</strong></td>
<td>COMPRAS, INVENTARIO, CAJA, SUMINISTROS</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-06 │ Seleccionar la agencia de trabajo</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E1 — Seguridad y Administración</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-05.1</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> Administrador, <strong>quiero</strong> elegir desde el menú principal la agencia en la que voy a trabajar, <strong>para</strong> operar el sistema como si fuera esa agencia sin tener que elegirla en cada pantalla.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Elegir agencia</strong></p>
<blockquote>
<p><strong>Dado que</strong> el Administrador está en el menú principal</p>
<p><strong>Cuando</strong> usa el botón Agencias y elige una agencia de la lista desplegable</p>
<p><strong>Entonces</strong> esa agencia queda como su agencia de trabajo en todas las pantallas: compras, suministros, consultas, reportes y demás.</p>
</blockquote>
<p><strong>CA-2. Campo no editable</strong></p>
<blockquote>
<p><strong>Dado que</strong> el Administrador tiene una agencia seleccionada</p>
<p><strong>Cuando</strong> abre cualquier pantalla</p>
<p><strong>Entonces</strong> el campo Agencia muestra el nombre de esa agencia sin poder editarlo, igual que para el Usuario.</p>
</blockquote>
<p><strong>CA-3. Cambiar de agencia</strong></p>
<blockquote>
<p><strong>Dado que</strong> el Administrador quiere trabajar en otra agencia</p>
<p><strong>Cuando</strong> vuelve al menú principal y elige otra en el botón Agencias</p>
<p><strong>Entonces</strong> las pantallas pasan a trabajar con la nueva agencia.</p>
</blockquote>
<p><strong>CA-4. Inicio de sesión</strong></p>
<blockquote>
<p><strong>Dado que</strong> el Administrador ya había usado una agencia</p>
<p><strong>Cuando</strong> inicia sesión de nuevo</p>
<p><strong>Entonces</strong> el sistema selecciona automáticamente la última agencia que usó.</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>El botón Agencias solo aparece para el Administrador.</p></li>
<li><p>No aplica a Registro de Control, que conserva su propia lista desplegable de agencias.</p></li>
</ul></td>
</tr>
<tr class="odd">
<td><strong>Tablas afectadas</strong></td>
<td>USUARIOS (última agencia usada), AGENCIAS (lectura)</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-07 │ Configurar el Registro de Control de una agencia</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E1 — Seguridad y Administración</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-06</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> Administrador, <strong>quiero</strong> configurar los parámetros de operación y cálculo de cada agencia, <strong>para</strong> que las fórmulas y documentos de cada punto de compra usen sus propios valores.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Seleccionar agencia</strong></p>
<blockquote>
<p><strong>Dado que</strong> el Administrador está en Registro de Control</p>
<p><strong>Cuando</strong> elige una agencia en la lista desplegable</p>
<p><strong>Entonces</strong> el campo Punto de Compra se llena automáticamente y se cargan los parámetros de esa agencia.</p>
</blockquote>
<p><strong>CA-2. Guardar parámetros</strong></p>
<blockquote>
<p><strong>Dado que</strong> el Administrador modificó los parámetros</p>
<p><strong>Cuando</strong> guarda</p>
<p><strong>Entonces</strong> la información queda en la tabla REGISTRO_CONTROL, con un registro por agencia, y los nuevos valores se aplican de inmediato a la agencia y a todos los cálculos posteriores.</p>
</blockquote>
<p><strong>CA-3. Validación numérica</strong></p>
<blockquote>
<p><strong>Dado que</strong> el Administrador está en un campo numérico</p>
<p><strong>Cuando</strong> intenta escribir letras</p>
<p><strong>Entonces</strong> el sistema no lo permite.</p>
</blockquote>
<p><strong>CA-4. Porcentaje de retención</strong></p>
<blockquote>
<p><strong>Dado que</strong> el Administrador edita el Registro de Control</p>
<p><strong>Cuando</strong> digita un Porcentaje Rete Fuente de 5</p>
<p><strong>Entonces</strong> el sistema no guarda: «El porcentaje de retención en la fuente debe estar entre 0 y 3 % (ejemplo: 0,5)».</p>
</blockquote>
<p><strong>CA-5. Pesos de café verde</strong></p>
<blockquote>
<p><strong>Dado que</strong> el Administrador digita los valores de café verde</p>
<p><strong>Cuando</strong> Peso Tot Alm supera la muestra o Peso Tot Pasilla supera Peso Tot Alm</p>
<p><strong>Entonces</strong> el sistema no guarda y dice qué valor está mal.</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>Campos numéricos (solo números): Núm Registro Control, Factor Base, Base Rete Fuente, Base Carga, Porcentaje Rete Fuente, Base Pasilla y % Kg de Pasilla Promedio.</p></li>
<li><p>Valores de café verde: Peso Tot Alm (ej.: 140), Peso Tot Pasilla (ej.: 12,5), Peso Alm Sana (ej.: 186,18), Pr Alm Sana y Pr_AlmDefec. Estos valores se cargan solos en Compras Café Verde (HU-23).</p></li>
<li><p>Otros campos: Prefijo, Costos (por kilo), Tamaño Muestra, Kg de Excelso, Porcentaje Café Verde, Umbral Cafés Especiales, Porc Aportes Asociados, Porc Desc Coop No Asoc, Fiel, Resol DIAN, Fecha Res, Desde Res, Hasta Res y Vigencia.</p></li>
<li><p>Punto de Compra no es editable.</p></li>
<li><p>Fecha Res es editable: es la fecha de expedición de la resolución DIAN, no la del día, y se guarda tal como se ingresa.</p></li>
<li><p>Ningún parámetro (125, 250, 70, 94, 0,8 %, etc.) se escribe fijo en el código: todos se leen de esta tabla.</p></li>
</ul></td>
</tr>
<tr class="odd">
<td><strong>Tablas afectadas</strong></td>
<td>REGISTRO_CONTROL</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-08 │ Crear usuarios del sistema</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E1 — Seguridad y Administración</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-07</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> Administrador, <strong>quiero</strong> crear usuarios con su rol y su agencia, <strong>para</strong> que cada persona entre al sistema con los accesos que le corresponden.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Crear usuario</strong></p>
<blockquote>
<p><strong>Dado que</strong> el Administrador está en Usuarios</p>
<p><strong>Cuando</strong> digita Usuario, Cédula y Contraseña, elige Rol y Agencia y guarda</p>
<p><strong>Entonces</strong> el usuario queda registrado en la tabla USUARIOS y también en TERCEROS.</p>
</blockquote>
<p><strong>CA-2. Contraseña insegura</strong></p>
<blockquote>
<p><strong>Dado que</strong> el Administrador está creando un usuario</p>
<p><strong>Cuando</strong> digita una contraseña de menos de 4 caracteres o sin combinar letras y números</p>
<p><strong>Entonces</strong> el sistema no permite guardar.</p>
</blockquote>
<p><strong>CA-3. Contraseña segura</strong></p>
<blockquote>
<p><strong>Dado que</strong> el Administrador crea un usuario</p>
<p><strong>Cuando</strong> digita una contraseña de menos de 8 caracteres o sin letras y números</p>
<p><strong>Entonces</strong> el sistema no lo crea: «La contraseña debe tener mínimo 8 caracteres y combinar letras y números.»</p>
</blockquote>
<p><strong>CA-4. Editar arriba</strong></p>
<blockquote>
<p><strong>Dado que</strong> el Administrador está en la lista de usuarios</p>
<p><strong>Cuando</strong> da Editar en un usuario</p>
<p><strong>Entonces</strong> el cuadro de edición aparece arriba, la pantalla sube sola y el cursor queda en el primer campo; Guardar o Cancelar vuelven a la vista normal.</p>
</blockquote>
<p><strong>CA-5. Desbloquear</strong></p>
<blockquote>
<p><strong>Dado que</strong> un usuario quedó bloqueado por 5 intentos fallidos</p>
<p><strong>Cuando</strong> el Administrador da Desbloquear</p>
<p><strong>Entonces</strong> el usuario puede volver a ingresar.</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>El Rol se elige de una lista: Administrador, Usuario u Operaciones.</p></li>
<li><p>La Agencia se elige de la lista desplegable.</p></li>
<li><p>La Cédula solo acepta números y se guarda en USUARIOS y en TERCEROS, para validarla en las pantallas de Suministros.</p></li>
<li><p>No hay autorregistro: solo el Administrador crea usuarios.</p></li>
</ul></td>
</tr>
<tr class="odd">
<td><strong>Tablas afectadas</strong></td>
<td>USUARIOS, TERCEROS</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-09 │ Crear agencias</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E1 — Seguridad y Administración</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-07</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> Administrador, <strong>quiero</strong> crear una agencia nueva desde la pantalla de Usuarios, <strong>para</strong> poder asignarle usuarios sin salir de la pantalla.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Crear agencia</strong></p>
<blockquote>
<p><strong>Dado que</strong> el Administrador está en Usuarios</p>
<p><strong>Cuando</strong> usa la opción Crear agencia y guarda</p>
<p><strong>Entonces</strong> la agencia queda disponible de inmediato en la lista desplegable de agencias.</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>Crear agencia es opcional: no es obligatoria para crear un usuario.</p></li>
</ul></td>
</tr>
<tr class="odd">
<td><strong>Tablas afectadas</strong></td>
<td>AGENCIAS</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-66 │ Editar y eliminar usuarios</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E1 — Seguridad y Administración</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-07</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> Administrador, <strong>quiero</strong> corregir todos los datos de un usuario y eliminar los que se crearon por error, <strong>para</strong> mantener la lista de usuarios limpia sin perder la trazabilidad.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Corregir datos</strong></p>
<blockquote>
<p><strong>Dado que</strong> el Administrador abre Editar en un usuario</p>
<p><strong>Cuando</strong> cambia la cédula, los nombres, el rol, la agencia o la contraseña y da Guardar</p>
<p><strong>Entonces</strong> el usuario queda actualizado, los nombres cambian en todo el sistema y el cambio queda en el Historial.</p>
</blockquote>
<p><strong>CA-2. Eliminar sin registros</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario no tiene compras ni otros registros</p>
<p><strong>Cuando</strong> el Administrador da Eliminar y confirma</p>
<p><strong>Entonces</strong> el usuario se elimina y el Historial guarda la acción ELIMINAR.</p>
</blockquote>
<p><strong>CA-3. Eliminar con registros</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario ya tiene registros</p>
<p><strong>Cuando</strong> el Administrador da Eliminar</p>
<p><strong>Entonces</strong> el sistema responde «Este usuario tiene registros: desactívelo en lugar de eliminarlo» y no borra nada.</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><p><strong>•</strong> Aviso fijo al editar: editar es para corregir datos; si lo va a usar otra persona, se desactiva y se crea uno nuevo.</p>
<p><strong>•</strong> Nueva contraseña vacía no cambia la contraseña.</p>
<p><strong>•</strong> Desbloquear solo quita el bloqueo por intentos fallidos; Desactivar impide entrar.</p></td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-67 │ Trabajar en varias agencias</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E1 — Seguridad y Administración</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-34</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> fiel de compra que rota entre puntos, <strong>quiero</strong> elegir al entrar en qué agencia trabajo hoy, <strong>para</strong> que todo lo que registre quede en esa agencia.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Asignar agencias</strong></p>
<blockquote>
<p><strong>Dado que</strong> el Administrador crea o edita un usuario</p>
<p><strong>Cuando</strong> marca agencias en «También trabaja en» y guarda</p>
<p><strong>Entonces</strong> la lista de usuarios muestra todas sus agencias.</p>
</blockquote>
<p><strong>CA-2. Elegir al entrar</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario tiene más de una agencia</p>
<p><strong>Cuando</strong> escribe usuario y contraseña</p>
<p><strong>Entonces</strong> el sistema pregunta «¿En qué agencia trabaja hoy?» con solo sus agencias y entra a la elegida.</p>
</blockquote>
<p><strong>CA-3. Una sola agencia</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario tiene una sola agencia</p>
<p><strong>Cuando</strong> ingresa</p>
<p><strong>Entonces</strong> entra directo, sin pregunta.</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><p><strong>•</strong> El servidor valida la agencia elegida en cada operación.</p>
<p><strong>•</strong> Para cambiar de agencia se cierra sesión y se vuelve a entrar.</p></td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-68 │ Ver la contraseña que escribo</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E1 — Seguridad y Administración</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-07</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Media</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> usuario, <strong>quiero</strong> ver la contraseña que estoy escribiendo, <strong>para</strong> no equivocarme y no bloquear mi cuenta.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Mostrar y ocultar</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario escribe una contraseña en el login o en Usuarios</p>
<p><strong>Cuando</strong> da clic en el ojo</p>
<p><strong>Entonces</strong> la contraseña se muestra; con otro clic se vuelve a ocultar.</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><strong>•</strong> La contraseña tiene mínimo 10 caracteres, letras y números, y no puede ser el usuario ni la cédula.</td>
</tr>
</tbody>
</table>

## E2 — Anuncios de precios

Publicación de los anuncios de precios con factor y de pasilla.

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-10 │ Publicar el anuncio de precios con factor</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E2 — Anuncios de precios</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-08</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador, Operaciones</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> Administrador u Operaciones, <strong>quiero</strong> digitar un solo precio de carga que aplique a todos los tipos de café, <strong>para</strong> publicar el anuncio del día sin llenar tipo por tipo.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Publicar anuncio</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario está en Actualizar Anuncio con Factor</p>
<p><strong>Cuando</strong> selecciona el Fondo (RP / LF), digita el Pr Base Carg Perg Seco y guarda</p>
<p><strong>Entonces</strong> el sistema crea un anuncio por cada tipo de café con ese precio, y cada tipo conserva la bonificación (SobrePr Carga Esp) y el precio de pasilla que ya tenía configurados.</p>
</blockquote>
<p><strong>CA-2. Confirmación</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario guardó el anuncio</p>
<p><strong>Cuando</strong> termina el guardado</p>
<p><strong>Entonces</strong> el sistema muestra durante 3 segundos una pantalla con el mensaje "Anuncio actualizado".</p>
</blockquote>
<p><strong>CA-3. Disponible en agencias</strong></p>
<blockquote>
<p><strong>Dado que</strong> el anuncio quedó guardado</p>
<p><strong>Cuando</strong> una agencia va a registrar una compra</p>
<p><strong>Entonces</strong> el anuncio está disponible para todas las agencias, y el consecutivo de anuncio de cada agencia aumentó en 1 por cada tipo de café.</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>Al abrir, el cursor se ubica en el primer campo, Fondo.</p></li>
<li><p>No se avanza al siguiente campo si el actual no está diligenciado; con Enter se pasa al siguiente.</p></li>
<li><p>No se permite saltar campos con el mouse.</p></li>
</ul></td>
</tr>
<tr class="odd">
<td><strong>Tablas afectadas</strong></td>
<td>ANUNCIOS</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-11 │ Modificar precio, bonificación y pasilla por tipo de café</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E2 — Anuncios de precios</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-08</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador, Operaciones</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> Administrador u Operaciones, <strong>quiero</strong> modificar el precio de anuncio, la bonificación o el precio de pasilla de un tipo de café, <strong>para</strong> ajustar solo el tipo que cambia sin afectar los demás.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Abrir listado</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario está en Actualizar Anuncio con Factor</p>
<p><strong>Cuando</strong> presiona el botón Actualizar</p>
<p><strong>Entonces</strong> el sistema muestra el listado de tipos de café con su Especial, Pr Base Carg Perg Seco, SobrePr Carga Esp y Precio Pasilla.</p>
</blockquote>
<p><strong>CA-2. Modificar un tipo de café</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario eligió un tipo de café del listado</p>
<p><strong>Cuando</strong> cambia la bonificación, el precio de pasilla o el precio de anuncio y guarda</p>
<p><strong>Entonces</strong> se actualiza solo ese tipo de café, con el precio modificado o, si no lo cambió, con el precio del día.</p>
</blockquote>
<p><strong>CA-3. Confirmación</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario guardó los cambios</p>
<p><strong>Cuando</strong> termina el guardado</p>
<p><strong>Entonces</strong> el sistema muestra durante 3 segundos el mensaje "Anuncio actualizado".</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>En el listado son editables Pr Base Carg Perg Seco, SobrePr Carga Esp y Precio Pasilla. Especial es de lectura.</p></li>
<li><p>Los demás tipos de café no se modifican.</p></li>
</ul></td>
</tr>
<tr class="odd">
<td><strong>Tablas afectadas</strong></td>
<td>ANUNCIOS</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-12 │ Publicar el anuncio de pasilla</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E2 — Anuncios de precios</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-09</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador, Operaciones</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> Administrador u Operaciones, <strong>quiero</strong> publicar el anuncio de precios de pasilla, <strong>para</strong> que las agencias liquiden las compras de pasilla con el precio vigente.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Publicar anuncio</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario está en Actualizar Anuncio Pasilla</p>
<p><strong>Cuando</strong> digita Pr Base Carg Perg Seco y Pr Por Punto y guarda</p>
<p><strong>Entonces</strong> se muestra durante 3 segundos el mensaje "Anuncio actualizado", y el anuncio se guarda en ANUNCIOS y queda disponible para todas las agencias.</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>Al abrir, el cursor se ubica en el primer campo; no se avanza sin diligenciar el actual; Enter pasa al siguiente; no se saltan campos con el mouse.</p></li>
<li><p>Esta pantalla se mantiene como está: no aplica la actualización de todos los tipos de café.</p></li>
</ul></td>
</tr>
<tr class="odd">
<td><strong>Tablas afectadas</strong></td>
<td>ANUNCIOS</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-69 │ Aplicar un valor a todos los tipos de café</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E2 — Anuncios de precios</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-08</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador, Operaciones</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> responsable de los anuncios, <strong>quiero</strong> escribir una vez un valor y aplicarlo a todos los tipos de café, <strong>para</strong> no cambiarlos uno por uno.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Aplicar todos</strong></p>
<blockquote>
<p><strong>Dado que</strong> la lista de tipos está abierta en Actualizar Anuncio con Factor</p>
<p><strong>Cuando</strong> escribe 12.000 en «Aplicar todos» de Precio Pasilla</p>
<p><strong>Entonces</strong> se llena 12.000 en los tipos que tienen precio y los tipos en 0 no se tocan.</p>
</blockquote>
<p><strong>CA-2. Guardar todos</strong></p>
<blockquote>
<p><strong>Dado que</strong> cambió el valor de algunos tipos</p>
<p><strong>Cuando</strong> da Guardar todos</p>
<p><strong>Entonces</strong> se publica un anuncio solo por cada tipo que cambió.</p>
</blockquote>
<p><strong>CA-3. Sin cambios o doble clic</strong></p>
<blockquote>
<p><strong>Dado que</strong> no cambió nada, o el usuario da doble clic</p>
<p><strong>Cuando</strong> da Guardar todos</p>
<p><strong>Entonces</strong> no se publica nada repetido; sin cambios aparece «No hubo cambios: no se publicó ningún anuncio.»</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><p><strong>•</strong> Cada fila se puede seguir editando y guardando por separado.</p>
<p><strong>•</strong> Actualizar Anuncio Pasilla sigue igual.</p></td>
</tr>
</tbody>
</table>

## E3 — Compras

Remesas, compra de café seco, café verde y pasilla, liquidación, facturación, anulación, reportes y consultas.

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-13 │ Generar la remesa al guardar la remisión</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E3 — Compras</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-11, RF-22.1</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> Usuario, <strong>quiero</strong> que al guardar la remisión se genere su remesa con el mismo número, <strong>para</strong> enviar a Operaciones, Open y Almacafé la información de lo que sale sin hacer un paso aparte.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Mismo número</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario guarda una remisión en Registrar Salidas</p>
<p><strong>Cuando</strong> el sistema la registra</p>
<p><strong>Entonces</strong> genera la remesa con el mismo número prefijo del punto + 4 dígitos (ej.: TA0969), siguiendo la numeración de Access.</p>
</blockquote>
<p><strong>CA-2. Facturas completas</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario marcó facturas</p>
<p><strong>Cuando</strong> guarda la remisión</p>
<p><strong>Entonces</strong> cada factura sale completa, la remesa lleva sus kilos netos completos y esas facturas ya no aparecen como disponibles.</p>
</blockquote>
<p><strong>CA-3. Factura ya remesada</strong></p>
<blockquote>
<p><strong>Dado que</strong> una factura ya está en una remesa (incluidas las de Access)</p>
<p><strong>Cuando</strong> el usuario busca facturas para la remisión</p>
<p><strong>Entonces</strong> esa factura no aparece y el servidor la rechaza si se envía a mano.</p>
</blockquote>
<p><strong>CA-4. Empaques</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario está guardando la remisión</p>
<p><strong>Cuando</strong> deja o cambia la cantidad sugerida (suma de sacos) y elige NUEVO o USADO</p>
<p><strong>Entonces</strong> el sistema registra la salida de empaques con el número de la remisión y el detalle «Remisión».</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>Ya no existe la pantalla Genera Remesa.</p></li>
<li><p>El consecutivo es único por agencia para la remisión y su remesa.</p></li>
<li><p>No hay salidas parciales: la cantidad de cada factura no se puede cambiar.</p></li>
</ul></td>
</tr>
<tr class="odd">
<td><strong>Tablas afectadas</strong></td>
<td>INVENTARIO, COMPRAS, REMISIONES, REMESAS, EMPAQUES</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-14 │ Descargar los archivos de la remesa</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E3 — Compras</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-12</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Sistema</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> Usuario, <strong>quiero</strong> que al generar la remisión el sistema produzca los cuatro archivos de envío, <strong>para</strong> entregarlos a Operaciones y a los sistemas que los reciben.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Archivos generados</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario generó una remisión</p>
<p><strong>Cuando</strong> termina el proceso</p>
<p><strong>Entonces</strong> se generan: ParaOperaciones_&lt;remisión&gt;.xlsx, ParaOpen_&lt;remisión&gt;.xlsx, &lt;remisión&gt;.xlsx (GeneraPlano) y &lt;remisión&gt;.csv (antes ParaAlmacafé, ahora en texto plano CSV).</p>
</blockquote>
<p><strong>CA-2. Totales en ParaOperaciones</strong></p>
<blockquote>
<p><strong>Dado que</strong> se generó el archivo ParaOperaciones</p>
<p><strong>Cuando</strong> se revisa su contenido</p>
<p><strong>Entonces</strong> al final de las columnas Cantidad, KAS y PR_TOTAL aparecen sus sumatorias, y se agregan las columnas Vr_Kl_Remision y Factor_ponderado.</p>
</blockquote>
<p><strong>CA-3. Igual que Access</strong></p>
<blockquote>
<p><strong>Dado que</strong> se generaron los cuatro archivos</p>
<p><strong>Cuando</strong> Operaciones, Open o Almacafé los cargan</p>
<p><strong>Entonces</strong> los Excel se llaman con el número de remisión y el tipo de café (ParaOperacionesTA0970NESPRESSO - FTUSA.xlsx, ParaOpenTA0970NESPRESSO - FTUSA.xlsx, ParaAlmacafeTA0970NESPRESSO - FTUSA.xlsx) con el formato de Access, y el Genera Plano sale como GeneraPlanoTA0970NESPRESSO - FTUSA.csv separado por comas y sin encabezados; ParaOperaciones trae además los totales.</p>
</blockquote>
<p><strong>CA-4. Volver a descargar</strong></p>
<blockquote>
<p><strong>Dado que</strong> la remisión ya se guardó</p>
<p><strong>Cuando</strong> el usuario la busca en Reimprimir Remisión</p>
<p><strong>Entonces</strong> puede volver a descargar los cuatro archivos, uno por uno o con «Descargar las 4».</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>ParaOperaciones es el único archivo con totales y columnas adicionales.</p></li>
</ul></td>
</tr>
</tbody>
</table>

**Fórmulas — HU-14**

| **Concepto**         | **Fórmula**                                         | **Ejemplo numérico**             |
|----------------------|-----------------------------------------------------|----------------------------------|
| **pr_Base**          | Precio de la carga vigente al momento de la factura | —                                |
| **vrSprTtl**         | Sobreprecio por kilo × Total de kilos               | —                                |
| **SPR_Nest_Total**   | pr_Base sin el costo                                | —                                |
| **PR_Total**         | Total bruto antes de descuentos                     | —                                |
| **Vr_Kl_Remision**   | Σ PR_TOTAL ÷ Σ Cantidad                             | Sobre los totales de la remisión |
| **Factor_ponderado** | Σ KAS ÷ Σ Cantidad                                  | Sobre los totales de la remisión |

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-15 │ Iniciar una compra de café seco con el anuncio vigente</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E3 — Compras</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-13</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> fiel de compra, <strong>quiero</strong> que el encabezado de la compra se llene solo con la agencia, el anuncio y la factura, <strong>para</strong> registrar la compra rápido y sin errores de digitación.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Encabezado automático</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario abre Compras Café Seco</p>
<p><strong>Cuando</strong> el formulario carga</p>
<p><strong>Entonces</strong> la agencia es la del Usuario o, para el Administrador, la seleccionada en el botón Agencias (no editable), la Fecha es la del día y el campo Fondo aparece seleccionado para elegir entre RP y LF.</p>
</blockquote>
<p><strong>CA-2. Elegir tipo de café</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario eligió el Fondo</p>
<p><strong>Cuando</strong> selecciona el Especial</p>
<p><strong>Entonces</strong> se llenan Anuncio (consecutivo de anuncio de la agencia), Fecha Anuncio (fecha de publicación), Cod Prod (tabla PRODUCTO según el tipo), Precio Base Carga PC y Precio Pasilla del anuncio vigente.</p>
</blockquote>
<p><strong>CA-3. Número de factura</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario está registrando una compra</p>
<p><strong>Cuando</strong> el formulario asigna la factura</p>
<p><strong>Entonces</strong> el número es el prefijo de la agencia + el consecutivo de factura.</p>
</blockquote>
<p><strong>CA-4. Precio con que empezó</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario está llenando una compra</p>
<p><strong>Cuando</strong> el Administrador publica un anuncio nuevo de ese tipo de café</p>
<p><strong>Entonces</strong> la compra se guarda con el anuncio con que empezó; la siguiente toma el precio nuevo.</p>
</blockquote>
<p><strong>CA-5. Salir sin guardar</strong></p>
<blockquote>
<p><strong>Dado que</strong> el precio cambió mientras el usuario llenaba la compra</p>
<p><strong>Cuando</strong> intenta salir sin guardar</p>
<p><strong>Entonces</strong> el aviso dice «El precio de este tipo de café se actualizó. Si sale, la próxima compra tomará el precio nuevo. ¿Está seguro?».</p>
</blockquote>
<p><strong>CA-6. Sin anuncio hoy</strong></p>
<blockquote>
<p><strong>Dado que</strong> hoy no se publicó anuncio</p>
<p><strong>Cuando</strong> el usuario elige fondo y especial</p>
<p><strong>Entonces</strong> la compra toma el último anuncio vigente de la agencia, fondo y especial.</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>El consecutivo de anuncio es propio de cada agencia y aumenta en 1 cada vez que se publica un anuncio de ese tipo (ej.: de 23 pasa a 24).</p></li>
</ul></td>
</tr>
<tr class="odd">
<td><strong>Tablas afectadas</strong></td>
<td>REGISTRO_CONTROL, ANUNCIOS, PRODUCTO (lectura)</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-16 │ Cargar los datos del vendedor por cédula</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E3 — Compras</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-13</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> fiel de compra, <strong>quiero</strong> digitar solo la cédula del vendedor, <strong>para</strong> que sus datos se carguen solos.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Vendedor encontrado</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario está en una compra</p>
<p><strong>Cuando</strong> digita la cédula del vendedor</p>
<p><strong>Entonces</strong> el sistema consulta la tabla NESS y llena Cédula, Nombres y Apellidos, Programa, Cupo, Tipo, Dirección y Celular.</p>
</blockquote>
<p><strong>CA-2. Asociado o no asociado</strong></p>
<blockquote>
<p><strong>Dado que</strong> se cargaron los datos del vendedor</p>
<p><strong>Cuando</strong> el sistema identifica su tipo</p>
<p><strong>Entonces</strong> muestra "S" si es asociado o "C" si es caficultor no asociado.</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Tablas afectadas</strong></td>
<td>NESS (lectura)</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-17 │ Calcular la calidad de la muestra</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E3 — Compras</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-14</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Sistema</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> fiel de compra, <strong>quiero</strong> digitar los pesos de la muestra y que el sistema calcule merma, pasilla y factor, <strong>para</strong> conocer la calidad del café sin hacer cuentas a mano.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Merma y pasilla</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario digitó Peso Tot Alm y Peso Tot Pasilla</p>
<p><strong>Cuando</strong> confirma los campos</p>
<p><strong>Entonces</strong> el sistema calcula Porc Merma % y Porc Kg Pas %. Ej.: con 198,3 g y 7,1 g, la merma es 20,68 % y la pasilla 2,84 %.</p>
</blockquote>
<p><strong>CA-2. Factor</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario digitó Peso Alm Sana</p>
<p><strong>Cuando</strong> confirma el campo</p>
<p><strong>Entonces</strong> el sistema calcula el Factor y lo muestra con 2 decimales. Ej.: con 186,17 g, el valor calculado es 94,0001 y se muestra 94,00.</p>
</blockquote>
<p><strong>CA-3. Kilos netos</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario digitó Sacos, Kilos Brutos y Destare</p>
<p><strong>Cuando</strong> confirma</p>
<p><strong>Entonces</strong> el sistema calcula Kilos Netos = Kilos Brutos − Destare.</p>
</blockquote>
<p><strong>CA-4. Validar al momento</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario digita Peso Tot Alm</p>
<p><strong>Cuando</strong> da Enter con un valor mayor que la muestra o igual a 0</p>
<p><strong>Entonces</strong> el mensaje sale de inmediato y el cursor vuelve al campo.</p>
</blockquote>
<p><strong>CA-5. Destare</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario digita Kilos Brutos y Destare</p>
<p><strong>Cuando</strong> el Destare es mayor o igual que los Kilos Brutos</p>
<p><strong>Entonces</strong> el sistema rechaza: «El destare no puede ser mayor o igual que los Kilos Brutos».</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>Los campos de peso solo aceptan números.</p></li>
<li><p>TamMuestra y KgExcelso se leen del Registro de Control.</p></li>
<li><p>Los valores se muestran con 2 decimales, sin redondear: se cortan los decimales que sobran. Los cálculos internos usan el valor completo.</p></li>
</ul></td>
</tr>
</tbody>
</table>

**Fórmulas — HU-17**

| **Concepto**      | **Fórmula**                                  | **Ejemplo numérico**                |
|-------------------|----------------------------------------------|-------------------------------------|
| **Porc Merma %**  | (TamMuestra − PesoTotAlm) ÷ TamMuestra × 100 | (250 − 198,3) ÷ 250 × 100 = 20,68 % |
| **Porc Kg Pas %** | PesoTotPasilla ÷ TamMuestra × 100            | 7,1 ÷ 250 × 100 = 2,84 %            |
| **Factor**        | (TamMuestra × KgExcelso) ÷ PesoAlmSana       | 250 × 70 ÷ 186,17 = 94,00           |
| **Kilos Netos**   | KilosBrutos − Destare                        | —                                   |

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-18 │ Calcular el valor del kilo y el valor bruto</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E3 — Compras</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-14</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Sistema</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> fiel de compra, <strong>quiero</strong> que al confirmar el Castigo el sistema calcule el valor del kilo y el valor bruto, <strong>para</strong> liquidar la compra con el precio correcto según la calidad.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Disparo de cálculos</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario diligenció la muestra y los kilos</p>
<p><strong>Cuando</strong> digita el Castigo y presiona Enter</p>
<p><strong>Entonces</strong> el sistema calcula y muestra Vr. Kilo, Vr. Bruto, descuentos y Neto a Pagar.</p>
</blockquote>
<p><strong>CA-2. Precio por kilo</strong></p>
<blockquote>
<p><strong>Dado que</strong> el anuncio tiene precio de carga y bonificación</p>
<p><strong>Cuando</strong> el sistema calcula los precios</p>
<p><strong>Entonces</strong> obtiene Pr Sustentación, Bonificación y Precio Base por kilo. Ej.: 12.375,20 + 640,00 = 13.015,20.</p>
</blockquote>
<p><strong>CA-3. Valor del kilo</strong></p>
<blockquote>
<p><strong>Dado que</strong> ya están calculados el Factor, la pasilla y el Precio Base</p>
<p><strong>Cuando</strong> el sistema calcula el Vr. Kilo</p>
<p><strong>Entonces</strong> suma el término de factor y el término de pasilla. Ej.: 13.015,19 + (−235,56) = 12.779,63.</p>
</blockquote>
<p><strong>CA-4. Pasilla menor a la referencia</strong></p>
<blockquote>
<p><strong>Dado que</strong> la Pasilla Total Kg es menor que la pasilla de referencia</p>
<p><strong>Cuando</strong> se calcula el Vr. Kilo</p>
<p><strong>Entonces</strong> el término de pasilla es negativo y reduce el valor del kilo.</p>
</blockquote>
<p><strong>CA-5. Bonificación en cero</strong></p>
<blockquote>
<p><strong>Dado que</strong> el anuncio tiene bonificación 0</p>
<p><strong>Cuando</strong> se calcula el precio</p>
<p><strong>Entonces</strong> la Bonificación de la compra es 0.</p>
</blockquote>
<p><strong>CA-6. Castigo con valor positivo</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario está en el campo Castigo</p>
<p><strong>Cuando</strong> digita un valor positivo, por ejemplo 23</p>
<p><strong>Entonces</strong> el sistema lo registra como negativo (−23).</p>
</blockquote>
<p><strong>CA-7. Castigo vacío</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario está en el campo Castigo</p>
<p><strong>Cuando</strong> presiona Enter sin digitar valor</p>
<p><strong>Entonces</strong> el Castigo queda en 0 y se ejecutan los cálculos.</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>El Castigo se digita manualmente y no tiene fórmula. Solo acepta cero o valores negativos: no se aceptan valores positivos; si se digita uno, el sistema lo convierte en negativo.</p></li>
<li><p>BaseCarga, FactorBase, PasillaRef y Costos se leen del Registro de Control.</p></li>
<li><p>Vr. Bruto corresponde al valor del inventario de la compra.</p></li>
</ul></td>
</tr>
<tr class="odd">
<td><strong>Notas</strong></td>
<td>Pr Sustentación y Precio Base quedan según lo confirmado en el levantamiento: el costo se resta una sola vez, en el Precio Base Carga PC.</td>
</tr>
</tbody>
</table>

**Fórmulas — HU-18**

| **Concepto**                 | **Fórmula**                                              | **Ejemplo numérico**                          |
|------------------------------|----------------------------------------------------------|-----------------------------------------------|
| **Precio Base Carga PC**     | PrecioCarga − (Costos × BaseCarga)                       | 1.546.900 − (0 × 125) = 1.546.900             |
| **Pr Sustentación (por kg)** | Precio Base Carga PC ÷ BaseCarga                         | 1.546.900 ÷ 125 = 12.375,20                   |
| **Bonificación (por kg)**    | SobrePrCargaEsp ÷ BaseCarga                              | 80.000 ÷ 125 = 640,00                         |
| **Precio Base (por kg)**     | Pr Sustentación + Bonificación                           | 12.375,20 + 640,00 = 13.015,20                |
| **Pasilla Total Kg**         | Factor × (PorcKgPas ÷ 100)                               | 94,0001 × 0,0284 = 2,6696                     |
| **Vr. Kilo — término 1**     | (FactorBase ÷ Factor) × PrecioBase                       | (94 ÷ 94,0001) × 13.015,20 = 13.015,19        |
| **Vr. Kilo — término 2**     | ((PasillaTotalKg − PasillaRef) ÷ Factor) × PrecioPasilla | ((2,6696 − 6,36) ÷ 94,0001) × 6.000 = −235,56 |
| **Vr. Kilo**                 | Término 1 + Término 2                                    | 13.015,19 + (−235,56) = 12.779,63             |
| **Vr. Bruto**                | Vr. Kilo × Kilos Netos                                   | —                                             |

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-19 │ Aplicar descuentos y obtener el neto a pagar</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E3 — Compras</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-15</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Sistema, Usuario</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> fiel de compra, <strong>quiero</strong> que el sistema aplique el aporte o el descuento cooperativo y que yo pueda digitar los demás descuentos, <strong>para</strong> obtener el neto que se le paga al vendedor.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Vendedor asociado</strong></p>
<blockquote>
<p><strong>Dado que</strong> el vendedor es asociado (S)</p>
<p><strong>Cuando</strong> se calcula la liquidación</p>
<p><strong>Entonces</strong> se aplica Aporte Asociado = Vr. Bruto × PorcAporte y no se aplica descuento cooperativo.</p>
</blockquote>
<p><strong>CA-2. Vendedor no asociado</strong></p>
<blockquote>
<p><strong>Dado que</strong> el vendedor es no asociado (C)</p>
<p><strong>Cuando</strong> se calcula la liquidación</p>
<p><strong>Entonces</strong> se aplica Descuento Cooperativo = Vr. Bruto × PorcDescCoop.</p>
</blockquote>
<p><strong>CA-3. Otros descuentos</strong></p>
<blockquote>
<p><strong>Dado que</strong> el Neto a Pagar se muestra temporalmente</p>
<p><strong>Cuando</strong> el usuario digita Descuento Financiero (valor del cheque) y Otros Descuentos</p>
<p><strong>Entonces</strong> el Neto a Pagar se actualiza.</p>
</blockquote></td>
</tr>
</tbody>
</table>

**Fórmulas — HU-19**

| **Concepto**                  | **Fórmula**                                                                                              | **Ejemplo numérico**   |
|-------------------------------|----------------------------------------------------------------------------------------------------------|------------------------|
| **Aporte Asociado (S)**       | Vr. Bruto × PorcAporte                                                                                   | Ej.: Vr. Bruto × 0,8 % |
| **Descuento Cooperativo (C)** | Vr. Bruto × PorcDescCoop                                                                                 | Ej.: Vr. Bruto × 0,8 % |
| **Neto a Pagar**              | Vr. Bruto − (Aporte Asociado ó Desc. Cooperativo) − Retefuente − Descuento Financiero − Otros Descuentos | —                      |

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-20 │ Aplicar la retención en la fuente acumulada del día</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E3 — Compras</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-16</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Sistema</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> Usuario, <strong>quiero</strong> que la retención en la fuente se calcule sobre todo lo que el vendedor me vendió en el día, <strong>para</strong> que al final del día se le retenga exactamente el porcentaje de ley sobre el total, sin cobrarle dos veces.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Bajo la base</strong></p>
<blockquote>
<p><strong>Dado que</strong> el acumulado del día del vendedor (seco, verde y pasilla, todas las agencias) no supera la base</p>
<p><strong>Cuando</strong> se liquida la compra</p>
<p><strong>Entonces</strong> la retención es 0.</p>
</blockquote>
<p><strong>CA-2. Pasa la base</strong></p>
<blockquote>
<p><strong>Dado que</strong> con la compra actual el acumulado supera la base por primera vez</p>
<p><strong>Cuando</strong> se liquida la compra</p>
<p><strong>Entonces</strong> la retención es Acumulado × 0,5 % menos lo ya retenido en el día; incluye lo pendiente de las compras anteriores (ej.: 8.799.126 × 0,5 % = 43.996).</p>
</blockquote>
<p><strong>CA-3. Compras siguientes</strong></p>
<blockquote>
<p><strong>Dado que</strong> ya se retuvo en el día</p>
<p><strong>Cuando</strong> se liquida otra compra</p>
<p><strong>Entonces</strong> la retención es Nuevo acumulado × 0,5 % − lo ya retenido (ej.: 14.305.131 × 0,5 % − 43.996 = 27.530).</p>
</blockquote>
<p><strong>CA-4. Devolución</strong></p>
<blockquote>
<p><strong>Dado que</strong> antes se retuvo de más en el día</p>
<p><strong>Cuando</strong> se liquida otra compra</p>
<p><strong>Entonces</strong> la retención puede salir negativa y la factura devuelve la diferencia (confirmado por el área).</p>
</blockquote>
<p><strong>CA-5. Nuevo día</strong></p>
<blockquote>
<p><strong>Dado que</strong> cambió la fecha</p>
<p><strong>Cuando</strong> el vendedor vuelve a vender</p>
<p><strong>Entonces</strong> el acumulado empieza en cero.</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>Nunca se retiene dos veces sobre un valor que ya tuvo retención.</p></li>
<li><p>BaseRete y PorcRete se leen del Registro de Control.</p></li>
<li><p>Aplica en café seco y café verde.</p></li>
</ul></td>
</tr>
</tbody>
</table>

**Fórmulas — HU-20**

| **Concepto**                                      | **Fórmula**                                                                            | **Ejemplo numérico**      |
|---------------------------------------------------|----------------------------------------------------------------------------------------|---------------------------|
| **Acumulado del día**                             | Σ compras del vendedor (cédula) en la fecha, en todas las agencias, incluida la actual | —                         |
| **Retefuente al superar la base por primera vez** | Acumulado × PorcRete                                                                   | 1.200.000 × 0,5 % = 6.000 |
| **Retefuente en compras siguientes**              | Valor de la compra × PorcRete                                                          | 300.000 × 0,5 % = 1.500   |
| **Retefuente si no supera la base**               | 0                                                                                      | —                         |

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-21 │ Registrar las formas de pago</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E3 — Compras</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-17</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Usuario</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> fiel de compra, <strong>quiero</strong> repartir el neto a pagar entre efectivo, cheque, datáfono y transferencia, <strong>para</strong> pagarle al vendedor como lo prefiera.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Todo en efectivo</strong></p>
<blockquote>
<p><strong>Dado que</strong> el Neto a Pagar ya está calculado</p>
<p><strong>Cuando</strong> el usuario presiona Enter en Efectivo sin digitar valor</p>
<p><strong>Entonces</strong> todo el Neto a Pagar pasa a Efectivo y no aparecen las demás formas de pago.</p>
</blockquote>
<p><strong>CA-2. Pago combinado</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario digitó en Efectivo un valor menor al Neto a Pagar</p>
<p><strong>Cuando</strong> confirma</p>
<p><strong>Entonces</strong> aparece Cheque con su valor y Número de Cheque; si efectivo + cheque no cubren, aparece Datáfono; si aún falta, aparece Transferencia.</p>
</blockquote>
<p><strong>CA-3. Pago completo</strong></p>
<blockquote>
<p><strong>Dado que</strong> la suma de las formas de pago es igual al Neto a Pagar</p>
<p><strong>Cuando</strong> el usuario confirma</p>
<p><strong>Entonces</strong> se llena el Total F. de Pago y se habilita la generación de la factura.</p>
</blockquote>
<p><strong>CA-4. Cheque</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario pone un valor en Cheque</p>
<p><strong>Cuando</strong> no digita el número o digita 3 o 5 dígitos</p>
<p><strong>Entonces</strong> el sistema rechaza: «Digite el número de cheque» / «El cheque son los últimos 4 dígitos».</p>
</blockquote>
<p><strong>CA-5. Puntos de miles</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario digita un valor de plata</p>
<p><strong>Cuando</strong> escribe 45690</p>
<p><strong>Entonces</strong> el campo muestra 45.690.</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>Efectivo solo se habilita cuando el Neto a Pagar está calculado.</p></li>
<li><p>Orden: Efectivo, Cheque, Datáfono, Transferencia.</p></li>
<li><p>Los campos de formas de pago se muestran en forma horizontal, uno al lado del otro, y van apareciendo en orden a medida que se necesitan.</p></li>
</ul></td>
</tr>
<tr class="odd">
<td><strong>Notas</strong></td>
<td>Aplica a café seco, café verde, pasilla y compras a futuro.</td>
</tr>
</tbody>
</table>

**Fórmulas — HU-21**

| **Concepto**         | **Fórmula**                                  | **Ejemplo numérico**           |
|----------------------|----------------------------------------------|--------------------------------|
| **Total F. de Pago** | Efectivo + Cheque + Datáfono + Transferencia | Debe ser igual al Neto a Pagar |

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-22 │ Guardar la compra y generar las facturas</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E3 — Compras</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-18</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Sistema</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> fiel de compra, <strong>quiero</strong> que al terminar la compra se guarde en todas las tablas y se generen las facturas, <strong>para</strong> dejar soporte para el caficultor y para Operaciones.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Guardar compra</strong></p>
<blockquote>
<p><strong>Dado que</strong> las formas de pago cubren el Neto a Pagar</p>
<p><strong>Cuando</strong> el usuario genera la factura</p>
<p><strong>Entonces</strong> se actualizan COMPRAS, INVENTARIO, CAJA y SUMINISTROS, y el consecutivo de factura de la agencia aumenta en 1.</p>
</blockquote>
<p><strong>CA-2. Documentos</strong></p>
<blockquote>
<p><strong>Dado que</strong> la compra quedó guardada</p>
<p><strong>Cuando</strong> termina el proceso</p>
<p><strong>Entonces</strong> se generan dos facturas: una para el caficultor y otra para Operaciones.</p>
</blockquote>
<p><strong>CA-3. Un solo documento</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario da doble clic en Imprimir</p>
<p><strong>Cuando</strong> el sistema guarda</p>
<p><strong>Entonces</strong> se genera una sola factura.</p>
</blockquote>
<p><strong>CA-4. Siguiente compra</strong></p>
<blockquote>
<p><strong>Dado que</strong> se imprimió la factura</p>
<p><strong>Cuando</strong> sale «Compra registrada. Documento soporte generado.» y el usuario da Enter</p>
<p><strong>Entonces</strong> el mensaje se cierra y el cursor queda en Fondo para la siguiente compra.</p>
</blockquote>
<p><strong>CA-5. Resolución vencida</strong></p>
<blockquote>
<p><strong>Dado que</strong> la resolución DIAN de la agencia venció o se agotó su rango</p>
<p><strong>Cuando</strong> el usuario intenta facturar</p>
<p><strong>Entonces</strong> el sistema no guarda y explica que el Administrador debe registrar la nueva resolución.</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>SUMINISTROS funciona como la caja donde se actualizan los valores de la cuenta corriente.</p></li>
</ul></td>
</tr>
<tr class="odd">
<td><strong>Tablas afectadas</strong></td>
<td>COMPRAS, INVENTARIO, CAJA, SUMINISTROS</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-23 │ Registrar una compra de café verde</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E3 — Compras</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-19</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> fiel de compra, <strong>quiero</strong> registrar la compra de café verde digitando solo los datos necesarios, <strong>para</strong> liquidarla con los kilos verdes y el valor pagado por kilo.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Encabezado</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario abre Compras Café Verde</p>
<p><strong>Cuando</strong> el formulario carga</p>
<p><strong>Entonces</strong> el Fondo es siempre RP y no es modificable, el Especial es siempre CV, la Bonificación es siempre 0, y agencia, fecha, anuncio, fecha anuncio, código de producto, factura y precio base se comportan igual que en café seco.</p>
</blockquote>
<p><strong>CA-2. Valores fijos de café verde</strong></p>
<blockquote>
<p><strong>Dado que</strong> el formulario cargó</p>
<p><strong>Cuando</strong> se muestran los datos de calidad</p>
<p><strong>Entonces</strong> Pr Alm Sana, Pr_AlmDefec, Peso Tot Alm (140), Peso Tot Pasilla (12,5) y Peso Alm Sana (186,18) se toman del Registro de Control, y se calculan Porc Merma (44 %), Porc Kg Pas (5 %) y Factor (94).</p>
</blockquote>
<p><strong>CA-3. Datos del vendedor</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario digita la cédula</p>
<p><strong>Cuando</strong> confirma</p>
<p><strong>Entonces</strong> se carga la Información Federación: Cédula, Nombres y Apellidos, Programa y el indicador de Asociado.</p>
</blockquote>
<p><strong>CA-4. Kilos y valor de la compra</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario digitó Sacos, Kilos Brutos, Destare y Vr. Kilo Comp</p>
<p><strong>Cuando</strong> confirma</p>
<p><strong>Entonces</strong> se calculan Kilos Netos y Kilos Verdes = Kilos Brutos − Destare, y el valor de la compra = Vr. Kilo Comp × Kilos Verdes.</p>
</blockquote>
<p><strong>CA-5. Castigo y descuento financiero</strong></p>
<blockquote>
<p><strong>Dado que</strong> la compra lo requiere</p>
<p><strong>Cuando</strong> el usuario digita Castigo y Descuento Fro</p>
<p><strong>Entonces</strong> se aplican igual que en café seco, y los descuentos, retención, formas de pago y guardado funcionan igual que en café seco.</p>
</blockquote>
<p><strong>CA-6. Liquidación visible</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario compra café verde</p>
<p><strong>Cuando</strong> el servidor calcula la compra</p>
<p><strong>Entonces</strong> la pantalla muestra Vr. Kilo, Vr. Bruto, Aporte Socio o Descuento Coop, Retefuente, Otros Desctos y Neto a Pagar, acomodados igual que en café seco (ej.: 497 kg × 8.000 = 3.976.000; aporte 79.520; neto 3.896.480).</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>Campos editables: Cédula, Sacos (solo números), Kilos Brutos, Destare, Vr. Kilo Comp, Castigo y Descuento Fro. Todo lo demás se llena o se calcula solo.</p></li>
<li><p>Castigo y Descuento Fro se digitan según la compra; el Castigo sigue la misma regla de café seco (solo cero o negativos).</p></li>
<li><p>Los Costos se toman del Registro de Control.</p></li>
<li><p>Los valores se muestran con 2 decimales, sin redondear.</p></li>
</ul></td>
</tr>
<tr class="odd">
<td><strong>Tablas afectadas</strong></td>
<td>COMPRAS, INVENTARIO, CAJA, SUMINISTROS; REGISTRO_CONTROL (lectura)</td>
</tr>
</tbody>
</table>

**Fórmulas — HU-23**

| **Concepto**           | **Fórmula**                                  | **Ejemplo numérico**              |
|------------------------|----------------------------------------------|-----------------------------------|
| **Kilos Netos**        | Kilos Brutos − Destare                       | —                                 |
| **Kilos Verdes**       | Kilos Brutos − Destare                       | —                                 |
| **Porc Merma %**       | (TamMuestra − PesoTotAlm) ÷ TamMuestra × 100 | (250 − 140) ÷ 250 × 100 = 44,00 % |
| **Porc Kg Pas %**      | PesoTotPasilla ÷ TamMuestra × 100            | 12,5 ÷ 250 × 100 = 5,00 %         |
| **Factor**             | (TamMuestra × KgExcelso) ÷ PesoAlmSana       | 250 × 70 ÷ 186,18 = 94,00         |
| **Valor de la compra** | Vr. Kilo Comp × Kilos Verdes                 | Base para descuentos y retención  |

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-24 │ Registrar una compra de pasilla</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E3 — Compras</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-20</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> fiel de compra, <strong>quiero</strong> registrar la compra de pasilla con el anuncio de pasilla vigente, <strong>para</strong> liquidarla según el porcentaje de almendra de la muestra.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Encabezado</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario abre Compra Pasilla</p>
<p><strong>Cuando</strong> el formulario carga</p>
<p><strong>Entonces</strong> la agencia es la del Usuario o, para el Administrador, la seleccionada en el botón Agencias (no editable), el Fondo es siempre RP, la Fecha es la del día y no es editable, Anuncio, Fecha Anuncio y Pr Punto vienen del anuncio de pasilla, el Especial es siempre Pasilla y el Cod Prod se toma de inventario.</p>
</blockquote>
<p><strong>CA-2. Datos del vendedor</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario digita la cédula (solo números)</p>
<p><strong>Cuando</strong> confirma</p>
<p><strong>Entonces</strong> se llenan Información Federación, Nombres, Apellidos, Tipo, Dirección y Celular.</p>
</blockquote>
<p><strong>CA-3. Valor del kilo</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario digitó Peso Almendra, Sacos, Kilos Brutos y Destare</p>
<p><strong>Cuando</strong> confirma</p>
<p><strong>Entonces</strong> se calculan % Almendra, Kilos Netos, Vr. Kilo, Vr. Bruto y Vr. Inventario (igual al Vr. Bruto).</p>
</blockquote>
<p><strong>CA-4. Facturar</strong></p>
<blockquote>
<p><strong>Dado que</strong> la liquidación y las formas de pago están completas</p>
<p><strong>Cuando</strong> el usuario genera la factura</p>
<p><strong>Entonces</strong> la factura usa el prefijo de la agencia y un consecutivo propio de pasilla, y se actualizan COMPRAS, INVENTARIO, CAJA y SUMINISTROS.</p>
</blockquote>
<p><strong>CA-5. Peso Almendra</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario digita Peso Almendra</p>
<p><strong>Cuando</strong> da Enter con 0 o con más que la muestra</p>
<p><strong>Entonces</strong> el mensaje sale de inmediato y no deja seguir.</p>
</blockquote>
<p><strong>CA-6. Liquidación visible</strong></p>
<blockquote>
<p><strong>Dado que</strong> el servidor calcula la compra</p>
<p><strong>Cuando</strong> el usuario revisa la liquidación</p>
<p><strong>Entonces</strong> ve Vr. Bruto, Aporte o Descuento y Neto a Pagar, igual que en café seco.</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>TamMuestra, BasePasilla (hoy 12,5), BaseCarga y Costos se leen del Registro de Control.</p></li>
<li><p>Descuentos, retención, formas de pago y facturación funcionan igual que en café seco.</p></li>
</ul></td>
</tr>
<tr class="odd">
<td><strong>Tablas afectadas</strong></td>
<td>COMPRAS, INVENTARIO, CAJA, SUMINISTROS</td>
</tr>
</tbody>
</table>

**Fórmulas — HU-24**

| **Concepto**                | **Fórmula**                                  | **Ejemplo numérico** |
|-----------------------------|----------------------------------------------|----------------------|
| **Pr Base Carga Perg Seco** | PrecioCarga − (Costos × BaseCarga)           | —                    |
| **% Almendra**              | (PesoAlmendra ÷ TamMuestra) × 100            | —                    |
| **Kilos Netos**             | KilosBrutos − Destare                        | —                    |
| **Vr. Kilo**                | (PrPunto × %Almendra ÷ BasePasilla) − Costos | BasePasilla = 12,5   |
| **Vr. Bruto**               | Kilos Netos × Vr. Kilo                       | —                    |
| **Vr. Inventario**          | = Vr. Bruto                                  | —                    |

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-25 │ Anular una compra</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E3 — Compras</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-23</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador, Usuario con el permiso Anular Documento</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> Administrador, <strong>quiero</strong> anular una compra registrada, <strong>para</strong> dejarla sin efecto sin perder su registro.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Buscar compra</strong></p>
<blockquote>
<p><strong>Dado que</strong> el Administrador está en Anular Documento</p>
<p><strong>Cuando</strong> recorre las compras una por una o busca por número de factura</p>
<p><strong>Entonces</strong> ve la compra que quiere anular.</p>
</blockquote>
<p><strong>CA-2. Confirmar anulación</strong></p>
<blockquote>
<p><strong>Dado que</strong> el Administrador presiona "Anular documento"</p>
<p><strong>Cuando</strong> el sistema pregunta "¿Está seguro de querer anular este documento?" y él presiona Aceptar</p>
<p><strong>Entonces</strong> en COMPRAS el registro queda con valores en cero y estado "Anulado", y en CAJA, INVENTARIO y SUMINISTROS el registro se elimina.</p>
</blockquote>
<p><strong>CA-3. Compra con cupo</strong></p>
<blockquote>
<p><strong>Dado que</strong> la compra pertenecía a un anuncio con cupo o a una compra anunciada</p>
<p><strong>Cuando</strong> se anula</p>
<p><strong>Entonces</strong> los kilos se devuelven al saldo del anuncio.</p>
</blockquote>
<p><strong>CA-4. Cancelar</strong></p>
<blockquote>
<p><strong>Dado que</strong> el sistema muestra la pregunta de confirmación</p>
<p><strong>Cuando</strong> el Administrador presiona Cancelar</p>
<p><strong>Entonces</strong> la compra no se modifica.</p>
</blockquote>
<p><strong>CA-5. Permiso</strong></p>
<blockquote>
<p><strong>Dado que</strong> un Usuario no tiene el permiso Anular Documento</p>
<p><strong>Cuando</strong> busca la opción</p>
<p><strong>Entonces</strong> no la ve.</p>
</blockquote>
<p><strong>CA-6. Compra remisionada</strong></p>
<blockquote>
<p><strong>Dado que</strong> la compra ya salió en una remisión o está en una remesa</p>
<p><strong>Cuando</strong> el usuario intenta anularla</p>
<p><strong>Entonces</strong> el sistema no lo permite; primero se anula la remisión.</p>
</blockquote>
<p><strong>CA-7. Foco seguro</strong></p>
<blockquote>
<p><strong>Dado que</strong> aparece «¿Está seguro de querer anular este documento?»</p>
<p><strong>Cuando</strong> el usuario da Enter sin mirar</p>
<p><strong>Entonces</strong> no se anula, porque el foco inicial está en Cancelar.</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>La opción solo aparece para el Administrador.</p></li>
<li><p>No se registra quién anuló ni cuándo; basta con el estado "Anulado".</p></li>
</ul></td>
</tr>
<tr class="odd">
<td><strong>Tablas afectadas</strong></td>
<td>COMPRAS, CAJA, INVENTARIO, SUMINISTROS, ANUNCIOS / COMPRAS_ANUNCIADAS</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-26 │ Generar el reporte de compras por anuncio</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E3 — Compras</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-24</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> Usuario, <strong>quiero</strong> generar el resumen y el detallado de las compras de un anuncio o de un rango de fechas, como en Access, <strong>para</strong> entregarlos firmados a Contabilidad, Operaciones y Revisoría Fiscal.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Por anuncio</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario digita un número de anuncio y deja las fechas vacías</p>
<p><strong>Cuando</strong> da Generar</p>
<p><strong>Entonces</strong> el sistema trae todas las compras de ese anuncio, de cualquier fecha.</p>
</blockquote>
<p><strong>CA-2. Por rango</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario no digita anuncio y elige Desde y Hasta</p>
<p><strong>Cuando</strong> da Generar</p>
<p><strong>Entonces</strong> el sistema trae cada anuncio del rango en su propia hoja.</p>
</blockquote>
<p><strong>CA-3. Tipo de reporte</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario elige Resumen, Detallado o Ambos</p>
<p><strong>Cuando</strong> da Generar</p>
<p><strong>Entonces</strong> obtiene uno o dos PDF separados, cada uno con su botón Imprimir.</p>
</blockquote>
<p><strong>CA-4. Diseño de Access</strong></p>
<blockquote>
<p><strong>Dado que</strong> se generó el reporte</p>
<p><strong>Cuando</strong> el usuario lo revisa</p>
<p><strong>Entonces</strong> tiene encabezado «ANUNCIO &lt;número&gt; &lt;especial&gt;» con agencia y fecha, Factor Ponderado en el resumen, una fila por compra en el detallado con FP = estado, sumas por código y total, y al pie «Fiel:» y las firmas CONTABILIDAD, OPERACIONES y REVISORÍA FISCAL.</p>
</blockquote>
<p><strong>CA-5. Fechas al revés</strong></p>
<blockquote>
<p><strong>Dado que</strong> Desde es posterior a Hasta</p>
<p><strong>Cuando</strong> da Generar</p>
<p><strong>Entonces</strong> el sistema muestra «Indique Desde Fecha y Hasta Fecha (Desde no puede ser posterior a Hasta)».</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>El reporte es de solo lectura.</p></li>
</ul></td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-27 │ Consultar compras por rango de fechas</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E3 — Compras</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-25</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> Administrador o Usuario, <strong>quiero</strong> generar el reporte de compras entre dos fechas, <strong>para</strong> revisar lo comprado en un periodo.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Generar reporte</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario está en Consulta compras por fecha</p>
<p><strong>Cuando</strong> elige Desde Fecha y Hasta Fecha en el calendario y acepta</p>
<p><strong>Entonces</strong> se genera el reporte "Compras por fecha" de la agencia actual, agrupado por agencia, con fecha de generación y número de página.</p>
</blockquote>
<p><strong>CA-2. Exportar a Excel</strong></p>
<blockquote>
<p><strong>Dado que</strong> se generó el reporte</p>
<p><strong>Cuando</strong> el usuario da «Excel»</p>
<p><strong>Entonces</strong> descarga un .xlsx con las mismas columnas, agrupación y totales; el PDF sigue disponible.</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>Columnas: Anun, Fecha Compra, Fdo, Factura, Cédula, KN, Porc, VR Kilo, Vr Inventario, Ap Socio, Dto Coop, Dto Fro, Retefuente, Ot Dsctos, Neto a Pag y Especial.</p></li>
<li><p>La columna Porc es el Factor de la compra.</p></li>
<li><p>Es solo informativo.</p></li>
</ul></td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-28 │ Consultar el detalle de una compra y reimprimir su factura</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E3 — Compras</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-26</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> Administrador o Usuario, <strong>quiero</strong> ver todos los datos de cada compra y reimprimir su documento, <strong>para</strong> resolver consultas de los caficultores.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Navegar</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario está en Consultar Compras</p>
<p><strong>Cuando</strong> usa las flechas anterior / siguiente</p>
<p><strong>Entonces</strong> recorre las compras de la agencia actual con todos sus datos, en solo lectura.</p>
</blockquote>
<p><strong>CA-2. Buscar</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario conoce el número de factura</p>
<p><strong>Cuando</strong> lo escribe en el buscador</p>
<p><strong>Entonces</strong> se muestra directamente esa compra.</p>
</blockquote>
<p><strong>CA-3. Reimprimir</strong></p>
<blockquote>
<p><strong>Dado que</strong> se muestra una compra</p>
<p><strong>Cuando</strong> el usuario presiona "Reimprimir Dcto Equiv"</p>
<p><strong>Entonces</strong> se reimprime el documento equivalente (factura) de esa compra.</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>Ningún campo es editable.</p></li>
<li><p>El campo ESTADO muestra VÁLIDA o ANULADA.</p></li>
<li><p>Se muestran encabezado, vendedor, calidad, kilos, formas de pago (incluida Transferencia), liquidación y descuentos.</p></li>
</ul></td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-70 │ Simular una compra</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E3 — Compras</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-33</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Usuario, Administrador</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Media</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> fiel de compra, <strong>quiero</strong> simular una compra en la misma pantalla de compra, <strong>para</strong> mostrarle al vendedor cuánto recibiría sin generar documento.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Simular con cédula</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario abre el Simulador y elige Café seco</p>
<p><strong>Cuando</strong> escribe la cédula y los datos de la compra</p>
<p><strong>Entonces</strong> ve la misma liquidación que en la compra real, con el anuncio del día.</p>
</blockquote>
<p><strong>CA-2. Simular sin cédula</strong></p>
<blockquote>
<p><strong>Dado que</strong> no se escribe cédula</p>
<p><strong>Cuando</strong> elige el Tipo de vendedor</p>
<p><strong>Entonces</strong> la liquidación usa ese tipo (Asociado, No asociado o Asociación).</p>
</blockquote>
<p><strong>CA-3. Nada se guarda</strong></p>
<blockquote>
<p><strong>Dado que</strong> la simulación está en pantalla</p>
<p><strong>Cuando</strong> el usuario cierra con la X</p>
<p><strong>Entonces</strong> no queda factura, consecutivo, inventario ni movimiento de caja.</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><p><strong>•</strong> Letrero «SIMULACIÓN — NO SE GUARDA NI GENERA FACTURA».</p>
<p><strong>•</strong> No aplica a compra con cupo ni a compra anunciada.</p></td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-71 │ Seguir trabajando con lo migrado de Access</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E3 — Compras</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-35</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> fiel de compra, <strong>quiero</strong> consultar y seguir usando lo que se cargó de Access, <strong>para</strong> trabajar normal desde el primer día en la web.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Remisionar lo pendiente</strong></p>
<blockquote>
<p><strong>Dado que</strong> hay compras de Access sin remesar</p>
<p><strong>Cuando</strong> hago una remisión nueva</p>
<p><strong>Entonces</strong> esas compras entran a la remisión y quedan marcadas.</p>
</blockquote>
<p><strong>CA-2. Lo cerrado no se toca</strong></p>
<blockquote>
<p><strong>Dado que</strong> una compra de Access estaba cerrada o remesada</p>
<p><strong>Cuando</strong> intento anularla o corregirla</p>
<p><strong>Entonces</strong> el sistema no lo permite y explica que es una compra cerrada en el sistema anterior.</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><p><strong>•</strong> Las remisiones de Access no se anulan.</p>
<p><strong>•</strong> La numeración sigue después de la última de Access.</p></td>
</tr>
</tbody>
</table>

## E4 — Compras a Futuro

Cupos por anuncio, compras anunciadas con productores, facturación contra saldo e informes.

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-29 │ Asignar cupo a un anuncio</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E4 — Compras a Futuro</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-21.1</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> Usuario, <strong>quiero</strong> asignar a un anuncio el total de kilos permitidos, <strong>para</strong> controlar cuánto se puede comprar con ese anuncio.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Elegir anuncio</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario está en Asignar Cupo a Anuncios</p>
<p><strong>Cuando</strong> elige un anuncio de la lista o escribe su número o su precio</p>
<p><strong>Entonces</strong> ve los anuncios de su agencia que coinciden, sin anuncios de pasilla ni de café verde.</p>
</blockquote>
<p><strong>CA-2. Datos del anuncio</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario seleccionó un anuncio</p>
<p><strong>Cuando</strong> se carga</p>
<p><strong>Entonces</strong> se llenan Fecha, Especial, Pr Base CPS, Pr Sustentación, Pr Almendra Defec, Bonificación y Costos, y Kilos Entregados con la suma de los kilos comprados con ese anuncio.</p>
</blockquote>
<p><strong>CA-3. Guardar cupo</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario digitó el Cupo</p>
<p><strong>Cuando</strong> guarda</p>
<p><strong>Entonces</strong> el cupo se registra en ANUNCIOS, el Saldo = Cupo − Kilos Entregados, y el anuncio ya no aparece en la lista de esta pantalla.</p>
</blockquote>
<p><strong>CA-4. Saldo en cero</strong></p>
<blockquote>
<p><strong>Dado que</strong> el saldo del anuncio llegó a cero</p>
<p><strong>Cuando</strong> alguien intenta comprar con ese anuncio</p>
<p><strong>Entonces</strong> el sistema no lo permite.</p>
</blockquote>
<p><strong>CA-5. Saldo al asignar</strong></p>
<blockquote>
<p><strong>Dado que</strong> el anuncio ya tiene compras normales</p>
<p><strong>Cuando</strong> el usuario digita Cupo 200 y da Enter</p>
<p><strong>Entonces</strong> el Saldo queda en 200; Kilos Entregados muestra lo comprado (informativo) y Kilos con Cupo en 0.</p>
</blockquote>
<p><strong>CA-6. Solo compras de cupo</strong></p>
<blockquote>
<p><strong>Dado que</strong> el cupo está asignado</p>
<p><strong>Cuando</strong> se hace una compra normal con ese anuncio</p>
<p><strong>Entonces</strong> el saldo del cupo no cambia; solo baja con Facturar con Cupos.</p>
</blockquote>
<p><strong>CA-7. Cupo ya asignado</strong></p>
<blockquote>
<p><strong>Dado que</strong> el anuncio ya tiene cupo</p>
<p><strong>Cuando</strong> el usuario intenta asignarle otro</p>
<p><strong>Entonces</strong> el sistema no lo permite: «Este anuncio ya tiene cupo; no se puede cambiar».</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>El precio de búsqueda es el Pr Base Carg Perg Seco del anuncio.</p></li>
<li><p>Una vez guardado, el cupo no se puede aumentar ni cambiar.</p></li>
<li><p>La agencia es la del Usuario o, para el Administrador, la seleccionada en el botón Agencias; el campo no es editable.</p></li>
</ul></td>
</tr>
<tr class="odd">
<td><strong>Tablas afectadas</strong></td>
<td>ANUNCIOS, COMPRAS (lectura)</td>
</tr>
</tbody>
</table>

**Fórmulas — HU-29**

| **Concepto** | **Fórmula**             | **Ejemplo numérico** |
|--------------|-------------------------|----------------------|
| **Saldo**    | Cupo − Kilos Entregados | —                    |

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-30 │ Facturar una compra con anuncio con cupo</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E4 — Compras a Futuro</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-21.2</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> fiel de compra, <strong>quiero</strong> facturar una compra contra un anuncio con cupo, <strong>para</strong> que los kilos no superen el cupo disponible.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Elegir anuncio con cupo</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario eligió el Fondo</p>
<p><strong>Cuando</strong> selecciona el Especial</p>
<p><strong>Entonces</strong> se abre una ventana con los anuncios con cupo de ese especial y sus datos: Anuncio, Agencia, Fecha, Pr Almendra Sana, Pr Almendra Defec, Bonificación, Costos, Pr Inc Calidad, Pr Base CPS, Especial, Cupo, Kl_Entregados y Saldo.</p>
</blockquote>
<p><strong>CA-2. Kilos válidos</strong></p>
<blockquote>
<p><strong>Dado que</strong> la ventana está abierta</p>
<p><strong>Cuando</strong> el usuario digita en Estado entrega un valor que no supera el saldo y presiona Enter</p>
<p><strong>Entonces</strong> la ventana se cierra y aparece en el formulario el recuadro Kilos Entregados con ese valor.</p>
</blockquote>
<p><strong>CA-3. Kilos mayores al saldo</strong></p>
<blockquote>
<p><strong>Dado que</strong> la ventana está abierta</p>
<p><strong>Cuando</strong> el usuario digita un valor mayor al saldo</p>
<p><strong>Entonces</strong> el sistema no lo permite.</p>
</blockquote>
<p><strong>CA-4. Generar factura</strong></p>
<blockquote>
<p><strong>Dado que</strong> la compra está completa</p>
<p><strong>Cuando</strong> el usuario genera la factura</p>
<p><strong>Entonces</strong> la compra se guarda en COMPRAS, el saldo del anuncio disminuye y la compra ya no se puede borrar ni editar desde esta pantalla.</p>
</blockquote>
<p><strong>CA-5. Salir sin facturar</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario no ha generado la factura</p>
<p><strong>Cuando</strong> intenta salir</p>
<p><strong>Entonces</strong> el sistema pregunta si está seguro, advirtiendo que la información se borrará y no se podrá recuperar; si sale, no se guarda nada y el saldo queda intacto.</p>
</blockquote>
<p><strong>CA-6. Kilos Netos de una vez</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario digita Esta Entrega en la ventana</p>
<p><strong>Cuando</strong> acepta</p>
<p><strong>Entonces</strong> Kilos Netos queda igual a Esta Entrega; con Kilos Brutos el Destare se calcula solo.</p>
</blockquote>
<p><strong>CA-7. Precios del cupo</strong></p>
<blockquote>
<p><strong>Dado que</strong> el anuncio del cupo es de otro día</p>
<p><strong>Cuando</strong> el usuario factura</p>
<p><strong>Entonces</strong> la compra usa los precios del anuncio del cupo.</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>Estado entrega es el único campo editable de la ventana.</p></li>
<li><p>El resto del formulario funciona igual que café seco (mismas reglas, fórmulas y operaciones).</p></li>
<li><p>Cuando el saldo llega a cero, el anuncio deja de aparecer en la lista.</p></li>
</ul></td>
</tr>
<tr class="odd">
<td><strong>Tablas afectadas</strong></td>
<td>ANUNCIOS (saldo), COMPRAS</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-31 │ Ver las compras a futuro de hoy (Anunciadas de Hoy)</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E4 — Compras a Futuro</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-21.3</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> Usuario, <strong>quiero</strong> ver las compras a futuro registradas hoy y las que tienen saldo, <strong>para</strong> saber qué café está comprometido y cuánto falta por entregar.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Por defecto hoy</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario abre Anunciadas de Hoy</p>
<p><strong>Cuando</strong> no cambia filtros</p>
<p><strong>Entonces</strong> ve las compras a futuro registradas hoy, aunque usen el anuncio de un día anterior, agrupadas por anuncio.</p>
</blockquote>
<p><strong>CA-2. Otras fechas</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario elige Desde y Hasta</p>
<p><strong>Cuando</strong> consulta</p>
<p><strong>Entonces</strong> ve las registradas en esas fechas.</p>
</blockquote>
<p><strong>CA-3. Saldo pendiente</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario marca «Ver todas las que tienen saldo pendiente»</p>
<p><strong>Cuando</strong> consulta</p>
<p><strong>Entonces</strong> ve todas las que aún tienen kilos por entregar, de cualquier fecha.</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>Un anuncio solo deja de aparecer cuando su saldo llega a cero; no vence por fecha.</p></li>
<li><p>La pantalla es solo informativa.</p></li>
</ul></td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-32 │ Registrar una compra a futuro con un productor</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E4 — Compras a Futuro</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-21.4</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> fiel de compra, <strong>quiero</strong> registrar los kilos que un productor se compromete a entregar con un anuncio del día, <strong>para</strong> llevar el control de lo comprometido por cada productor.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Datos del productor</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario está en Ingresar Compras a Futuro</p>
<p><strong>Cuando</strong> digita la cédula</p>
<p><strong>Entonces</strong> se completan Información Federación (Cédula, Nombres y Apellidos, Programa), Tipo y Dirección.</p>
</blockquote>
<p><strong>CA-2. Elegir anuncio</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario eligió el Especial</p>
<p><strong>Cuando</strong> abre la lista de anuncios</p>
<p><strong>Entonces</strong> ve solo los anuncios del día para ese especial, con número y precio; al elegirlo se llenan Fecha_Anuncio, precios, bonificación y costos.</p>
</blockquote>
<p><strong>CA-3. Registrar compromiso</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario digitó Fecha Entrega y Kilos</p>
<p><strong>Cuando</strong> presiona Enter</p>
<p><strong>Entonces</strong> la compra se guarda en COMPRAS_ANUNCIADAS con Saldo igual a los Kilos, y se genera el manifiesto con 2 copias impresas.</p>
</blockquote>
<p><strong>CA-4. Productor no entrega a tiempo</strong></p>
<blockquote>
<p><strong>Dado que</strong> pasó la Fecha Entrega y el productor no entregó todo</p>
<p><strong>Cuando</strong> se consulta la compra</p>
<p><strong>Entonces</strong> sigue abierta hasta que el saldo llegue a cero.</p>
</blockquote>
<p><strong>CA-5. Fecha no pasada</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario digita una Fecha Entrega anterior a hoy</p>
<p><strong>Cuando</strong> intenta guardar</p>
<p><strong>Entonces</strong> el sistema rechaza: «La fecha de entrega no puede ser anterior a hoy».</p>
</blockquote>
<p><strong>CA-6. Corregir antes de guardar</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario ya llenó la fecha y otros campos</p>
<p><strong>Cuando</strong> quiere cambiar uno</p>
<p><strong>Entonces</strong> puede corregir cualquier campo sin volver a llenar todo.</p>
</blockquote>
<p><strong>CA-7. Datos de la última</strong></p>
<blockquote>
<p><strong>Dado que</strong> la cédula ya tiene compras a futuro</p>
<p><strong>Cuando</strong> el usuario la digita</p>
<p><strong>Entonces</strong> Finca, Mpio y Vereda se llenan con los de la última, editables.</p>
</blockquote>
<p><strong>CA-8. Programa al momento</strong></p>
<blockquote>
<p><strong>Dado que</strong> la cédula no pertenece al programa del especial</p>
<p><strong>Cuando</strong> el usuario elige el especial</p>
<p><strong>Entonces</strong> el aviso «CAFICULTOR NO PERTENECE A NINGUN PROGRAMA…» sale de inmediato.</p>
</blockquote>
<p><strong>CA-9. Último anuncio</strong></p>
<blockquote>
<p><strong>Dado que</strong> hoy no se publicó anuncio</p>
<p><strong>Cuando</strong> el usuario elige el especial</p>
<p><strong>Entonces</strong> la lista trae el último anuncio vigente.</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>El usuario solo digita Cédula, Fecha Entrega y Kilos, y selecciona Especial y Anuncio.</p></li>
<li><p>Al día siguiente la lista muestra los anuncios del nuevo día, no los del anterior.</p></li>
</ul></td>
</tr>
<tr class="odd">
<td><strong>Tablas afectadas</strong></td>
<td>COMPRAS_ANUNCIADAS, ANUNCIOS (lectura)</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-33 │ Facturar las entregas de una compra anunciada</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E4 — Compras a Futuro</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-21.5</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> fiel de compra, <strong>quiero</strong> facturar lo que entrega un productor descontándolo de su compra anunciada, <strong>para</strong> saber cuánto le falta por entregar.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Ver anuncios del productor</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario está en Facturar Compras Anunciadas</p>
<p><strong>Cuando</strong> digita la cédula</p>
<p><strong>Entonces</strong> se abre la ventana con todos los anuncios que tiene esa persona.</p>
</blockquote>
<p><strong>CA-2. Digitar entrega</strong></p>
<blockquote>
<p><strong>Dado que</strong> la ventana está abierta</p>
<p><strong>Cuando</strong> el usuario digita en Estado entrega los kilos sin superar el saldo</p>
<p><strong>Entonces</strong> el saldo se descuenta con ese valor y la compra continúa igual que una compra normal.</p>
</blockquote>
<p><strong>CA-3. Cumplimiento</strong></p>
<blockquote>
<p><strong>Dado que</strong> el saldo de la compra anunciada llega a cero</p>
<p><strong>Cuando</strong> se consulta de nuevo</p>
<p><strong>Entonces</strong> ese anuncio desaparece y no vuelve a aparecer.</p>
</blockquote>
<p><strong>CA-4. Salir sin facturar</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario no ha generado la factura</p>
<p><strong>Cuando</strong> intenta salir</p>
<p><strong>Entonces</strong> el sistema pregunta si está seguro, advirtiendo que la información se borrará; si sale, no se guarda nada y el saldo sigue igual.</p>
</blockquote>
<p><strong>CA-5. Kilos Netos de una vez</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario acepta la ventana con Esta Entrega</p>
<p><strong>Cuando</strong> digita Kilos Brutos</p>
<p><strong>Entonces</strong> Kilos Netos ya está lleno con Esta Entrega y el Destare se calcula solo; si Brutos es menor, Netos = Brutos.</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>Una vez generada la factura, la compra se guarda en COMPRAS, el saldo disminuye y no se puede deshacer desde esta pantalla.</p></li>
<li><p>El formulario usa las mismas reglas, fórmulas y operaciones de la compra de café seco.</p></li>
</ul></td>
</tr>
<tr class="odd">
<td><strong>Tablas afectadas</strong></td>
<td>COMPRAS, COMPRAS_ANUNCIADAS (saldo)</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-34 │ Generar el informe de un anuncio a futuro</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E4 — Compras a Futuro</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-21.6</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> Usuario, <strong>quiero</strong> generar el reporte detallado y el resumido de un anuncio en un rango de fechas, <strong>para</strong> revisar las compras hechas con ese anuncio.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Generar informes</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario está en Generar Informe Anuncios a Futuro</p>
<p><strong>Cuando</strong> digita el Anuncio, Desde Fecha y Hasta Fecha y presiona Aceptar</p>
<p><strong>Entonces</strong> se generan los dos reportes de ese anuncio entre esas fechas: el detallado y el resumido.</p>
</blockquote>
<p><strong>CA-2. Reporte detallado</strong></p>
<blockquote>
<p><strong>Dado que</strong> se generó el informe</p>
<p><strong>Cuando</strong> se revisa el reporte detallado</p>
<p><strong>Entonces</strong> muestra cada factura agrupada por tipo de café (Cod_Prod), con subtotal "Suma" por tipo y "Suma total" al final.</p>
</blockquote>
<p><strong>CA-3. Reporte resumido</strong></p>
<blockquote>
<p><strong>Dado que</strong> se generó el informe</p>
<p><strong>Cuando</strong> se revisa el reporte resumido</p>
<p><strong>Entonces</strong> muestra solo los totales del anuncio.</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>Encabezado de ambos: "COMPRAS A FUTURO — ANUNCIO", Cooperativa de Caficultores de Occidente de Nariño Ltda., NIT 891.200.986-8, Agencia y Fecha.</p></li>
<li><p>Columnas del detallado: Factura, Cédula, Fecha, Fondo, Nombre, Apellidos, KV, KN, Factor, Vr Kilo, Vr Bruto, Aporte Socio, Dcto Coop, Dcto Fro, Rete Fte, Otros Descuentos, Neto a Pagar y FP (Forma de Pago).</p></li>
<li><p>Columnas del resumido: KV, KN, Percent Ponderado, Vr Bruto, Aporte Socio, Dcto Coop, Dcto Fro, Retefuente y Neto a Pagar, con Suma Total.</p></li>
<li><p>Al pie de ambos: firmas de Fiel, Contabilidad, Operaciones y Revisoría Fiscal.</p></li>
<li><p>No guarda información.</p></li>
</ul></td>
</tr>
<tr class="odd">
<td><strong>Tablas afectadas</strong></td>
<td>COMPRAS, ANUNCIOS (lectura)</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-35 │ Generar el informe de saldo de un anuncio</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E4 — Compras a Futuro</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-21.7</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> Usuario, <strong>quiero</strong> ver quiénes pertenecen a un anuncio y cuánto les falta por entregar, <strong>para</strong> hacer seguimiento a los productores que no han cumplido.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Generar informe</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario entra a Generar Informe Saldo Anuncios</p>
<p><strong>Cuando</strong> digita el número en la ventana "Digite el número de anuncio a imprimir"</p>
<p><strong>Entonces</strong> se muestra el reporte "COMPRAS A FUTURO" con las personas de ese anuncio, los kilos anunciados, los entregados y el saldo que les falta.</p>
</blockquote>
<p><strong>CA-2. Totales</strong></p>
<blockquote>
<p><strong>Dado que</strong> se generó el reporte</p>
<p><strong>Cuando</strong> se revisan los totales</p>
<p><strong>Entonces</strong> los registros aparecen agrupados por anuncio, con subtotal "Sum" y "Suma total" de K Anun, K Entr y Saldo Kg.</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>Encabezado: "COMPRAS A FUTURO", Cooperativa de Caficultores de Occidente de Nariño Ltda., NIT 891.200.986-8 y Agencia.</p></li>
<li><p>Columnas: Fecha, Cédula, Nombre, Apellidos, K Anun, K Entr, Saldo Kg, Pr Alm Sana, Bonif, Esp y F Entrega.</p></li>
<li><p>Al pie: firmas de Fiel, Contabilidad, Operaciones y Revisoría Fiscal.</p></li>
<li><p>No guarda información.</p></li>
</ul></td>
</tr>
<tr class="odd">
<td><strong>Tablas afectadas</strong></td>
<td>COMPRAS_ANUNCIADAS (lectura)</td>
</tr>
</tbody>
</table>

**Fórmulas — HU-35**

| **Concepto** | **Fórmula**     | **Ejemplo numérico** |
|--------------|-----------------|----------------------|
| **Saldo Kg** | K Anun − K Entr | —                    |

## E5 — Suministros

Caja, cuenta corriente, cheques, empaques y caja menor del punto de compra.

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-36 │ Registrar un suministro de efectivo a caja</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E5 — Suministros</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-27.1</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> fiel de compra, <strong>quiero</strong> registrar el paso de recursos de la cuenta corriente a la caja, <strong>para</strong> tener efectivo para pagar las compras.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Registrar</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario está en Registrar Suministro Efectivo</p>
<p><strong>Cuando</strong> elige Fondo, digita Cédula, Detalle y Vr. Suministro, elige la Forma de Pago y guarda</p>
<p><strong>Entonces</strong> la Transacción se genera como PREFIJO + 1 + consecutivo (LF) o PREFIJO + 2 + consecutivo (RP), y el movimiento queda como entrada en CAJA y salida (Gastos o Comp) en SUMINISTROS.</p>
</blockquote>
<p><strong>CA-2. Saldo insuficiente</strong></p>
<blockquote>
<p><strong>Dado que</strong> el valor supera el saldo de la cuenta corriente</p>
<p><strong>Cuando</strong> el usuario guarda</p>
<p><strong>Entonces</strong> el sistema no bloquea y el saldo queda negativo.</p>
</blockquote>
<p><strong>CA-3. Salir al guardar</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario guardó el registro</p>
<p><strong>Cuando</strong> da Enter o Aceptar en el mensaje de guardado</p>
<p><strong>Entonces</strong> la pantalla se cierra y vuelve al menú; si el mensaje es de error, se queda para corregir.</p>
</blockquote>
<p><strong>CA-4. Mayúsculas</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario digita nombres, detalle o dirección en minúsculas</p>
<p><strong>Cuando</strong> escribe</p>
<p><strong>Entonces</strong> el texto se ve y se guarda en mayúsculas (salvo el correo).</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>La cédula solo acepta números; el Detalle acepta letras y números.</p></li>
<li><p>El campo Cheque recibe los últimos 4 dígitos del cheque para conciliación.</p></li>
<li><p>La Fecha es la del día. La agencia es la del Usuario o, para el Administrador, la seleccionada en el botón Agencias.</p></li>
</ul></td>
</tr>
<tr class="odd">
<td><strong>Tablas afectadas</strong></td>
<td>CAJA, SUMINISTROS</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-37 │ Consultar el movimiento de caja</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E5 — Suministros</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-27.2</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> fiel de compra, <strong>quiero</strong> ver el movimiento de caja de un fondo, <strong>para</strong> saber cuánto efectivo tengo.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Generar informe</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario está en Informe Caja</p>
<p><strong>Cuando</strong> elige el fondo y presiona Aceptar</p>
<p><strong>Entonces</strong> ve el reporte "Movimiento Caja" de la agencia actual con Trans, Fd, Fecha, Detalle, Entradas, Salidas y Saldo acumulado.</p>
</blockquote>
<p><strong>CA-2. Cancelar</strong></p>
<blockquote>
<p><strong>Dado que</strong> se muestra la ventana de fondo</p>
<p><strong>Cuando</strong> el usuario presiona Cancelar</p>
<p><strong>Entonces</strong> sale sin generar el reporte.</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>Es solo informativo.</p></li>
</ul></td>
</tr>
</tbody>
</table>

**Fórmulas — HU-37**

| **Concepto** | **Fórmula**                         | **Ejemplo numérico**              |
|--------------|-------------------------------------|-----------------------------------|
| **Saldo**    | Saldo anterior + Entradas − Salidas | 97.000.000 − 587.824 = 96.412.176 |

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-38 │ Generar la relación de cheques nuevos</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E5 — Suministros</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-27.3</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> fiel de compra, <strong>quiero</strong> generar la relación de los cheques que aún no he relacionado, <strong>para</strong> entregar solo los cheques nuevos.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Generar relación</strong></p>
<blockquote>
<p><strong>Dado que</strong> hay cheques sin relacionar</p>
<p><strong>Cuando</strong> el usuario entra a Relación Cheques</p>
<p><strong>Entonces</strong> ve el reporte con Fecha, Cédula, Nombre, Apellidos, Cheque, Por Sum y Por Comp, agrupado por agencia, y esos cheques quedan marcados como relacionados.</p>
</blockquote>
<p><strong>CA-2. Sin cheques nuevos</strong></p>
<blockquote>
<p><strong>Dado que</strong> ya se generó la relación</p>
<p><strong>Cuando</strong> el usuario sale y vuelve a entrar</p>
<p><strong>Entonces</strong> el reporte aparece vacío hasta que haya cheques nuevos.</p>
</blockquote>
<p><strong>CA-3. Exportar</strong></p>
<blockquote>
<p><strong>Dado que</strong> se generó la relación de cheques</p>
<p><strong>Cuando</strong> el usuario da «Exportar a Excel» o «Exportar a Word»</p>
<p><strong>Entonces</strong> descarga el archivo con las mismas columnas y totales; el PDF sigue disponible.</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>El encabezado muestra "Cooperativa de Caficultores de Occidente de Nariño Ltda. NIT 891.200.986-8 — Relación Cheques".</p></li>
</ul></td>
</tr>
<tr class="odd">
<td><strong>Tablas afectadas</strong></td>
<td>SUMINISTROS, COMPRAS</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-39 │ Consultar cheques por rango de fechas</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E5 — Suministros</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-27.4</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> fiel de compra, <strong>quiero</strong> ver los cheques de un rango de fechas, aunque ya estén relacionados, <strong>para</strong> volver a consultar relaciones anteriores.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Generar reporte</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario está en Rel Cheques Especial</p>
<p><strong>Cuando</strong> digita Desde Fecha y Hasta Fecha y presiona Aceptar</p>
<p><strong>Entonces</strong> ve todos los cheques del rango, relacionados o no, con el mismo formato de Relación Cheques.</p>
</blockquote>
<p><strong>CA-2. Exportar</strong></p>
<blockquote>
<p><strong>Dado que</strong> se generó la relación de cheques</p>
<p><strong>Cuando</strong> el usuario da «Exportar a Excel» o «Exportar a Word»</p>
<p><strong>Entonces</strong> descarga el archivo con las mismas columnas y totales; el PDF sigue disponible.</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>Es solo informativo.</p></li>
</ul></td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-40 │ Consultar movimientos por forma de pago</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E5 — Suministros</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-27.5</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> fiel de compra, <strong>quiero</strong> filtrar los movimientos por forma de pago y fechas, <strong>para</strong> cuadrar lo pagado en efectivo, cheque, datáfono o transferencia.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Generar reporte</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario está en Rel Formas de Pago</p>
<p><strong>Cuando</strong> elige Desde Fecha, Hasta Fecha y la Forma de Pago (EFECTIVO, TRANSFERENCIA, CHEQUE, DATÁFONO o * para todas)</p>
<p><strong>Entonces</strong> ve el "Reporte por Forma de Pago" con el Punto de Compra en el encabezado y las columnas Transacción, Fdo, Fecha, Cédula, Detalle, Entradas, Salidas y Forma de Pago.</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>Es netamente informativo.</p></li>
</ul></td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-41 │ Registrar el suministro de empaques al fiel</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E5 — Suministros</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-27.6</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> fiel de compra, <strong>quiero</strong> registrar los empaques que me suministra Operaciones, <strong>para</strong> llevar el control del inventario de empaques.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Registrar</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario está en Suministro Empaques</p>
<p><strong>Cuando</strong> elige el Tipo, digita Cédula, Detalle y Entradas y guarda</p>
<p><strong>Entonces</strong> el Id se genera como PREFIJO + 5 + SUM + consecutivo para USADO (ej.: BU5SUM001) o PREFIJO + 6 + SUM + consecutivo para NUEVO (ej.: BU6SUM001), y el registro se guarda en EMPAQUES.</p>
</blockquote>
<p><strong>CA-2. Cédula no registrada</strong></p>
<blockquote>
<p><strong>Dado que</strong> la cédula del fiel no existe en TERCEROS</p>
<p><strong>Cuando</strong> el usuario guarda</p>
<p><strong>Entonces</strong> el sistema muestra un error y no guarda.</p>
</blockquote>
<p><strong>CA-3. Salir al guardar</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario guardó el registro</p>
<p><strong>Cuando</strong> da Enter o Aceptar en el mensaje de guardado</p>
<p><strong>Entonces</strong> la pantalla se cierra y vuelve al menú; si el mensaje es de error, se queda para corregir.</p>
</blockquote>
<p><strong>CA-4. Mayúsculas</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario digita nombres, detalle o dirección en minúsculas</p>
<p><strong>Cuando</strong> escribe</p>
<p><strong>Entonces</strong> el texto se ve y se guarda en mayúsculas (salvo el correo).</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>El código SUM identifica los suministros. El préstamo de empaques usa el código PRE, así que los números nunca se repiten.</p></li>
<li><p>Cada tipo (usado / nuevo) lleva su propio consecutivo.</p></li>
<li><p>Entradas solo acepta números.</p></li>
</ul></td>
</tr>
<tr class="odd">
<td><strong>Tablas afectadas</strong></td>
<td>EMPAQUES, TERCEROS (lectura)</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-42 │ Registrar el préstamo de empaques a un caficultor</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E5 — Suministros</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-27.7</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> fiel de compra, <strong>quiero</strong> registrar los empaques que presto a un caficultor, <strong>para</strong> saber cuántos empaques están por fuera.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Registrar</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario está en Préstamo Empaques</p>
<p><strong>Cuando</strong> digita la Cédula, elige el Tipo Empaque, digita Detalle y Salidas y guarda</p>
<p><strong>Entonces</strong> el Préstamo No. se genera como PREFIJO + 5 + PRE + consecutivo para USADO (ej.: BU5PRE001) o PREFIJO + 6 + PRE + consecutivo para NUEVO (ej.: BU6PRE001), y se guarda en EMPAQUES.</p>
</blockquote>
<p><strong>CA-2. Cédula no registrada</strong></p>
<blockquote>
<p><strong>Dado que</strong> la cédula del caficultor no existe en TERCEROS</p>
<p><strong>Cuando</strong> el usuario guarda</p>
<p><strong>Entonces</strong> el sistema no guarda.</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>El código PRE identifica los préstamos. El suministro de empaques usa el código SUM, así que los números nunca se repiten.</p></li>
<li><p>Cada tipo (usado / nuevo) lleva su propio consecutivo.</p></li>
<li><p>Salidas solo acepta números.</p></li>
</ul></td>
</tr>
<tr class="odd">
<td><strong>Tablas afectadas</strong></td>
<td>EMPAQUES, TERCEROS (lectura)</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-43 │ Consultar el movimiento de empaques</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E5 — Suministros</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-27.8</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> fiel de compra, <strong>quiero</strong> ver el movimiento de empaques por tipo, <strong>para</strong> conocer el saldo de empaques nuevos y usados.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Generar informe</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario entra a Informe Empaques</p>
<p><strong>Cuando</strong> elige USADO o NUEVO en la ventana "Digite el tipo de empaque" y acepta</p>
<p><strong>Entonces</strong> ve el reporte "Empaque USADO" o "Empaque NUEVO" con Transac, Fecha, Detalle, Entradas, Salidas y Saldo acumulado.</p>
</blockquote>
<p><strong>CA-2. Origen de los movimientos</strong></p>
<blockquote>
<p><strong>Dado que</strong> hay movimientos de empaques registrados</p>
<p><strong>Cuando</strong> se genera el informe</p>
<p><strong>Entonces</strong> las entradas corresponden a los suministros de empaques (HU-41), y las salidas a los préstamos (HU-42) y a las remisiones (HU-13), estas últimas con el detalle "Remisión".</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>Es solo informativo.</p></li>
</ul></td>
</tr>
<tr class="odd">
<td><strong>Tablas afectadas</strong></td>
<td>EMPAQUES (lectura)</td>
</tr>
</tbody>
</table>

**Fórmulas — HU-43**

| **Concepto** | **Fórmula**                         | **Ejemplo numérico** |
|--------------|-------------------------------------|----------------------|
| **Saldo**    | Saldo anterior + Entradas − Salidas | 555 − 36 = 519       |

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-44 │ Ingresar los suministros de Tesorería a la cuenta corriente</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E5 — Suministros</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-27.9</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> fiel de compra, <strong>quiero</strong> registrar los recursos que Tesorería gira a la cuenta corriente, <strong>para</strong> tener actualizado el saldo de la cuenta.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Registrar</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario está en Ingresar Suministros</p>
<p><strong>Cuando</strong> digita la Cédula del fiel, elige el Fondo, digita Detalle y Valor Suministro y presiona Enter</p>
<p><strong>Entonces</strong> el Id se genera como PREFIJO + 3 + SUM + consecutivo para RP (ej.: BU3SUM001) o PREFIJO + 4 + SUM + consecutivo para LF (ej.: BU4SUM001), y el valor queda como entrada en SUMINISTROS, visible en Informe Suministros RP o LF.</p>
</blockquote>
<p><strong>CA-2. Cédula no registrada</strong></p>
<blockquote>
<p><strong>Dado que</strong> la cédula del fiel no existe</p>
<p><strong>Cuando</strong> el usuario guarda</p>
<p><strong>Entonces</strong> el sistema no guarda.</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>El código SUM identifica los suministros. Cheques Girados usa el código CHQ, así que los números nunca se repiten.</p></li>
<li><p>Cada fondo lleva su propio consecutivo.</p></li>
<li><p>La Fecha es la del día.</p></li>
</ul></td>
</tr>
<tr class="odd">
<td><strong>Tablas afectadas</strong></td>
<td>SUMINISTROS</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-45 │ Registrar un cheque girado</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E5 — Suministros</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-27.10</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> fiel de compra, <strong>quiero</strong> registrar la salida de recursos de la cuenta corriente por cheque, <strong>para</strong> que el saldo de la cuenta quede correcto sin afectar la caja.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Registrar</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario está en Cheques Girados</p>
<p><strong>Cuando</strong> digita Cédula, elige Fondo, digita Detalle, Valor Cheque y los últimos 4 dígitos del Cheque y presiona Enter</p>
<p><strong>Entonces</strong> el Id se genera como PREFIJO + 3 + CHQ + consecutivo para RP (ej.: BU3CHQ001) o PREFIJO + 4 + CHQ + consecutivo para LF (ej.: BU4CHQ001), se guarda en SUMINISTROS y la pantalla se cierra.</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>El código CHQ identifica los cheques girados. Ingresar Suministros usa el código SUM, así que los números nunca se repiten.</p></li>
<li><p>Cada fondo lleva su propio consecutivo.</p></li>
<li><p>No afecta CAJA.</p></li>
<li><p>La Fecha es la del día.</p></li>
</ul></td>
</tr>
<tr class="odd">
<td><strong>Tablas afectadas</strong></td>
<td>SUMINISTROS</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-46 │ Consultar el movimiento de la cuenta corriente</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E5 — Suministros</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-27.11</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> fiel de compra, <strong>quiero</strong> ver el movimiento de la cuenta corriente de RP o LF, <strong>para</strong> conocer su saldo.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Generar informe</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario elige Informe Suministros RP o Informe Suministros LF</p>
<p><strong>Cuando</strong> abre el reporte</p>
<p><strong>Entonces</strong> ve los suministros recibidos y las salidas (compras con cheque, cheques girados y suministros de efectivo) con Transacción, Fondo, Fecha, Detalle, Vr Suministro, Gastos o Comp y Saldo.</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>Solo aparecen las compras pagadas con cheque.</p></li>
<li><p>El saldo es acumulado y puede quedar negativo.</p></li>
<li><p>Es solo informativo.</p></li>
</ul></td>
</tr>
</tbody>
</table>

**Fórmulas — HU-46**

| **Concepto** | **Fórmula**                                    | **Ejemplo numérico**                 |
|--------------|------------------------------------------------|--------------------------------------|
| **Saldo**    | Saldo anterior + Vr Suministro − Gastos o Comp | 100.000.000 − 97.000.000 = 3.000.000 |

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-47 │ Ingresar recursos a la caja menor</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E5 — Suministros</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-27.12, RF-27.12.1</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> fiel de compra, <strong>quiero</strong> registrar los recursos que recibe la caja menor, <strong>para</strong> tener con qué pagar los gastos menores.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Registrar</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario está en Ingresar Suministros Caja Menor</p>
<p><strong>Cuando</strong> digita Detalle y Vr. Suministro, elige la Forma de Pago y presiona Enter o Guardar</p>
<p><strong>Entonces</strong> la Transacción se genera como PREFIJO + 7 + ING + consecutivo (ej.: BU7ING001), el registro queda como entrada en CAJA_MENOR y la pantalla se cierra.</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>Agencia, Fondo (siempre RP), Fecha y Cédula (campo Fiel del Registro de Control) se llenan solos.</p></li>
<li><p>La caja menor se usa para cargue y descargue, calibración del café, aseo y papelería.</p></li>
<li><p>El código ING identifica los ingresos. Los gastos de caja menor usan el código GAS, así que los números nunca se repiten.</p></li>
</ul></td>
</tr>
<tr class="odd">
<td><strong>Tablas afectadas</strong></td>
<td>CAJA_MENOR</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-48 │ Registrar un gasto de caja menor</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E5 — Suministros</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-27.12, RF-27.12.2</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> fiel de compra, <strong>quiero</strong> registrar un gasto pagado con la caja menor, <strong>para</strong> llevar el control de los gastos del punto de compra.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Registrar</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario está en Registrar Gastos Caja Menor</p>
<p><strong>Cuando</strong> digita la Cédula del beneficiario, Detalle y Valor y guarda</p>
<p><strong>Entonces</strong> el Id se genera como PREFIJO + 7 + GAS + consecutivo (ej.: BU7GAS001) y el gasto queda como salida en CAJA_MENOR.</p>
</blockquote>
<p><strong>CA-2. Cédula no registrada</strong></p>
<blockquote>
<p><strong>Dado que</strong> la cédula no existe en TERCEROS</p>
<p><strong>Cuando</strong> el usuario intenta continuar</p>
<p><strong>Entonces</strong> el sistema muestra que no está registrada y no permite continuar.</p>
</blockquote>
<p><strong>CA-3. Sin saldo</strong></p>
<blockquote>
<p><strong>Dado que</strong> la caja menor no tiene saldo suficiente</p>
<p><strong>Cuando</strong> el usuario guarda el gasto</p>
<p><strong>Entonces</strong> el sistema lo permite y el saldo queda negativo.</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>Agencia, Fondo (siempre RP) y Fecha se llenan solos.</p></li>
<li><p>El código GAS identifica los gastos. Los ingresos de caja menor usan el código ING (ej.: BU7ING001), así que los números nunca se repiten.</p></li>
</ul></td>
</tr>
<tr class="odd">
<td><strong>Tablas afectadas</strong></td>
<td>CAJA_MENOR, TERCEROS (lectura)</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-49 │ Consultar el movimiento de caja menor</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E5 — Suministros</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-27.12.3</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> fiel de compra, <strong>quiero</strong> ver los ingresos y gastos de la caja menor, <strong>para</strong> conocer su saldo.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Generar informe</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario entra a Informe Caja Menor</p>
<p><strong>Cuando</strong> abre el reporte</p>
<p><strong>Entonces</strong> ve el reporte "Movimiento Caja Menor" con Trans, Fd, Fecha, Detalle, Entradas, Salidas y Saldo acumulado.</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>Es solo informativo.</p></li>
</ul></td>
</tr>
</tbody>
</table>

## E6 — Vendedores y Terceros

Catalogación de terceros, consultas, reporte por beneficiario y cupos NESS.

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-50 │ Catalogar un tercero persona natural</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E6 — Vendedores y Terceros</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-28.1</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> fiel de compra, <strong>quiero</strong> registrar un vendedor nuevo que es persona natural, <strong>para</strong> poder comprarle café.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Elegir tipo</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario entra a Catalogar Terceros</p>
<p><strong>Cuando</strong> aparece "¿Qué tipo de vendedor va a ingresar?" y elige Persona Natural y Aceptar</p>
<p><strong>Entonces</strong> se abre el formulario de persona natural.</p>
</blockquote>
<p><strong>CA-2. Guardar</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario diligenció los campos obligatorios</p>
<p><strong>Cuando</strong> guarda</p>
<p><strong>Entonces</strong> el tercero queda registrado en la tabla TERCEROS.</p>
</blockquote>
<p><strong>CA-3. Salir al guardar</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario guardó el registro</p>
<p><strong>Cuando</strong> da Enter o Aceptar en el mensaje de guardado</p>
<p><strong>Entonces</strong> la pantalla se cierra y vuelve al menú; si el mensaje es de error, se queda para corregir.</p>
</blockquote>
<p><strong>CA-4. Mayúsculas</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario digita nombres, detalle o dirección en minúsculas</p>
<p><strong>Cuando</strong> escribe</p>
<p><strong>Entonces</strong> el texto se ve y se guarda en mayúsculas (salvo el correo).</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>Fecha Afiliación (fecha del día), Tipo (siempre C) y Agencia se llenan solos.</p></li>
<li><p>Obligatorios: Id Vendedor (cédula) y 1er Nombre.</p></li>
<li><p>Otros campos: 2o Nombre, 1er Apellido, 2o Apellido, Sexo (M / F / E), Tel / Cel, Dirección, Código Postal y Email.</p></li>
<li><p>Con Cancelar se sale sin registrar.</p></li>
</ul></td>
</tr>
<tr class="odd">
<td><strong>Tablas afectadas</strong></td>
<td>TERCEROS</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-51 │ Catalogar un tercero persona jurídica</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E6 — Vendedores y Terceros</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-28.1</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> fiel de compra, <strong>quiero</strong> registrar un vendedor nuevo que es persona jurídica, <strong>para</strong> poder comprarle café a la entidad.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Elegir tipo</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario entra a Catalogar Terceros</p>
<p><strong>Cuando</strong> elige Persona Jurídica y Aceptar</p>
<p><strong>Entonces</strong> se abre el formulario de persona jurídica.</p>
</blockquote>
<p><strong>CA-2. Guardar</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario diligenció NIT, Razón Social y Clasificación</p>
<p><strong>Cuando</strong> guarda</p>
<p><strong>Entonces</strong> el tercero queda registrado en la tabla TERCEROS.</p>
</blockquote>
<p><strong>CA-3. Salir al guardar</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario guardó el registro</p>
<p><strong>Cuando</strong> da Enter o Aceptar en el mensaje de guardado</p>
<p><strong>Entonces</strong> la pantalla se cierra y vuelve al menú; si el mensaje es de error, se queda para corregir.</p>
</blockquote>
<p><strong>CA-4. Mayúsculas</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario digita nombres, detalle o dirección en minúsculas</p>
<p><strong>Cuando</strong> escribe</p>
<p><strong>Entonces</strong> el texto se ve y se guarda en mayúsculas (salvo el correo).</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>Fecha Afiliación (fecha del día), Tipo (siempre C) y Agencia se llenan solos.</p></li>
<li><p>Id Vendedor es el NIT y es obligatorio.</p></li>
<li><p>Clasificación: Asociación o Fundación.</p></li>
<li><p>Sexo se mantiene: M / F / E, donde E es Empresa.</p></li>
<li><p>Otros campos: Tel / Cel, Dirección, Código Postal y Email.</p></li>
</ul></td>
</tr>
<tr class="odd">
<td><strong>Tablas afectadas</strong></td>
<td>TERCEROS</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-52 │ Generar el reporte de ventas de un beneficiario</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E6 — Vendedores y Terceros</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-28.2</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> fiel de compra, <strong>quiero</strong> generar el reporte de las ventas de un caficultor a la cooperativa, <strong>para</strong> entregárselo cuando lo solicite.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Un beneficiario</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario entra a Genera Inf Ventas Benef</p>
<p><strong>Cuando</strong> digita la cédula en "Ingrese el número de cédula del Beneficiario a consultar"</p>
<p><strong>Entonces</strong> se genera el reporte "Beneficiario" con las compras de la agencia actual, con la cédula y el nombre en el encabezado.</p>
</blockquote>
<p><strong>CA-2. Todos los beneficiarios</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario está en la ventana de cédula</p>
<p><strong>Cuando</strong> elige la opción de generar el reporte de todos</p>
<p><strong>Entonces</strong> se genera el reporte de todos los beneficiarios.</p>
</blockquote>
<p><strong>CA-3. Todas las agencias</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario es Administrador</p>
<p><strong>Cuando</strong> elige la opción de todas las agencias</p>
<p><strong>Entonces</strong> el reporte incluye las compras de todas las agencias.</p>
</blockquote>
<p><strong>CA-4. Subtotales por tipo de café</strong></p>
<blockquote>
<p><strong>Dado que</strong> se generó el reporte</p>
<p><strong>Cuando</strong> se revisan los totales</p>
<p><strong>Entonces</strong> las compras aparecen agrupadas por tipo de café (Cod_Prod), con un subtotal "Suma" por cada tipo.</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>Columnas: Agencia, Factura, Fecha, Fdo, KVerdes, KNetos, Porc, Vr. Bruto, Ap. Socio, Dcto Coop, Dcto Fro, Retefte, Ot Dsctos, Neto Pagado y Esp.</p></li>
<li><p>La columna Porc es el Factor de la compra.</p></li>
<li><p>El encabezado muestra "Cooperativa de Caficultores de Occidente de Nariño Ltda. NIT 891.200.986-8".</p></li>
<li><p>Es solo informativo.</p></li>
</ul></td>
</tr>
<tr class="odd">
<td><strong>Tablas afectadas</strong></td>
<td>COMPRAS, TERCEROS (lectura)</td>
</tr>
</tbody>
</table>

**Fórmulas — HU-52**

| **Concepto**        | **Fórmula**                                                                              | **Ejemplo numérico**             |
|---------------------|------------------------------------------------------------------------------------------|----------------------------------|
| **Suma (subtotal)** | Σ de KNetos, Vr. Bruto, Ap. Socio, Dcto Coop, Dcto Fro, Retefte, Ot Dsctos y Neto Pagado | 440 + 1.000 + 250 = 1.690 KNetos |

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-53 │ Consultar la información de los terceros</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E6 — Vendedores y Terceros</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-28.3</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> Administrador o Usuario, <strong>quiero</strong> consultar la información de todos los terceros, <strong>para</strong> verificar sus datos sin modificarlos.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Navegar</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario está en Consultar Asociados</p>
<p><strong>Cuando</strong> usa las flechas anterior / siguiente</p>
<p><strong>Entonces</strong> recorre uno por uno todos los terceros de todas las agencias.</p>
</blockquote>
<p><strong>CA-2. Buscar</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario conoce la cédula</p>
<p><strong>Cuando</strong> la digita en el buscador</p>
<p><strong>Entonces</strong> se muestra directamente ese tercero.</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>Ningún campo es editable.</p></li>
<li><p>Se muestran todos los campos de la pantalla actual: IdAsociado, nombres y apellidos, Agencia, FechaNacim, LugarNacimi, EstadoCivil, CedulaCafet, Direccion, Telefono, FechaAfiliac, Acta, Aceptado, Habil, Retirado, Fallecido, Observacion, Tipo, Emp_Transp, Vehiculo, Exportado, Asociacion, Nuevo, Ciu, Sexo y Pais.</p></li>
</ul></td>
</tr>
<tr class="odd">
<td><strong>Tablas afectadas</strong></td>
<td>TERCEROS (lectura)</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-54 │ Actualizar los cupos NESS desde un archivo Excel</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E6 — Vendedores y Terceros</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-28.4</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> Administrador, <strong>quiero</strong> cargar el archivo Excel con los cupos de NESPRESSO, RN4C y LEY HARVEST, <strong>para</strong> mantener actualizados los cupos de los caficultores.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Archivo válido</strong></p>
<blockquote>
<p><strong>Dado que</strong> el Administrador está en Actualiza Cupos NESS</p>
<p><strong>Cuando</strong> usa "Cargar archivo" y selecciona desde su computador un .xlsx con las columnas CEDULA, NOMBRES, PROGRAMA y CUPO</p>
<p><strong>Entonces</strong> el sistema borra todo el contenido de la tabla NESS, la llena con los datos del archivo y muestra "Cupos actualizados correctamente".</p>
</blockquote>
<p><strong>CA-2. Columnas incorrectas</strong></p>
<blockquote>
<p><strong>Dado que</strong> el archivo no tiene alguna de las columnas o su nombre no coincide</p>
<p><strong>Cuando</strong> el Administrador lo carga</p>
<p><strong>Entonces</strong> el sistema muestra un error, no actualiza y la tabla NESS queda sin cambios.</p>
</blockquote>
<p><strong>CA-3. Formato no permitido</strong></p>
<blockquote>
<p><strong>Dado que</strong> el archivo no es Excel (.xlsx)</p>
<p><strong>Cuando</strong> el Administrador intenta cargarlo</p>
<p><strong>Entonces</strong> el sistema no lo acepta.</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>Solo el Administrador tiene acceso; los Usuarios no ven la opción.</p></li>
<li><p>En Access el archivo se leía de la unidad D; en la nube se carga desde el navegador.</p></li>
</ul></td>
</tr>
<tr class="odd">
<td><strong>Tablas afectadas</strong></td>
<td>NESS (reemplazo total)</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-55 │ Consultar los cupos NESS</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E6 — Vendedores y Terceros</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-28.5</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> Administrador o Usuario, <strong>quiero</strong> consultar los cupos de los caficultores, <strong>para</strong> saber cuánto cupo tiene cada uno.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Consultar</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario está en Consulta Cupos Ness</p>
<p><strong>Cuando</strong> abre la pantalla</p>
<p><strong>Entonces</strong> ve la tabla NESS con CEDULA, NOMBRES, PROGRAMA y CUPO.</p>
</blockquote>
<p><strong>CA-2. Filtrar</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario conoce la cédula</p>
<p><strong>Cuando</strong> la digita en el buscador</p>
<p><strong>Entonces</strong> se filtra la tabla por esa cédula.</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>No permite editar ni eliminar información.</p></li>
</ul></td>
</tr>
<tr class="odd">
<td><strong>Tablas afectadas</strong></td>
<td>NESS (lectura)</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-63 │ Generar el informe de ventas de beneficiario por fechas</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E6 — Vendedores y Terceros</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-28.2.1</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Media</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> Usuario, <strong>quiero</strong> generar las ventas de un beneficiario (o de todos) en un rango de fechas, <strong>para</strong> conocer lo que cada caficultor le vendió a la cooperativa.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Generar</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario elige cédula o «Todos», punto de compra y Desde/Hasta</p>
<p><strong>Cuando</strong> da Aceptar</p>
<p><strong>Entonces</strong> obtiene el PDF con subtotales por tipo de café.</p>
</blockquote>
<p><strong>CA-2. Fechas al revés</strong></p>
<blockquote>
<p><strong>Dado que</strong> Desde es posterior a Hasta</p>
<p><strong>Cuando</strong> da Aceptar</p>
<p><strong>Entonces</strong> el sistema lo rechaza.</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>Solo lectura.</p></li>
</ul></td>
</tr>
<tr class="odd">
<td><strong>Tablas afectadas</strong></td>
<td>COMPRAS, TERCEROS (lectura)</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-64 │ Consultar los saldos de cupos NESS</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E6 — Vendedores y Terceros</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-28.5</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Media</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> Usuario, <strong>quiero</strong> ver el cupo, lo facturado y el saldo NESS de los caficultores de mi punto, <strong>para</strong> saber cuánto más les puedo comprar por programa.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Consultar</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario elige el punto de compra</p>
<p><strong>Cuando</strong> da Aceptar</p>
<p><strong>Entonces</strong> ve Cédula, Nombres, Programa, Cupo, Facturados y Saldo, sin notas técnicas en pantalla.</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>Solo cuenta especiales NESPRESSO, RAINFOREST, NESPRESSO LATE HARVEST y REGIONAL NARIÑO 4C, como en Access.</p></li>
</ul></td>
</tr>
<tr class="odd">
<td><strong>Tablas afectadas</strong></td>
<td>NESS, COMPRAS (lectura)</td>
</tr>
</tbody>
</table>

## E7 — Inventarios y Remisión

Salida de café con remisión y remesa, reimpresión, anulación, desmarcar remesas viejas, reportes de inventario y conductores.

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-56 │ Registrar una salida de café (remisión)</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E7 — Inventarios y Remisión</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-22.1, RF-11</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> Usuario, <strong>quiero</strong> sacar de la bodega las facturas de un tipo de café en una remisión, <strong>para</strong> despachar el café y enviar su remesa en un solo paso.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Filtrar por tipo</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario eligió el fondo</p>
<p><strong>Cuando</strong> elige el Tipo de café</p>
<p><strong>Entonces</strong> ve solo las facturas con saldo de ese tipo, ordenadas por fecha y factura.</p>
</blockquote>
<p><strong>CA-2. Cambiar de tipo</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario ya marcó facturas</p>
<p><strong>Cuando</strong> cambia el tipo de café</p>
<p><strong>Entonces</strong> la lista se recarga y lo marcado se limpia.</p>
</blockquote>
<p><strong>CA-3. Guardar</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario marcó facturas y digitó el empaque</p>
<p><strong>Cuando</strong> da Guardar Remisión</p>
<p><strong>Entonces</strong> se imprime la remisión, se genera la remesa con el mismo número y se ofrecen los cuatro archivos.</p>
</blockquote>
<p><strong>CA-4. Sin marcar</strong></p>
<blockquote>
<p><strong>Dado que</strong> no hay facturas marcadas</p>
<p><strong>Cuando</strong> da Guardar Remisión</p>
<p><strong>Entonces</strong> el sistema no guarda.</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>Todas las facturas deben ser del mismo fondo.</p></li>
<li><p>Cada factura sale completa.</p></li>
</ul></td>
</tr>
<tr class="odd">
<td><strong>Tablas afectadas</strong></td>
<td>INVENTARIO, REMISIONES, REMESAS, COMPRAS, EMPAQUES</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-57 │ Reimprimir y anular una remisión</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E7 — Inventarios y Remisión</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-22.2</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador, Usuario (anular: Administrador o permiso ANULAR_REMISION)</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> Usuario, <strong>quiero</strong> buscar una remisión, reimprimirla, volver a bajar sus archivos y anularla si hubo un error, <strong>para</strong> corregir una salida sin perder la trazabilidad.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Buscar</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario digita el número (ej.: TA0969)</p>
<p><strong>Cuando</strong> da Aceptar</p>
<p><strong>Entonces</strong> ve la remisión en PDF y los cuatro archivos de su remesa.</p>
</blockquote>
<p><strong>CA-2. Anular</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario tiene el permiso y la remisión está vigente</p>
<p><strong>Cuando</strong> da Anular Remisión y confirma</p>
<p><strong>Entonces</strong> la remisión queda ANULADA, el inventario y los empaques se devuelven, sus facturas vuelven a estar disponibles y salen de la remesa; queda en el Historial.</p>
</blockquote>
<p><strong>CA-3. Foco seguro</strong></p>
<blockquote>
<p><strong>Dado que</strong> aparece la confirmación de anular</p>
<p><strong>Cuando</strong> el usuario da Enter sin mirar</p>
<p><strong>Entonces</strong> no se anula, porque el foco está en «No».</p>
</blockquote>
<p><strong>CA-4. Sin permiso</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario no tiene el permiso</p>
<p><strong>Cuando</strong> busca la remisión</p>
<p><strong>Entonces</strong> no ve el botón Anular.</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>Una remisión anulada no se puede anular otra vez.</p></li>
</ul></td>
</tr>
<tr class="odd">
<td><strong>Tablas afectadas</strong></td>
<td>REMISIONES, REMESAS, INVENTARIO, EMPAQUES</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-58 │ Desmarcar una remesa antigua sin remisión</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E7 — Inventarios y Remisión</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-22.2</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Media</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> Administrador, <strong>quiero</strong> desmarcar una remesa vieja que no tiene remisión, <strong>para</strong> corregir remesas de Access o hechas antes con Genera Remesa.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Desmarcar</strong></p>
<blockquote>
<p><strong>Dado que</strong> el Administrador busca una remesa sin remisión</p>
<p><strong>Cuando</strong> confirma Desmarcar remesa</p>
<p><strong>Entonces</strong> sus compras vuelven a pendientes, se reversan los empaques y queda en el Historial.</p>
</blockquote>
<p><strong>CA-2. Con remisión</strong></p>
<blockquote>
<p><strong>Dado que</strong> la remesa tiene remisión</p>
<p><strong>Cuando</strong> intenta desmarcarla</p>
<p><strong>Entonces</strong> el sistema avisa que se deshace con Anular Remisión.</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>Solo el Administrador ve la opción.</p></li>
</ul></td>
</tr>
<tr class="odd">
<td><strong>Tablas afectadas</strong></td>
<td>REMESAS, COMPRAS, EMPAQUES</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-59 │ Consultar el inventario por especial o por código</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E7 — Inventarios y Remisión</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-22.3</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Media</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> Usuario, <strong>quiero</strong> ver las entradas, salidas y el saldo de un especial o de un código de producto, <strong>para</strong> controlar lo que hay en bodega.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Generar</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario elige el especial o el código</p>
<p><strong>Cuando</strong> da Aceptar</p>
<p><strong>Entonces</strong> obtiene el PDF con entradas, salidas y saldo.</p>
</blockquote>
<p><strong>CA-2. Sin movimientos</strong></p>
<blockquote>
<p><strong>Dado que</strong> el producto no tiene movimientos</p>
<p><strong>Cuando</strong> da Aceptar</p>
<p><strong>Entonces</strong> el sistema muestra «No hay movimientos de ese producto en &lt;año&gt;».</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>Desde enero el reporte arranca con el saldo inicial del año anterior (RF-32).</p></li>
</ul></td>
</tr>
<tr class="odd">
<td><strong>Tablas afectadas</strong></td>
<td>INVENTARIO (lectura)</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-60 │ Registrar o actualizar un conductor</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E7 — Inventarios y Remisión</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-22.4</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Media</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> Usuario, <strong>quiero</strong> registrar o actualizar los datos del conductor y su vehículo, <strong>para</strong> que aparezcan en la remisión.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Guardar</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario digitó los datos</p>
<p><strong>Cuando</strong> da Actualiza Conductor y acepta el mensaje</p>
<p><strong>Entonces</strong> los datos quedan en mayúsculas y la pantalla vuelve al menú de Inventarios.</p>
</blockquote>
<p><strong>CA-2. Cédula existente</strong></p>
<blockquote>
<p><strong>Dado que</strong> la cédula ya existe como tercero</p>
<p><strong>Cuando</strong> intenta crearla</p>
<p><strong>Entonces</strong> el sistema avisa «Ya existe un caficultor/conductor con esa cedula».</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>Los textos quedan en mayúsculas.</p></li>
</ul></td>
</tr>
<tr class="odd">
<td><strong>Tablas afectadas</strong></td>
<td>TERCEROS</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-73 │ Remisión y anuncio con las iniciales del punto</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E7 — Inventarios y Remisión</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-08, RF-11, RF-12</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Usuario, Administrador</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> fiel de compra, <strong>quiero</strong> que la remisión, el anuncio y los archivos de la remesa lleven las iniciales de mi punto como en Access, <strong>para</strong> que Operaciones, Open y Almacafé los reconozcan.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Remisión</strong></p>
<blockquote>
<p><strong>Dado que</strong> la última remisión de Yacuanquer en Access fue YA0610</p>
<p><strong>Cuando</strong> registro una salida</p>
<p><strong>Entonces</strong> la remisión y su remesa salen como YA0611.</p>
</blockquote>
<p><strong>CA-2. Archivos</strong></p>
<blockquote>
<p><strong>Dado que</strong> la remisión YA0611 es de NESPRESSO - FTUSA</p>
<p><strong>Cuando</strong> genero los archivos</p>
<p><strong>Entonces</strong> se llaman ParaOperacionesYA0611NESPRESSO - FTUSA.xlsx, ParaOpen…, ParaAlmacafe… y GeneraPlano….</p>
</blockquote>
<p><strong>CA-3. Anuncio</strong></p>
<blockquote>
<p><strong>Dado que</strong> se publica el anuncio 4556 en Yacuanquer</p>
<p><strong>Cuando</strong> lo veo en pantalla o en un reporte</p>
<p><strong>Entonces</strong> aparece como YA4556.</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><p><strong>•</strong> El prefijo sale de las remisiones de Access de cada punto (PÑ, STM…) y el Administrador lo puede cambiar.</p>
<p><strong>•</strong> Sin prefijo no se genera remisión ni anuncio y sale un aviso.</p></td>
</tr>
</tbody>
</table>

## E8 — Control y Auditoría

Alerta y bloqueo por resolución DIAN e historial de cambios.

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-61 │ Recibir la alerta de vencimiento de la resolución DIAN</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E8 — Control y Auditoría</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-30</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador, Usuario con permiso de Registro de Control</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> Administrador, <strong>quiero</strong> que el sistema me avise antes de que venza la resolución DIAN de una agencia, <strong>para</strong> registrar la nueva a tiempo y que no se detengan las compras.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Alerta</strong></p>
<blockquote>
<p><strong>Dado que</strong> faltan 10 días o menos para el vencimiento</p>
<p><strong>Cuando</strong> el Administrador entra a la app</p>
<p><strong>Entonces</strong> ve «La resolución DIAN de &lt;agencia&gt; vence el dd/mm/aaaa (faltan N días)…».</p>
</blockquote>
<p><strong>CA-2. Bloqueo</strong></p>
<blockquote>
<p><strong>Dado que</strong> pasó el día del vencimiento o se agotó el rango</p>
<p><strong>Cuando</strong> un usuario intenta facturar</p>
<p><strong>Entonces</strong> el servidor no lo permite y explica que se debe registrar la nueva resolución.</p>
</blockquote>
<p><strong>CA-3. Se quita sola</strong></p>
<blockquote>
<p><strong>Dado que</strong> el Administrador registra la resolución nueva</p>
<p><strong>Cuando</strong> vuelve a entrar</p>
<p><strong>Entonces</strong> la alerta y el bloqueo desaparecen.</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>Los cajeros no ven la alerta; solo el bloqueo cuando aplica.</p></li>
<li><p>Umbral de pocos números: 100 (por confirmar).</p></li>
</ul></td>
</tr>
<tr class="odd">
<td><strong>Tablas afectadas</strong></td>
<td>REGISTRO_CONTROL, COMPRAS</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-62 │ Consultar el historial de cambios</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E8 — Control y Auditoría</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-31</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Media</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> Administrador, <strong>quiero</strong> ver quién cambió qué y cuándo, con el antes y el después, <strong>para</strong> tener trazabilidad de los cambios sensibles.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Consultar</strong></p>
<blockquote>
<p><strong>Dado que</strong> el Administrador elige Qué, Agencia, Usuario y fechas</p>
<p><strong>Cuando</strong> consulta</p>
<p><strong>Entonces</strong> ve los cambios con usuario, fecha, antes y después; las contraseñas solo dicen «cambiada».</p>
</blockquote>
<p><strong>CA-2. Fechas al revés</strong></p>
<blockquote>
<p><strong>Dado que</strong> Desde es posterior a Hasta</p>
<p><strong>Cuando</strong> consulta</p>
<p><strong>Entonces</strong> el sistema muestra «La fecha Desde no puede ser posterior la fecha Hasta».</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>Solo el Administrador.</p></li>
</ul></td>
</tr>
<tr class="odd">
<td><strong>Tablas afectadas</strong></td>
<td>HISTORIAL_CAMBIOS</td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-72 │ Generar el contabilizado</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E8 — Control y Auditoría</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-29</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> Administrador, <strong>quiero</strong> generar los archivos de contabilidad de las compras nuevas, <strong>para</strong> que contabilidad las registre igual que con Access y no se repitan.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Ver lo pendiente</strong></p>
<blockquote>
<p><strong>Dado que</strong> hay compras nuevas en varios puntos</p>
<p><strong>Cuando</strong> abro Contabilizado</p>
<p><strong>Entonces</strong> veo por punto y por fondo cuántas compras y cuánto valor están por contabilizar.</p>
</blockquote>
<p><strong>CA-2. Generar</strong></p>
<blockquote>
<p><strong>Dado que</strong> hay compras en 0</p>
<p><strong>Cuando</strong> doy Generar</p>
<p><strong>Entonces</strong> se descarga un .zip con ArchPlano.xlsx y ArchPlanoDS.xlsx y esas compras quedan en 1.</p>
</blockquote>
<p><strong>CA-3. Sin repetir</strong></p>
<blockquote>
<p><strong>Dado que</strong> ya generé el contabilizado</p>
<p><strong>Cuando</strong> doy Generar otra vez, o doble clic</p>
<p><strong>Entonces</strong> no se repite nada; sin pendientes aparece «No hay compras nuevas por contabilizar».</p>
</blockquote>
<p><strong>CA-4. Agencia incompleta</strong></p>
<blockquote>
<p><strong>Dado que</strong> a Buesaco 2 le faltan sus códigos contables</p>
<p><strong>Cuando</strong> doy Generar</p>
<p><strong>Entonces</strong> las demás agencias se contabilizan y Buesaco 2 sale en un aviso con sus compras en 0.</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><p><strong>•</strong> Lo cargado de Access entra contabilizado.</p>
<p><strong>•</strong> Las anuladas no generan líneas.</p>
<p><strong>•</strong> Las cuentas y los códigos por agencia los edita el Administrador.</p></td>
</tr>
</tbody>
</table>

## E9 — Manejo por año

Trabajo por año sin cierre ni borrado: las tablas se van llenando, se filtra por año y los saldos se calculan con toda la historia.

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>HU-65 │ Trabajar por año sin cierre</strong></td>
</tr>
<tr class="even">
<td><strong>Épica</strong></td>
<td>E9 — Manejo por año</td>
</tr>
<tr class="odd">
<td><strong>Origen</strong></td>
<td>RF-32</td>
</tr>
<tr class="even">
<td><strong>Rol</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="odd">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="even">
<td><strong>Historia</strong></td>
<td><strong>Como</strong> Usuario, <strong>quiero</strong> que al empezar el año se vea el año nuevo y lo pendiente del anterior siga disponible, sin cierre ni borrado, <strong>para</strong> que los saldos y pendientes sigan correctos en enero.</td>
</tr>
<tr class="odd">
<td><strong>Criterios de aceptación</strong></td>
<td><p><strong>CA-1. Saldos en enero</strong></p>
<blockquote>
<p><strong>Dado que</strong> hay café comprado en diciembre sin despachar</p>
<p><strong>Cuando</strong> el usuario hace una remisión en enero</p>
<p><strong>Entonces</strong> ese café aparece con su saldo y valor.</p>
</blockquote>
<p><strong>CA-2. Saldo inicial</strong></p>
<blockquote>
<p><strong>Dado que</strong> cambió el año</p>
<p><strong>Cuando</strong> el usuario genera un informe de inventario o de suministros</p>
<p><strong>Entonces</strong> la primera fila es «Saldo inicial — viene de &lt;año anterior&gt;», calculada.</p>
</blockquote>
<p><strong>CA-3. Filtro de año</strong></p>
<blockquote>
<p><strong>Dado que</strong> el usuario abre una consulta o informe</p>
<p><strong>Cuando</strong> no elige año</p>
<p><strong>Entonces</strong> ve el año en curso y puede elegir años anteriores en el filtro.</p>
</blockquote>
<p><strong>CA-4. Pendientes</strong></p>
<blockquote>
<p><strong>Dado que</strong> quedó algo pendiente en diciembre (compras sin remisión, compras a futuro, cupos, datáfono, cheques)</p>
<p><strong>Cuando</strong> cambia el año</p>
<p><strong>Entonces</strong> sigue disponible en enero.</p>
</blockquote></td>
</tr>
<tr class="even">
<td><strong>Validaciones</strong></td>
<td><ul>
<li><p>Nunca se borran, mueven ni copian datos de años anteriores; no hay cierre.</p></li>
</ul></td>
</tr>
<tr class="odd">
<td><strong>Tablas afectadas</strong></td>
<td>Todas (lectura)</td>
</tr>
</tbody>
</table>

# 5. Requerimientos pendientes de levantamiento

Requerimientos con reglas por levantar o en definición al 23 de noviembre de 2026:

| **Requerimiento** | **Nombre** | **Módulo** | **Estado**                               |
|-------------------|------------|------------|------------------------------------------|
| —                 | Ninguno    | —          | Todos los requerimientos están definidos |

# 6. Control de cambios — versión 1.4

| **Historia** | **Cambio**                                                                                     |
|--------------|------------------------------------------------------------------------------------------------|
| **HU-72**    | Nueva: Generar el contabilizado (RF-29).                                                       |
| **HU-73**    | Nueva: remisión, anuncio y archivos con las iniciales del punto (RF-08, RF-11, RF-12).         |
| **Ejemplos** | Números de remisión y archivos con el formato nuevo (TA0969, ParaOpenTA0970NESPRESSO - FTUSA). |
| **Portada**  | Documento base RF v1.7.                                                                        |

## 6.1 Control de cambios — versión 1.3 (anterior)

| **Historia**      | **Cambio**                                                                                          |
|-------------------|-----------------------------------------------------------------------------------------------------|
| **HU-66 a HU-68** | Nuevas: editar y eliminar usuarios, trabajar en varias agencias y ver la contraseña (RF-07, RF-34). |
| **HU-69**         | Nueva: Aplicar todos y Guardar todos en Actualizar Anuncio con Factor (RF-08).                      |
| **HU-70, HU-71**  | Nuevas: Simulador de compra y trabajo con lo migrado de Access (RF-33, RF-35).                      |
| **2. Épicas**     | Se actualizan las historias de E1, E2 y E3.                                                         |
| **Portada**       | Documento base RF v1.6; nombre del autor corregido; aprobación.                                     |

## 6.2 Control de cambios — versión 1.2 (anterior)

| **Historia**                                 | **Cambio**                                                                                                                                                              |
|----------------------------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **Épicas**                                   | Se agregan E7 Inventarios y Remisión, E8 Control y Auditoría y E9 Manejo por año (sin cierre).                                                                          |
| **HU-04, HU-05, HU-07, HU-08**               | Acceso a Tablas con permisos y columna año; corrección con antes/después; validaciones del Registro de Control; contraseña de 8 caracteres y editar arriba.             |
| **HU-13, HU-14**                             | La remesa se genera al guardar la remisión, con el mismo número y archivos como Access.                                                                                 |
| **HU-15 a HU-24**                            | Precio con que empezó la compra, validación al dar Enter, retención 0,5 % sobre el acumulado diario, Enter al cerrar mensajes y liquidación igual en todas las compras. |
| **HU-25 a HU-27**                            | Anular con permiso y foco seguro; Reporte Anuncio como Access; Compras por Fecha a Excel.                                                                               |
| **HU-29 a HU-33**                            | Saldo del cupo, Kilos con Cupo, Kilos Netos = Esta Entrega, Anunciadas de Hoy por fecha de registro y reglas de Compras a Futuro.                                       |
| **HU-36, HU-38, HU-39, HU-41, HU-50, HU-51** | Salir al guardar, mayúsculas y exportar a Excel y Word.                                                                                                                 |
| **HU-56 a HU-65**                            | Historias nuevas de inventarios y remisión, resolución DIAN, historial, informes de beneficiario por fechas, saldos NESS y manejo por año.                              |
