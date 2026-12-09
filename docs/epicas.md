**Épicas del Sistema de Compras de Café**

Sistema de Compras de Café — Migración de Access a aplicación web

*Cooperativa de Caficultores de Occidente de Nariño — Café Occidente*

| **Dato**                    | **Valor**                                                                     |
|-----------------------------|-------------------------------------------------------------------------------|
| **Versión**                 | 1.2                                                                           |
| **Fecha**                   | 8 de diciembre de 2026                                                        |
| **Elaborado por**           | Daniers Alexander Solarte Limas — Practicante de Ingeniería de Software       |
| **Fuente**                  | Especificación de Requerimientos Funcionales v1.5 e Historias de Usuario v1.2 |
| **Documento base**          | Requerimientos Funcionales v1.7 e Historias de Usuario v1.4                   |
| **Revisado y aprobado por** | Juan Manuel — revisión visual (sin firma)                                     |

# 1. Introducción

## 1.1 Propósito

Este documento agrupa el trabajo del nuevo sistema web de compras de café en épicas: bloques grandes de funcionalidad con un objetivo de negocio. Cada épica reúne sus requerimientos funcionales (RF) y sus historias de usuario (HU), y define cuándo se considera terminada.

## 1.2 Estructura de cada épica

| **Elemento**                   | **Contenido**                                                           |
|--------------------------------|-------------------------------------------------------------------------|
| **Objetivo**                   | Para qué sirve la épica al negocio.                                     |
| **Alcance**                    | Qué funcionalidades incluye.                                            |
| **Actores**                    | Quién la usa.                                                           |
| **Requerimientos / Historias** | RF e HU que la componen.                                                |
| **Criterios de terminado**     | Condiciones para darla por terminada.                                   |
| **Estado**                     | Terminada, En verificación o En definición, al 23 de noviembre de 2026. |

# 2. Resumen de épicas

| **Épica** | **Nombre**                 | **RF**                                     | **HU**                             | **Estado**      |
|-----------|----------------------------|--------------------------------------------|------------------------------------|-----------------|
| **E1**    | Seguridad y Administración | RF-01 a RF-07, RF-05.1, RF-34              | HU-01 a HU-09, HU-66 a HU-68       | Terminada       |
| **E2**    | Anuncios de precios        | RF-08, RF-09                               | HU-10 a HU-12, HU-69               | Terminada       |
| **E3**    | Compras                    | RF-10 a RF-20, RF-23 a RF-26, RF-33, RF-35 | HU-13 a HU-28, HU-70, HU-71        | En verificación |
| **E4**    | Compras a Futuro           | RF-21 a RF-21.5                            | HU-29 a HU-35                      | Terminada       |
| **E5**    | Suministros                | RF-27 a RF-27.12                           | HU-36 a HU-49                      | Terminada       |
| **E6**    | Vendedores y Terceros      | RF-28 a RF-28.5                            | HU-50 a HU-55, HU-63, HU-64        | Terminada       |
| **E7**    | Inventarios y Remisión     | RF-11, RF-12, RF-22 a RF-22.4              | HU-13, HU-14, HU-56 a HU-60, HU-73 | En verificación |
| **E8**    | Control y Auditoría        | RF-29 a RF-31                              | HU-61, HU-62, HU-72                | Terminada       |
| **E9**    | Manejo por año             | RF-32                                      | HU-65                              | En verificación |

# 3. Detalle de épicas

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>E1 | Seguridad y Administración</strong></td>
</tr>
<tr class="even">
<td><strong>Objetivo</strong></td>
<td>Controlar quién entra al sistema, qué puede hacer y con qué parámetros trabaja cada agencia.</td>
</tr>
<tr class="odd">
<td><strong>Alcance</strong></td>
<td><p><strong>•</strong> Ingreso, bloqueo por intentos y sesión de 8 horas.</p>
<p><strong>•</strong> Menús por rol y selección de agencia de trabajo del Administrador.</p>
<p><strong>•</strong> Permisos temporales a usuarios.</p>
<p><strong>•</strong> Acceso a Tablas (consulta).</p>
<p><strong>•</strong> Corregir Compra.</p>
<p><strong>•</strong> Registro de Control por agencia (parámetros, resolución DIAN, retención).</p>
<p><strong>•</strong> Usuarios y Agencias.</p>
<p><strong>•</strong> Editar y eliminar usuarios, contraseña con botón de ojo.</p>
<p><strong>•</strong> Agencias permitidas por usuario y pregunta «¿En qué agencia trabaja hoy?».</p></td>
</tr>
<tr class="even">
<td><strong>Actores</strong></td>
<td>Administrador, Usuario con permiso</td>
</tr>
<tr class="odd">
<td><strong>Requerimientos</strong></td>
<td>RF-01 a RF-07, RF-05.1, RF-34</td>
</tr>
<tr class="even">
<td><strong>Historias</strong></td>
<td>HU-01 a HU-09, HU-66 a HU-68</td>
</tr>
<tr class="odd">
<td><strong>Criterios de terminado</strong></td>
<td><p><strong>•</strong> Cada rol ve solo sus opciones y el servidor rechaza accesos no permitidos.</p>
<p><strong>•</strong> Los parámetros se leen del Registro de Control, ninguno fijo en el código.</p>
<p><strong>•</strong> Las acciones sensibles quedan en el Historial.</p></td>
</tr>
<tr class="even">
<td><strong>Estado</strong></td>
<td>Terminada</td>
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
<td colspan="2"><strong>E2 | Anuncios de precios</strong></td>
</tr>
<tr class="even">
<td><strong>Objetivo</strong></td>
<td>Publicar a diario los precios de compra de cada tipo de café por agencia.</td>
</tr>
<tr class="odd">
<td><strong>Alcance</strong></td>
<td><p><strong>•</strong> Anuncios con factor (café seco y especiales).</p>
<p><strong>•</strong> Anuncios de pasilla y café verde.</p>
<p><strong>•</strong> Uso del anuncio con que empezó la compra.</p>
<p><strong>•</strong> «Aplicar todos» y «Guardar todos» en el anuncio con factor, sin duplicar.</p></td>
</tr>
<tr class="even">
<td><strong>Actores</strong></td>
<td>Administrador</td>
</tr>
<tr class="odd">
<td><strong>Requerimientos</strong></td>
<td>RF-08, RF-09</td>
</tr>
<tr class="even">
<td><strong>Historias</strong></td>
<td>HU-10 a HU-12, HU-69</td>
</tr>
<tr class="odd">
<td><strong>Criterios de terminado</strong></td>
<td><p><strong>•</strong> Las compras toman el último anuncio vigente de su agencia, fondo y especial.</p>
<p><strong>•</strong> Un cambio de precio no altera una compra que ya estaba en curso.</p></td>
</tr>
<tr class="even">
<td><strong>Estado</strong></td>
<td>Terminada</td>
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
<td colspan="2"><strong>E3 | Compras</strong></td>
</tr>
<tr class="even">
<td><strong>Objetivo</strong></td>
<td>Registrar las compras de café y emitir el documento soporte con los cálculos correctos.</td>
</tr>
<tr class="odd">
<td><strong>Alcance</strong></td>
<td><p><strong>•</strong> Compras de café seco, verde y pasilla.</p>
<p><strong>•</strong> Liquidación, retención acumulada diaria (0,5 %) y formas de pago.</p>
<p><strong>•</strong> Documento soporte con la resolución DIAN.</p>
<p><strong>•</strong> Anular documento.</p>
<p><strong>•</strong> Reporte Anuncio (como Access), Compras por Fecha (PDF y Excel) y Consultar Compras.</p>
<p><strong>•</strong> Simulador de compra (sin guardar).</p>
<p><strong>•</strong> Trabajo con los datos migrados de Access.</p></td>
</tr>
<tr class="even">
<td><strong>Actores</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="odd">
<td><strong>Requerimientos</strong></td>
<td>RF-10 a RF-20, RF-23 a RF-26, RF-33, RF-35</td>
</tr>
<tr class="even">
<td><strong>Historias</strong></td>
<td>HU-13 a HU-28, HU-70, HU-71</td>
</tr>
<tr class="odd">
<td><strong>Criterios de terminado</strong></td>
<td><p><strong>•</strong> Los cálculos coinciden con FormulaFactorr.xlsx y con Access.</p>
<p><strong>•</strong> La liquidación se ve igual en todas las pantallas de compra.</p>
<p><strong>•</strong> Validaciones al dar Enter y mensajes que se cierran con Enter.</p>
<p><strong>•</strong> Reportes y exportaciones aprobados por el área.</p></td>
</tr>
<tr class="even">
<td><strong>Estado</strong></td>
<td>En verificación</td>
</tr>
<tr class="odd">
<td><strong>Notas</strong></td>
<td>Pendiente de la prueba a mano final con el área.</td>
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
<td colspan="2"><strong>E4 | Compras a Futuro</strong></td>
</tr>
<tr class="even">
<td><strong>Objetivo</strong></td>
<td>Manejar cupos por anuncio y compromisos de entrega de los productores, y facturarlos contra su saldo.</td>
</tr>
<tr class="odd">
<td><strong>Alcance</strong></td>
<td><p><strong>•</strong> Asignar cupo a un anuncio y Facturar con Cupos.</p>
<p><strong>•</strong> Anunciadas de Hoy.</p>
<p><strong>•</strong> Compras a Futuro (manifiesto).</p>
<p><strong>•</strong> Facturar Compras Anunciadas.</p>
<p><strong>•</strong> Informes de compras a futuro.</p></td>
</tr>
<tr class="even">
<td><strong>Actores</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="odd">
<td><strong>Requerimientos</strong></td>
<td>RF-21 a RF-21.5</td>
</tr>
<tr class="even">
<td><strong>Historias</strong></td>
<td>HU-29 a HU-35</td>
</tr>
<tr class="odd">
<td><strong>Criterios de terminado</strong></td>
<td><p><strong>•</strong> Saldo del cupo = Cupo − Kilos con Cupo.</p>
<p><strong>•</strong> Kilos Netos = Esta Entrega al aceptar la ventana.</p>
<p><strong>•</strong> Cada agencia ve solo sus anuncios.</p></td>
</tr>
<tr class="even">
<td><strong>Estado</strong></td>
<td>Terminada</td>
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
<td colspan="2"><strong>E5 | Suministros</strong></td>
</tr>
<tr class="even">
<td><strong>Objetivo</strong></td>
<td>Controlar la caja, la cuenta corriente, los cheques, los empaques y la caja menor de cada punto.</td>
</tr>
<tr class="odd">
<td><strong>Alcance</strong></td>
<td><p><strong>•</strong> Suministros de efectivo y empaques.</p>
<p><strong>•</strong> Relación de cheques y especial (PDF, Excel y Word).</p>
<p><strong>•</strong> Cuenta corriente e informes.</p>
<p><strong>•</strong> Caja menor.</p></td>
</tr>
<tr class="even">
<td><strong>Actores</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="odd">
<td><strong>Requerimientos</strong></td>
<td>RF-27 a RF-27.12</td>
</tr>
<tr class="even">
<td><strong>Historias</strong></td>
<td>HU-36 a HU-49</td>
</tr>
<tr class="odd">
<td><strong>Criterios de terminado</strong></td>
<td><p><strong>•</strong> Los saldos cuadran con los movimientos.</p>
<p><strong>•</strong> Las pantallas de registro se cierran al guardar.</p>
<p><strong>•</strong> Menú sin scroll innecesario.</p></td>
</tr>
<tr class="even">
<td><strong>Estado</strong></td>
<td>Terminada</td>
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
<td colspan="2"><strong>E6 | Vendedores y Terceros</strong></td>
</tr>
<tr class="even">
<td><strong>Objetivo</strong></td>
<td>Mantener la información de caficultores y terceros, sus ventas y sus cupos NESS.</td>
</tr>
<tr class="odd">
<td><strong>Alcance</strong></td>
<td><p><strong>•</strong> Catalogar Terceros.</p>
<p><strong>•</strong> Informes de ventas de beneficiario (general y por fechas).</p>
<p><strong>•</strong> Consultar Asociados.</p>
<p><strong>•</strong> Actualizar y consultar cupos NESS y sus saldos.</p></td>
</tr>
<tr class="even">
<td><strong>Actores</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="odd">
<td><strong>Requerimientos</strong></td>
<td>RF-28 a RF-28.5, RF-28.2.1</td>
</tr>
<tr class="even">
<td><strong>Historias</strong></td>
<td>HU-50 a HU-55, HU-63, HU-64</td>
</tr>
<tr class="odd">
<td><strong>Criterios de terminado</strong></td>
<td><p><strong>•</strong> Datos en mayúsculas (salvo correo).</p>
<p><strong>•</strong> Saldos NESS calculados como Access.</p></td>
</tr>
<tr class="even">
<td><strong>Estado</strong></td>
<td>Terminada</td>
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
<td colspan="2"><strong>E7 | Inventarios y Remisión</strong></td>
</tr>
<tr class="even">
<td><strong>Objetivo</strong></td>
<td>Controlar la salida de café de la bodega y enviar la remesa a Operaciones, Open y Almacafé en un solo paso.</td>
</tr>
<tr class="odd">
<td><strong>Alcance</strong></td>
<td><p><strong>•</strong> Registrar Salidas: remisión que genera la remesa con el mismo número (ej.: TA0969).</p>
<p><strong>•</strong> Cuatro archivos de la remesa con el formato de Access (Genera Plano en CSV).</p>
<p><strong>•</strong> Reimprimir y Anular Remisión; Desmarcar Remesa.</p>
<p><strong>•</strong> Reportes de inventario por especial y por código.</p>
<p><strong>•</strong> Conductores.</p>
<p><strong>•</strong> Remisión, anuncio y archivos con las iniciales del punto, como en Access (YA0611).</p></td>
</tr>
<tr class="even">
<td><strong>Actores</strong></td>
<td>Administrador, Usuario (anular: Administrador o permiso)</td>
</tr>
<tr class="odd">
<td><strong>Requerimientos</strong></td>
<td>RF-11, RF-12, RF-22 a RF-22.4</td>
</tr>
<tr class="even">
<td><strong>Historias</strong></td>
<td>HU-13, HU-14, HU-56 a HU-60, HU-73</td>
</tr>
<tr class="odd">
<td><strong>Criterios de terminado</strong></td>
<td><p><strong>•</strong> Facturas completas, sin salidas parciales, y sin repetir facturas ya remesadas.</p>
<p><strong>•</strong> Consecutivo que sigue la numeración de Access.</p>
<p><strong>•</strong> Los cuatro archivos cargan sin cambios en los sistemas que los reciben.</p></td>
</tr>
<tr class="even">
<td><strong>Estado</strong></td>
<td>En verificación</td>
</tr>
<tr class="odd">
<td><strong>Notas</strong></td>
<td>Archivos con número de remisión y tipo de café, Genera Plano en CSV (24-nov); falta que Operaciones, Open y Almacafé confirmen que cargan bien.</td>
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
<td colspan="2"><strong>E8 | Control y Auditoría</strong></td>
</tr>
<tr class="even">
<td><strong>Objetivo</strong></td>
<td>Evitar facturar con la resolución DIAN vencida y dejar rastro de los cambios sensibles.</td>
</tr>
<tr class="odd">
<td><strong>Alcance</strong></td>
<td><p><strong>•</strong> Alerta desde 10 días antes del vencimiento y bloqueo al vencer o agotar el rango.</p>
<p><strong>•</strong> Historial de cambios.</p>
<p><strong>•</strong> Contabilizado: ArchPlano y ArchPlanoDS para contabilidad, igual que el Access central.</p></td>
</tr>
<tr class="even">
<td><strong>Actores</strong></td>
<td>Administrador, Usuario con permiso de Registro de Control</td>
</tr>
<tr class="odd">
<td><strong>Requerimientos</strong></td>
<td>RF-29 a RF-31</td>
</tr>
<tr class="even">
<td><strong>Historias</strong></td>
<td>HU-61, HU-62, HU-72</td>
</tr>
<tr class="odd">
<td><strong>Criterios de terminado</strong></td>
<td><p><strong>•</strong> La alerta y el bloqueo se quitan solos al registrar la nueva resolución.</p>
<p><strong>•</strong> El Historial muestra antes y después, sin contraseñas.</p></td>
</tr>
<tr class="even">
<td><strong>Estado</strong></td>
<td>Terminada</td>
</tr>
<tr class="odd">
<td><strong>Notas</strong></td>
<td>Por confirmar: umbral de pocos números (100) y aviso por correo.</td>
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
<td colspan="2"><strong>E9 | Manejo por año</strong></td>
</tr>
<tr class="even">
<td><strong>Objetivo</strong></td>
<td>Trabajar por año sin perder información y sin que los saldos arranquen en cero el 1 de enero, sin proceso de cierre.</td>
</tr>
<tr class="odd">
<td><strong>Alcance</strong></td>
<td><p><strong>•</strong> Saldos calculados con toda la historia y fila «Saldo inicial — viene de &lt;año&gt;».</p>
<p><strong>•</strong> Pendientes que siguen disponibles en el año nuevo.</p>
<p><strong>•</strong> Informes que cruzan de año.</p>
<p><strong>•</strong> Filtro «Año» en consultas e informes.</p></td>
</tr>
<tr class="even">
<td><strong>Actores</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="odd">
<td><strong>Requerimientos</strong></td>
<td>RF-32</td>
</tr>
<tr class="even">
<td><strong>Historias</strong></td>
<td>HU-65</td>
</tr>
<tr class="odd">
<td><strong>Criterios de terminado</strong></td>
<td><p><strong>•</strong> Nunca se borran, mueven ni copian datos; no hay cierre.</p>
<p><strong>•</strong> Los saldos de enero continúan los de diciembre.</p>
<p><strong>•</strong> Filtro de año en las pantallas de consulta e informes.</p></td>
</tr>
<tr class="even">
<td><strong>Estado</strong></td>
<td>En verificación</td>
</tr>
<tr class="odd">
<td><strong>Notas</strong></td>
<td>Decisión del área (24-nov-2026): no hay cierre de año. Saldos con toda la historia ya hechos (PR #141); falta el filtro «Año».</td>
</tr>
</tbody>
</table>

# 4. Control de cambios

| **Versión** | **Cambio**                                                                                                                               |
|-------------|------------------------------------------------------------------------------------------------------------------------------------------|
| **1.0**     | Versión inicial (23 de noviembre de 2026), con las épicas E1 a E9.                                                                       |
| **1.1**     | 4 de diciembre de 2026: E1 suma RF-34 y HU-66 a HU-68; E2 suma HU-69; E3 suma RF-33, RF-35, HU-70 y HU-71. Autor corregido y aprobación. |
| **1.2**     | 8 de diciembre de 2026: E7 suma HU-73 (iniciales del punto); E8 suma RF-29 y HU-72 (Contabilizado).                                      |
