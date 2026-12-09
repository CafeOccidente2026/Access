**Especificación de Requerimientos Funcionales**

Sistema de Compras de Café — Migración de Access a aplicación web

*Cooperativa de Caficultores de Occidente de Nariño — Café Occidente*

| **Dato**                    | **Valor**                                                                                                                                                                                                                      |
|-----------------------------|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **Versión**                 | 1.7                                                                                                                                                                                                                            |
| **Fecha**                   | 8 de diciembre de 2026                                                                                                                                                                                                         |
| **Elaborado por**           | Daniers Alexander Solarte Limas — Practicante de Ingeniería de Software                                                                                                                                                        |
| **Fuente**                  | Levantamiento de reglas de negocio con el área de compras, hoja FormulaFactorr.xlsx, prueba a mano completa (16 al 23 de noviembre de 2026), decisiones del área y pruebas del área en producción (3 y 4 de diciembre de 2026) |
| **Revisado y aprobado por** | Juan Manuel — revisión visual (sin firma)                                                                                                                                                                                      |

# 1. Introducción

## 1.1 Propósito

Este documento especifica los requerimientos funcionales del nuevo sistema web de compras de café de Café Occidente, que reemplaza la aplicación actual desarrollada en Microsoft Access. Describe cada pantalla, sus campos, las reglas de negocio y las fórmulas de cálculo, de forma que sirvan como base para el desarrollo, las pruebas y la validación con los usuarios.

## 1.2 Alcance

Cubre la administración del sistema (permisos, acceso a tablas, habilitación de correcciones, registro de control, usuarios y anuncios), el módulo de compras (remesas, compra de café seco, café verde y pasilla, compras a futuro, anulación de documentos, reportes y consultas), el módulo de suministros (caja, cuenta corriente, cheques, empaques y caja menor) y la catalogación de terceros. Las pantallas cuyas reglas aún no se han levantado se incluyen con estado "Pendiente de levantamiento" para dejar constancia de su existencia.

## 1.3 Roles del sistema

| **Rol**           | **Descripción**                                                                                                                                                                                                                                                              |
|-------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **Administrador** | Configura el sistema: registro de control por agencia, usuarios, agencias, permisos temporales, acceso a tablas y habilitación de correcciones. Puede publicar anuncios y realizar compras y demás operaciones en la agencia que seleccione con el botón Agencias (RF-05.1). |
| **Usuario**       | Fiel de compra o comprador de una agencia (punto de compra). Registra compras, remisiones (que generan la remesa) y suministros, y consulta la información de su propia agencia. Puede usar pantallas restringidas si el Administrador le concede el permiso (RF-02).        |
| **Operaciones**   | Solo tiene acceso a Actualizar Anuncios: publica los anuncios de precios con factor y de pasilla. No ve ninguna otra opción del sistema.                                                                                                                                     |

## 1.4 Convenciones

- **RF-XX**: identificador del requerimiento funcional. **RN-XX.n**: regla de negocio n del requerimiento XX.

- Tipos de campo: **Automático** (lo llena el sistema), **Digitado** (lo ingresa el usuario), **Lista** (lista desplegable), **Calculado** (resultado de una fórmula).

- Los ejemplos numéricos de las fórmulas se toman de la hoja "Hoja1" del archivo FormulaFactorr.xlsx (punto de compra Ancuya).

- Ningún valor de parámetro (125, 250, 70, 94, 0,8 %, etc.) se escribe fijo en el código: todos se leen del Registro de Control de la agencia (ver sección 2).

- **Formato de números y fechas (cambia en la v1.5):** la plata (precios, valores, descuentos, retención, neto, formas de pago) se maneja en pesos enteros, redondeando al peso más cercano (desde ,50 sube) y se muestra sin decimales; los kilos, el factor y los porcentajes se muestran con sus decimales solo cuando los tienen (cortando en 2, sin redondear) y los pesos de la muestra como se digitan (7,1 y no 7,10). Internamente se guardan con 5 decimales. Las fechas se muestran dd/mm/aaaa. Mientras se digita plata, el campo va mostrando los puntos de miles (45690 → 45.690) y al servidor se envía el número limpio.

- **Mayúsculas:** todos los textos que digita el usuario (nombres, apellidos, detalles, direcciones, empresa de transporte, placa, finca, municipio, vereda, etc.) se ven y se guardan en mayúsculas. Se exceptúan el correo electrónico, las contraseñas y el usuario del login.

- **Teclado:** Enter avanza al siguiente campo; cada campo se valida al dar Enter o al salir de él y, si tiene un error, el mensaje sale de inmediato y el cursor vuelve a ese campo. Todos los mensajes se cierran con Enter o Esc; en las acciones que no se pueden deshacer (anular, cerrar sin guardar) el foco inicial queda en «No» / «Cancelar».

- **Anuncio en pantalla:** el número de anuncio se muestra con las iniciales del punto de compra y el consecutivo, sin «SD» ni guion (ej.: TA3738). El prefijo «SD» pertenece solo a los documentos soporte (facturas), según la resolución DIAN (ej.: SDTA - 43.918).

# 2. Parámetros del Registro de Control

Las fórmulas del sistema usan los siguientes parámetros. Se configuran por agencia en la pantalla Registro de Control (RF-06) y, al modificarse y guardarse, se aplican de inmediato a los cálculos siguientes.

| **Variable en fórmulas** | **Campo del Registro de Control** | **Valor de referencia**                              |
|--------------------------|-----------------------------------|------------------------------------------------------|
| **BaseCarga**            | Base Carga                        | 125 kg por carga                                     |
| **TamMuestra**           | Tamaño Muestra                    | 250 g                                                |
| **KgExcelso**            | Kg de Excelso                     | 70                                                   |
| **FactorBase**           | Factor Base                       | 94 (varía por agencia)                               |
| **PasillaRef**           | % Kg de Pasilla Promedio          | 6,36 kg                                              |
| **BasePasilla**          | Base Pasilla                      | 12,5                                                 |
| **Costos**               | Costos                            | Valor por kilo (ej. 0)                               |
| **PorcAporte**           | Porc Aportes Asociados            | 0,8 %                                                |
| **PorcDescCoop**         | Porc Desc Coop No Asoc            | 0,8 %                                                |
| **BaseRete**             | Base Rete Fuente                  | Según agencia (ej.: El Tambo 8.379.840)              |
| **PorcRete**             | Porcentaje Rete Fuente            | 0,5 % (el sistema solo acepta valores entre 0 y 3 %) |
| **PesoTotAlmCV**         | Peso Tot Alm Café Verde           | 140 g                                                |
| **PesoTotPasCV**         | Peso Tot Pasilla Café Verde       | 12,5 g                                               |
| **PesoAlmSanaCV**        | Peso Alm Sana Café Verde          | 186,18 g                                             |
| **PrAlmSanaCV**          | Pr Alm Sana Café Verde            | Según agencia                                        |
| **PrAlmDefecCV**         | Pr_AlmDefec Café Verde            | Según agencia                                        |

## 2.1 Códigos de transacción

Los movimientos de caja, bancos, empaques y caja menor se identifican con un Id de transacción automático con el formato **PREFIJO DE AGENCIA + DÍGITO + CÓDIGO + CONSECUTIVO** (ej.: BU5SUM001). El usuario no digita ni edita este número.

| **Dígito** | **Fondo / uso**                | **Pantalla**                                 | **Código** | **Ejemplo**           |
|------------|--------------------------------|----------------------------------------------|------------|-----------------------|
| **1 / 2**  | Caja (1 LF / 2 RP)             | Registrar Suministro Efectivo (RF-27.1)      | —          | BU1001 / BU2001       |
| **3 / 4**  | Bancos (3 RP / 4 LF)           | Ingresar Suministros (RF-27.9)               | SUM        | BU3SUM001 / BU4SUM001 |
| **3 / 4**  | Bancos (3 RP / 4 LF)           | Cheques Girados (RF-27.10)                   | CHQ        | BU3CHQ001 / BU4CHQ001 |
| **5 / 6**  | Empaques (5 usados / 6 nuevos) | Suministro Empaques (RF-27.6)                | SUM        | BU5SUM001 / BU6SUM001 |
| **5 / 6**  | Empaques (5 usados / 6 nuevos) | Préstamo Empaques (RF-27.7)                  | PRE        | BU5PRE001 / BU6PRE001 |
| **7**      | Caja menor (RP)                | Ingresar Suministros Caja Menor (RF-27.12.1) | ING        | BU7ING001             |
| **7**      | Caja menor (RP)                | Registrar Gastos Caja Menor (RF-27.12.2)     | GAS        | BU7GAS001             |

Cada agencia lleva sus propios consecutivos, y cada pantalla lleva el suyo por dígito. Como el código de letras distingue cada pantalla, los números nunca se repiten. Al pasar de 999, el consecutivo sigue creciendo (ej.: BU5SUM1000).

Como el Id de transacción es lo único que se considera duplicado, al generarse automáticamente el sistema evita que se repita.

# 3. Índice de requerimientos

| **ID**         | **Requerimiento**                                         | **Módulo**                         | **Actor(es)**                       | **Estado** |
|----------------|-----------------------------------------------------------|------------------------------------|-------------------------------------|------------|
| **RF-01**      | Control de acceso por rol                                 | Seguridad                          | Administrador, Usuario, Operaciones | Definido   |
| **RF-02**      | Gestión de permisos temporales                            | Administración                     | Administrador                       | Definido   |
| **RF-03**      | Acceso a tablas                                           | Administración                     | Administrador                       | Definido   |
| **RF-04**      | Habilitación de corrección de compras                     | Administración (Menú Habilitación) | Administrador, Usuario con permiso  | Definido   |
| **RF-05**      | Menú principal                                            | General                            | Administrador, Usuario, Operaciones | Definido   |
| **RF-05.1**    | Selección de agencia (botón Agencias)                     | General                            | Administrador                       | Definido   |
| **RF-06**      | Registro de Control por agencia                           | Administración                     | Administrador                       | Definido   |
| **RF-07**      | Gestión de usuarios y agencias                            | Administración                     | Administrador                       | Definido   |
| **RF-08**      | Actualizar anuncio con factor                             | Actualizar Anuncios                | Administrador, Operaciones          | Definido   |
| **RF-09**      | Actualizar anuncio pasilla                                | Actualizar Anuncios                | Administrador, Operaciones          | Definido   |
| **RF-10**      | Menú de Compras                                           | Compras                            | Administrador, Usuario              | Definido   |
| **RF-11**      | Remesa generada con la remisión                           | Compras / Inventarios              | Administrador, Usuario              | Definido   |
| **RF-12**      | Archivos de la remesa                                     | Compras                            | Sistema                             | Definido   |
| **RF-13**      | Compra de café seco — encabezado y datos del vendedor     | Compras Café Seco                  | Administrador, Usuario              | Definido   |
| **RF-14**      | Compra de café seco — cálculo de calidad y valor del kilo | Compras Café Seco                  | Sistema                             | Definido   |
| **RF-15**      | Descuentos y neto a pagar                                 | Compras                            | Sistema, Usuario                    | Definido   |
| **RF-16**      | Retención en la fuente acumulada diaria                   | Compras                            | Sistema                             | Definido   |
| **RF-17**      | Formas de pago                                            | Compras                            | Usuario                             | Definido   |
| **RF-18**      | Registro de la compra y generación de facturas            | Compras                            | Sistema                             | Definido   |
| **RF-19**      | Compra de café verde                                      | Compras Café Verde                 | Administrador, Usuario              | Definido   |
| **RF-20**      | Compra Pasilla                                            | Compras                            | Administrador, Usuario              | Definido   |
| **RF-21**      | Compras a Futuro                                          | Compras                            | Administrador, Usuario              | Definido   |
| **RF-21.1**    | Asignar Cupo a Anuncios                                   | Compras a Futuro                   | Administrador, Usuario              | Definido   |
| **RF-21.2**    | Facturar Anuncios con Cupos                               | Compras a Futuro                   | Administrador, Usuario              | Definido   |
| **RF-21.3**    | Anunciadas de Hoy                                         | Compras a Futuro                   | Administrador, Usuario              | Definido   |
| **RF-21.4**    | Ingresar Compras a Futuro                                 | Compras a Futuro                   | Administrador, Usuario              | Definido   |
| **RF-21.5**    | Facturar Compras Anunciadas                               | Compras a Futuro                   | Administrador, Usuario              | Definido   |
| **RF-21.6**    | Generar Informe Anuncios a Futuro                         | Compras a Futuro                   | Administrador, Usuario              | Definido   |
| **RF-21.7**    | Generar Informe Saldo Anuncios                            | Compras a Futuro                   | Administrador, Usuario              | Definido   |
| **RF-22**      | Inventarios (menú)                                        | Compras                            | Administrador, Usuario              | Definido   |
| **RF-22.1**    | Registrar Salidas (remisión con remesa)                   | Inventarios                        | Administrador, Usuario              | Definido   |
| **RF-22.2**    | Reimprimir Remisión, Anular Remisión y Desmarcar Remesa   | Inventarios                        | Administrador, Usuario con permiso  | Definido   |
| **RF-22.3**    | Reporte Inventario por Especial y por Código              | Inventarios                        | Administrador, Usuario              | Definido   |
| **RF-22.4**    | Ingresar Conductores                                      | Inventarios                        | Administrador, Usuario              | Definido   |
| **RF-23**      | Anular Documento                                          | Compras                            | Administrador, Usuario con permiso  | Definido   |
| **RF-24**      | Generar Reporte Anuncio                                   | Compras                            | Administrador, Usuario              | Definido   |
| **RF-25**      | Consulta compras por fecha                                | Compras                            | Administrador, Usuario              | Definido   |
| **RF-26**      | Consultar Compras                                         | Compras                            | Administrador, Usuario              | Definido   |
| **RF-27**      | Menú de Suministros                                       | Menú principal                     | Administrador, Usuario              | Definido   |
| **RF-27.1**    | Registrar Suministro Efectivo                             | Suministros                        | Administrador, Usuario              | Definido   |
| **RF-27.2**    | Informe Caja                                              | Suministros                        | Administrador, Usuario              | Definido   |
| **RF-27.3**    | Relación Cheques                                          | Suministros                        | Administrador, Usuario              | Definido   |
| **RF-27.4**    | Rel Cheques Especial                                      | Suministros                        | Administrador, Usuario              | Definido   |
| **RF-27.5**    | Rel Formas de Pago                                        | Suministros                        | Administrador, Usuario              | Definido   |
| **RF-27.6**    | Suministro Empaques                                       | Suministros                        | Administrador, Usuario              | Definido   |
| **RF-27.7**    | Préstamo Empaques                                         | Suministros                        | Administrador, Usuario              | Definido   |
| **RF-27.8**    | Informe Empaques                                          | Suministros                        | Administrador, Usuario              | Definido   |
| **RF-27.9**    | Ingresar Suministros                                      | Suministros                        | Administrador, Usuario              | Definido   |
| **RF-27.10**   | Cheques Girados                                           | Suministros                        | Administrador, Usuario              | Definido   |
| **RF-27.11**   | Informe Suministros RP / LF                               | Suministros                        | Administrador, Usuario              | Definido   |
| **RF-27.12**   | Caja Menor                                                | Suministros                        | Administrador, Usuario              | Definido   |
| **RF-27.12.1** | Ingresar Suministros Caja Menor                           | Caja Menor                         | Administrador, Usuario              | Definido   |
| **RF-27.12.2** | Registrar Gastos Caja Menor                               | Caja Menor                         | Administrador, Usuario              | Definido   |
| **RF-27.12.3** | Informe Caja Menor                                        | Caja Menor                         | Administrador, Usuario              | Definido   |
| **RF-28**      | Menú de Vendedores                                        | Menú principal                     | Administrador, Usuario              | Definido   |
| **RF-28.1**    | Catalogar Terceros                                        | Vendedores                         | Administrador, Usuario              | Definido   |
| **RF-28.2**    | Genera Inf Ventas Benef                                   | Vendedores                         | Administrador, Usuario              | Definido   |
| **RF-28.2.1**  | Inf Ventas Benef por Fechas                               | Vendedores                         | Administrador, Usuario              | Definido   |
| **RF-28.3**    | Consultar Asociados                                       | Vendedores                         | Administrador, Usuario              | Definido   |
| **RF-28.4**    | Actualiza Cupos NESS                                      | Vendedores                         | Administrador                       | Definido   |
| **RF-28.5**    | Consulta Cupos Ness y Consulta Saldos Cupos Ness          | Vendedores                         | Administrador, Usuario              | Definido   |
| **RF-29**      | Contabilizado                                             | Administración                     | Administrador                       | Definido   |
| **RF-30**      | Alerta y bloqueo por resolución DIAN                      | Administración / Compras           | Sistema, Administrador              | Definido   |
| **RF-31**      | Historial de cambios                                      | Administración                     | Administrador                       | Definido   |
| **RF-32**      | Manejo por año (sin cierre)                               | Transversal                        | Administrador, Usuario              | Definido   |
| **RF-33**      | Simulador de compra                                       | Compras                            | Usuario, Administrador              | Definido   |
| **RF-34**      | Agencias permitidas por usuario                           | Seguridad                          | Administrador, Usuario              | Definido   |
| **RF-35**      | Trabajo con los datos migrados de Access                  | Migración                          | Administrador, Usuario              | Definido   |

# 4. Requerimientos funcionales

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RF-01 | Control de acceso por rol</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Seguridad</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>El sistema debe mostrar a cada usuario solo las opciones de menú y pantallas permitidas para su rol y su agencia.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-01.1</strong> Las opciones Permisos, Acceso a tablas, Menú Habilitación, Registro de Control, Usuarios y Agencias son exclusivas del Administrador. Actualizar Anuncios está disponible para el Administrador y el rol Operaciones.</p>
<p><strong>RN-01.2</strong> La opción Compras está disponible para el Administrador y el Usuario. El rol Operaciones solo ve y usa Actualizar Anuncios.</p>
<p><strong>RN-01.3</strong> El Usuario solo ve y registra información de la agencia a la que está asignado. El Administrador trabaja sobre la agencia seleccionada en el botón Agencias (RF-05.1).</p>
<p><strong>RN-01.4</strong> Un Usuario puede acceder temporalmente a una pantalla restringida únicamente si el Administrador le concedió el permiso (RF-02).</p>
<p><strong>RN-01.5</strong> Al ingresar, el usuario tiene 5 intentos fallidos seguidos; al sexto la cuenta se bloquea 15 minutos (también hay un límite de 30 intentos por equipo en 15 minutos). El Administrador puede desbloquearla en Usuarios (RF-07).</p>
<p><strong>RN-01.6</strong> La sesión dura 8 horas. Si el Administrador le cambia a un usuario la contraseña, el rol o la agencia, o lo desactiva, la siguiente acción de ese usuario lo devuelve al login.</p>
<p><strong>RN-01.7</strong> Las pantallas que se pueden conceder con permiso temporal son, entre otras: Acceso a Tablas, Corregir Compra, Anular Documento, Registro de Control y Anular Remisión.</p></td>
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
<td colspan="2"><strong>RF-02 | Gestión de permisos temporales</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Administración</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Permite al Administrador conceder y retirar acceso temporal a pantallas específicas para un usuario determinado.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-02.1</strong> El sistema debe mostrar la lista de todas las pantallas existentes en la aplicación.</p>
<p><strong>RN-02.2</strong> El Administrador selecciona el usuario y la(s) pantalla(s) a las que dará acceso.</p>
<p><strong>RN-02.3</strong> El permiso permanece activo hasta que el Administrador lo retire manualmente; al retirarlo, el usuario vuelve a su acceso normal según su rol.</p></td>
</tr>
<tr class="even">
<td><strong>Resultado esperado</strong></td>
<td>El usuario ve u oculta la pantalla según el permiso vigente.</td>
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
<td colspan="2"><strong>RF-03 | Acceso a tablas</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Administración</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador, Usuario con permiso</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Permite al Administrador consultar el contenido de las tablas donde se almacena la información del sistema.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-03.1</strong> El sistema debe listar las tablas de información disponibles para consulta.</p>
<p><strong>RN-03.2</strong> La consulta muestra la información de la agencia seleccionada en el botón Agencias (RF-05.1).</p>
<p><strong>RN-03.3</strong> La consulta es de solo lectura.</p>
<p><strong>RN-03.4</strong> Al abrir una tabla se ven todas sus columnas, con un buscador que busca en todas las columnas, orden por columna (clic en el encabezado) y el contador «Registro X de N». No hay fila de filtros.</p>
<p><strong>RN-03.5</strong> El Administrador puede ver su agencia de trabajo, otra agencia o todas. Un Usuario con permiso solo ve las tablas que tienen agencia y solo las filas de su agencia; no ve Usuarios, Permisos ni Historial. La columna de contraseña nunca se muestra.</p>
<p><strong>RN-03.6</strong> Una consulta que tarde más de 5 segundos se detiene con el mensaje «La consulta tardó más de 5 s: agregue filtros o busque algo más preciso».</p>
<p><strong>RN-03.7</strong> Las tablas de compras muestran la columna «anio» (año de la compra), que el sistema calcula solo a partir de la fecha de compra y que nadie puede modificar.</p></td>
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
<td colspan="2"><strong>RF-04 | Habilitación de corrección de compras</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Administración (Menú Habilitación)</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador, Usuario con el permiso Corregir Compra</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Permite al Administrador habilitar a un fiel de compra para corregir una compra registrada con errores.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-04.1</strong> Solo el Administrador puede habilitar la opción de corrección a un fiel de compra.</p>
<p><strong>RN-04.2</strong> El formulario de corrección es similar al de Compras y carga la compra seleccionada con todos sus valores, tomados de Caja y de todas las tablas donde se guardó la compra.</p>
<p><strong>RN-04.3</strong> Al guardar, el sistema actualiza la compra en todas las tablas donde está almacenada (Compras, Inventario, Caja, Suministros).</p>
<p><strong>RN-04.4</strong> Toda compra corregida queda marcada con un indicador "Corregido" para efectos de auditoría.</p>
<p><strong>RN-04.5</strong> La pantalla muestra a la izquierda los valores «Antes» y a la derecha la compra «Corregida». Se pueden cambiar los pesos de la muestra, sacos, kilos, destare, castigo, descuentos, dirección, celular y forma de pago; fondo, cédula y especial quedan fijos. La factura conserva su número y la corrección queda en el Historial con el antes y el después.</p>
<p><strong>RN-04.6</strong> No se puede corregir una compra anulada ni una compra cuyo café ya salió en una remisión.</p></td>
</tr>
<tr class="even">
<td><strong>Tablas afectadas</strong></td>
<td>COMPRAS, INVENTARIO, CAJA, SUMINISTROS</td>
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
<td colspan="2"><strong>RF-05 | Menú principal</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>General</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador, Usuario, Operaciones</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>El sistema debe presentar el menú principal con las opciones: Agencias, Registro de Control, Usuarios, Actualizar Anuncios, Compras, Suministros, Vendedores y Volver Acceso Principal.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-05.1</strong> Cada opción se muestra u oculta según el rol del usuario (RF-01).</p>
<p><strong>RN-05.2</strong> La opción Agencias solo aparece para el Administrador.</p>
<p><strong>RN-05.3</strong> El rol Operaciones solo ve la opción Actualizar Anuncios.</p>
<p><strong>RN-05.4</strong> "Volver Acceso Principal" regresa a la pantalla de acceso inicial del sistema.</p>
<p><strong>RN-05.5</strong> Al Administrador y a quien tenga el permiso de Registro de Control se les muestra la alerta de la resolución DIAN cuando está próxima a vencer (RF-30).</p>
<p><strong>RN-05.6</strong> Los menús muestran todas sus opciones y el botón de volver sin necesidad de desplazarse (sin scroll) en una pantalla de 1366 × 768. En Suministros, Caja Menor y Vendedores el botón de volver va al final de la segunda columna.</p></td>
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
<td colspan="2"><strong>RF-05.1 | Selección de agencia (botón Agencias)</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>General</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Permite al Administrador elegir la agencia sobre la que va a trabajar en todo el sistema.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-05.1.1</strong> El botón Agencias del menú principal muestra una lista desplegable con todas las agencias.</p>
<p><strong>RN-05.1.2</strong> La agencia seleccionada queda como agencia de trabajo del Administrador en todas las pantallas: compras, suministros, consultas, reportes y demás.</p>
<p><strong>RN-05.1.3</strong> En todas las pantallas el campo Agencia muestra el nombre de la agencia seleccionada sin poder editarlo, igual que para el Usuario.</p>
<p><strong>RN-05.1.4</strong> Para trabajar en otra agencia, el Administrador debe volver al menú principal y cambiarla en el botón Agencias.</p>
<p><strong>RN-05.1.5</strong> Al iniciar sesión, el sistema selecciona automáticamente la última agencia que usó el Administrador.</p>
<p><strong>RN-05.1.6</strong> No aplica a Registro de Control (RF-06), que conserva su propia lista desplegable de agencias.</p></td>
</tr>
<tr class="even">
<td><strong>Tablas afectadas</strong></td>
<td>USUARIOS (última agencia usada), AGENCIAS (lectura)</td>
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
<td colspan="2"><strong>RF-06 | Registro de Control por agencia</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Administración</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Permite configurar los parámetros de operación y cálculo de cada agencia (punto de compra).</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-06.1</strong> El Administrador selecciona primero la agencia en una lista desplegable; el registro es personalizado por punto de compra.</p>
<p><strong>RN-06.2</strong> Los campos numéricos solo aceptan números; los campos de plata muestran puntos de miles mientras se digitan.</p>
<p><strong>RN-06.3</strong> El campo Punto de Compra no es editable y se llena automáticamente al seleccionar la agencia.</p>
<p><strong>RN-06.4</strong> La Fecha de Resolución es editable y corresponde a la fecha de expedición de la resolución DIAN, no a la fecha del día.</p>
<p><strong>RN-06.5</strong> Toda la información se guarda en una única tabla llamada Registro de Control, con un registro por agencia.</p>
<p><strong>RN-06.6</strong> Al guardar, los nuevos valores se aplican de inmediato a la agencia y a todos los cálculos posteriores.</p>
<p><strong>RN-06.7</strong> Los valores de café verde (Peso Tot Alm, Peso Tot Pasilla, Peso Alm Sana, Pr Alm Sana y Pr_AlmDefec) se cargan automáticamente en Compras Café Verde (RF-19).</p>
<p><strong>RN-06.8</strong> El Porcentaje Rete Fuente se guarda como porcentaje (0,5 significa 0,5 %) y el sistema rechaza valores menores que 0 o mayores que 3: «El porcentaje de retención en la fuente debe estar entre 0 y 3 % (ejemplo: 0,5)». El tope lo confirma el área.</p>
<p><strong>RN-06.9</strong> Los pesos de café verde se validan: Peso Tot Alm entre 0 y el Tamaño de la Muestra, y Peso Tot Pasilla no mayor que Peso Tot Alm.</p>
<p><strong>RN-06.10</strong> Cada agencia tiene un solo Registro de Control activo: «Esta agencia ya tiene un Registro de Control activo; use editar en vez de crear uno nuevo».</p>
<p><strong>RN-06.11</strong> La vigencia de la resolución se digita en meses; el vencimiento es Fecha Res + Vigencia. Con esos datos y el rango Desde/Hasta se controlan la alerta y el bloqueo de RF-30.</p>
<p><strong>RN-06.12</strong> Cada cambio del Registro de Control queda en el Historial (RF-31).</p></td>
</tr>
<tr class="even">
<td><strong>Tablas afectadas</strong></td>
<td>REGISTRO_CONTROL</td>
</tr>
</tbody>
</table>

**Campos del formulario — RF-06**

| **Campo**                       | **Tipo**            | **Origen / regla**                                                   |
|---------------------------------|---------------------|----------------------------------------------------------------------|
| **Agencia**                     | Lista               | Lista de todas las agencias.                                         |
| **Punto de Compra**             | Automático          | Se llena al seleccionar la agencia. No editable.                     |
| **Núm Registro Control**        | Digitado (numérico) | Solo números.                                                        |
| **Factor Base**                 | Digitado (numérico) | Solo números. Ej.: 94.                                               |
| **Base Rete Fuente**            | Digitado (numérico) | Solo números.                                                        |
| **Base Carga**                  | Digitado (numérico) | Solo números. Ej.: 125.                                              |
| **Porcentaje Rete Fuente**      | Digitado (numérico) | Solo números.                                                        |
| **Base Pasilla**                | Digitado (numérico) | Solo números. Ej.: 12,5.                                             |
| **% Kg de Pasilla Promedio**    | Digitado (numérico) | Solo números. Ej.: 6,36 (pasilla de referencia).                     |
| **Prefijo**                     | Digitado            | Prefijo de la agencia para facturas y remisiones.                    |
| **Costos**                      | Digitado            | Costo por kilo.                                                      |
| **Tamaño Muestra**              | Digitado            | Ej.: 250 g.                                                          |
| **Kg de Excelso**               | Digitado            | Ej.: 70.                                                             |
| **Porcentaje Café Verde**       | Digitado            |                                                                      |
| **Umbral Cafés Especiales**     | Digitado            |                                                                      |
| **Porc Aportes Asociados**      | Digitado            | Ej.: 0,8 %.                                                          |
| **Porc Desc Coop No Asoc**      | Digitado            | Ej.: 0,8 %.                                                          |
| **Fiel**                        | Digitado            | Fiel de compra de la agencia.                                        |
| **Resol DIAN**                  | Digitado            | Número de la resolución de facturación.                              |
| **Fecha Res**                   | Digitado (fecha)    | Fecha de expedición de la resolución; se guarda tal como se ingresa. |
| **Desde Res**                   | Digitado            | Rango inicial autorizado.                                            |
| **Hasta Res**                   | Digitado            | Rango final autorizado.                                              |
| **Vigencia**                    | Digitado            | Vigencia de la resolución.                                           |
| **Peso Tot Alm Café Verde**     | Digitado (numérico) | Ej.: 140 g.                                                          |
| **Peso Tot Pasilla Café Verde** | Digitado (numérico) | Ej.: 12,5 g.                                                         |
| **Peso Alm Sana Café Verde**    | Digitado (numérico) | Ej.: 186,18 g.                                                       |
| **Pr Alm Sana Café Verde**      | Digitado (numérico) |                                                                      |
| **Pr_AlmDefec Café Verde**      | Digitado (numérico) |                                                                      |

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RF-07 | Gestión de usuarios y agencias</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Administración</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Permite crear usuarios del sistema, asignarles rol y agencia, y crear nuevas agencias.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-07.1</strong> La contraseña debe tener mínimo 10 caracteres, combinar letras y números, y no puede ser el usuario ni la cédula (cambia en la v1.6).</p>
<p><strong>RN-07.2</strong> El rol se selecciona de una lista con los valores Administrador, Usuario y Operaciones.</p>
<p><strong>RN-07.3</strong> Cada usuario se asigna a una agencia seleccionada de la lista desplegable.</p>
<p><strong>RN-07.4</strong> La creación de agencia es opcional; al crear una agencia, esta queda disponible de inmediato en la lista desplegable.</p>
<p><strong>RN-07.5</strong> Los usuarios de los tres roles se guardan en la tabla USUARIOS y también en TERCEROS. Los asociados, no asociados y conductores se guardan en TERCEROS (antes llamada ASOCIADOS).</p>
<p><strong>RN-07.6</strong> La cédula del usuario (fiel de compra) se guarda en USUARIOS y también en TERCEROS, para que pueda validarse en las pantallas de Suministros (RF-27).</p>
<p><strong>RN-07.7</strong> La cédula es obligatoria y única: «Ya existe un usuario con esa cedula».</p>
<p><strong>RN-07.8</strong> Al dar Editar en un usuario, el cuadro de edición aparece arriba, en lugar de «Crear usuario», la pantalla sube sola y el cursor queda en el primer campo; Guardar o Cancelar vuelven a la vista normal. Desde ahí se puede cambiar rol, agencia, activo o contraseña (vacía = no cambia) y desbloquear un usuario bloqueado por intentos fallidos.</p>
<p><strong>RN-07.9</strong> Nadie puede desactivarse ni quitarse el rol de Administrador a sí mismo, y siempre debe quedar al menos un Administrador activo.</p>
<p><strong>RN-07.10</strong> Los campos Usuario, Contraseña y Nueva contraseña no ofrecen autocompletar del navegador.</p>
<p><strong>RN-07.11</strong> Editar permite corregir todos los datos del usuario: Usuario, Cédula, nombres y apellidos (son los del tercero de su cédula, así que cambian en todo el sistema), Rol, Agencia, agencias adicionales, Activo y Nueva contraseña. Arriba aparece el aviso: «Si el usuario lo va a usar otra persona, desactívelo y cree uno nuevo; editar es para corregir datos.»</p>
<p><strong>RN-07.12</strong> Eliminar pide confirmación y solo se permite si el usuario no tiene registros. Si los tiene, el sistema responde «Este usuario tiene registros: desactívelo en lugar de eliminarlo». La eliminación queda en el Historial de cambios con la acción ELIMINAR (RF-31).</p>
<p><strong>RN-07.13</strong> Desactivar (casilla Activo) impide entrar hasta que el Administrador lo reactive y queda en el Historial. Desbloquear solo quita el bloqueo de 15 minutos por intentos fallidos (RN-01.5).</p>
<p><strong>RN-07.14</strong> Los campos de contraseña (crear, editar y login) tienen un botón con un ojo para mostrar u ocultar lo que se escribe.</p>
<p><strong>RN-07.15</strong> En «También trabaja en» el Administrador marca las agencias adicionales en que el usuario puede trabajar, además de su agencia principal (RF-34).</p></td>
</tr>
<tr class="even">
<td><strong>Tablas afectadas</strong></td>
<td>USUARIOS, AGENCIAS, TERCEROS</td>
</tr>
</tbody>
</table>

**Campos del formulario — RF-07**

| **Campo**              | **Tipo**            | **Origen / regla**                                                                                                        |
|------------------------|---------------------|---------------------------------------------------------------------------------------------------------------------------|
| **Usuario**            | Digitado            | Nombre del usuario.                                                                                                       |
| **Cédula**             | Digitado (numérico) | Cédula del fiel de compra. Se guarda en USUARIOS y en TERCEROS.                                                           |
| Contraseña             | Digitado            | Mínimo 10 caracteres combinando letras y números; no puede ser el usuario ni la cédula. Botón de ojo para ver lo escrito. |
| **Rol**                | Lista               | Administrador / Usuario / Operaciones.                                                                                    |
| **Agencia**            | Lista               | Agencia asignada.                                                                                                         |
| **También trabaja en** | Casillas            | Agencias adicionales del usuario (RF-34).                                                                                 |
| **Crear agencia**      | Opcional            | Crea una agencia nueva y la agrega a la lista.                                                                            |

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RF-08 | Actualizar anuncio con factor</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Actualizar Anuncios</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador, Operaciones</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Permite publicar el anuncio de precios del café con factor, que usan las agencias para liquidar las compras. Se digita un solo precio de carga que aplica a todos los tipos de café a la vez.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-08.1</strong> Al abrir el formulario, el cursor se ubica en el primer campo, que es Fondo. No se avanza al siguiente campo si el actual no se ha diligenciado; con la tecla Enter el cursor pasa inmediatamente al siguiente campo. No se permite saltar campos con el mouse.</p>
<p><strong>RN-08.2</strong> El usuario selecciona el Fondo (RP / LF) y digita el Pr Base Carg Perg Seco (precio de la carga del día).</p>
<p><strong>RN-08.3</strong> El precio digitado aplica a todos los tipos de café (Especial) a la vez: el sistema crea un anuncio por cada tipo.</p>
<p><strong>RN-08.4</strong> Cada tipo de café conserva la bonificación (SobrePr Carga Esp) y el precio de pasilla que ya tenía configurados, así que no hay que volver a digitarlos.</p>
<p><strong>RN-08.5</strong> El botón <strong>Actualizar</strong> muestra el listado de los tipos de café. El usuario elige un tipo y puede modificar su precio de anuncio, su bonificación o su precio de pasilla.</p>
<p><strong>RN-08.6</strong> Al guardar desde Actualizar, se actualiza solo el tipo de café elegido, con el precio modificado o, si no lo cambió, con el precio del día. Los demás tipos no se modifican.</p>
<p><strong>RN-08.7</strong> Al guardar, el sistema muestra durante 3 segundos una pantalla con el mensaje "Anuncio actualizado".</p>
<p><strong>RN-08.8</strong> El anuncio se guarda en la tabla ANUNCIOS, que almacena tanto los anuncios con factor como los de pasilla.</p>
<p><strong>RN-08.9</strong> Una vez guardado, el anuncio queda disponible para todas las agencias.</p>
<p><strong>RN-08.10</strong> Cada publicación incrementa en 1 el consecutivo de anuncio de cada agencia por cada tipo de café (ver RF-13).</p>
<p><strong>RN-08.8</strong> Si el Administrador cambia un anuncio mientras un usuario está haciendo una compra, esa compra se guarda con el anuncio con que empezó (RN-13.8); solo las compras siguientes toman el precio nuevo.</p>
<p><strong>RN-08.11</strong> Debajo de los títulos de la lista de tipos hay una fila «Aplicar todos» con un campo por columna (Pr Base Carg Perg Seco, SobrePr Carga Esp y Precio Pasilla). El valor escrito se copia en esa columna de todos los tipos que ya tienen precio (Pr Base mayor que 0); los tipos vacíos o en 0 no se tocan y se llenan a mano. Cada fila se puede seguir editando por separado.</p>
<p><strong>RN-08.12</strong> El botón «Guardar todos» publica en una sola operación solo los tipos cuyo valor cambió frente al anuncio vigente. Cada tipo publicado genera su anuncio y su consecutivo en cada agencia (RN-08.10).</p>
<p><strong>RN-08.13</strong> Si nada cambió, no se publica ningún anuncio y se muestra «No hubo cambios: no se publicó ningún anuncio.»</p>
<p><strong>RN-08.14</strong> Un doble clic o un doble envío no duplica anuncios: el botón se desactiva mientras guarda y el servidor bloquea el fondo, de modo que dos envíos iguales al mismo tiempo publican una sola vez.</p>
<p><strong>RN-08.15</strong> La pantalla Actualizar Anuncio Pasilla (RF-09) no cambia.</p>
<p><strong>RN-08.16</strong> El número de anuncio se guarda y se muestra como prefijo del punto + consecutivo, sin guion (ej.: YA4556), en pantallas, impresiones y reportes. El consecutivo de cada agencia no cambia (cambia en la v1.7).</p></td>
</tr>
<tr class="even">
<td><strong>Tablas afectadas</strong></td>
<td>ANUNCIOS</td>
</tr>
</tbody>
</table>

**Campos del formulario — RF-08**

| **Campo**                  | **Tipo** | **Origen / regla**                                                            |
|----------------------------|----------|-------------------------------------------------------------------------------|
| **Fondo**                  | Lista    | RP (Recursos Propios) / LF (Línea de Financiamiento).                         |
| **Pr Base Carg Perg Seco** | Digitado | Precio de la carga del día. Aplica a todos los tipos de café. Ej.: 1.546.900. |
| **Botón Actualizar**       | Acción   | Abre el listado de tipos de café para editar precio, bonificación y pasilla.  |

**Listado del botón Actualizar — RF-08**

| **Campo**                  | **Tipo** | **Origen / regla**                                                                 |
|----------------------------|----------|------------------------------------------------------------------------------------|
| **Especial**               | Lectura  | Tipo de café.                                                                      |
| **Pr Base Carg Perg Seco** | Editable | Precio de anuncio del tipo de café.                                                |
| **SobrePr Carga Esp**      | Editable | Bonificación del tipo de café; es la Bonificación usada en la compra. Ej.: 80.000. |
| **Precio Pasilla**         | Editable | Precio de pasilla del tipo de café. Ej.: 6.000.                                    |

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RF-09 | Actualizar anuncio pasilla</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Actualizar Anuncios</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador, Operaciones</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Permite al Administrador o al rol Operaciones publicar el anuncio de precios de pasilla. Esta pantalla se mantiene como está: no aplica la actualización de todos los tipos de café de RF-08.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-09.1</strong> Al abrir el formulario, el cursor se ubica en el primer campo. No se avanza al siguiente campo si el actual no se ha diligenciado; con la tecla Enter el cursor pasa inmediatamente al siguiente campo. No se permite saltar campos con el mouse.</p>
<p><strong>RN-09.2</strong> Al guardar, se muestra durante 3 segundos el mensaje "Anuncio actualizado".</p>
<p><strong>RN-09.3</strong> Se guarda en la tabla ANUNCIOS y queda disponible para todas las agencias.</p></td>
</tr>
<tr class="even">
<td><strong>Tablas afectadas</strong></td>
<td>ANUNCIOS</td>
</tr>
</tbody>
</table>

**Campos del formulario — RF-09**

| **Campo**                  | **Tipo** | **Origen / regla**       |
|----------------------------|----------|--------------------------|
| **Pr Base Carg Perg Seco** | Digitado | Precio base de la carga. |
| **Pr Por Punto**           | Digitado | Precio por punto.        |

|                              |                                                                                                                                                                                                                                                                                                            |
|------------------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **RF-10 \| Menú de Compras** |                                                                                                                                                                                                                                                                                                            |
| **Módulo**                   | Compras                                                                                                                                                                                                                                                                                                    |
| **Actor(es)**                | Administrador, Usuario                                                                                                                                                                                                                                                                                     |
| **Prioridad**                | Alta                                                                                                                                                                                                                                                                                                       |
| **Estado**                   | Definido                                                                                                                                                                                                                                                                                                   |
| **Descripción**              | Presenta las opciones: Compras Café Seco, Compras Café Verde, Compra Pasilla, Compras a Futuro, Inventarios, Anular Documento, Generar Reporte Anuncio, Consulta compras por fecha y Consultar Compras. La opción «Genera Remesa» se elimina: la remesa se genera al guardar la remisión (RF-11, RF-22.1). |

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RF-11 | Remesa generada con la remisión</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Compras / Inventarios</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>La remesa ya no se genera en una pantalla aparte: al guardar una remisión en Registrar Salidas (RF-22.1) el sistema genera su remesa con el mismo número y los cuatro archivos de envío (RF-12). Decisión del área del 23-nov-2026.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-11.1</strong> La remisión y su remesa tienen el mismo número, formado por el prefijo del punto (las mismas iniciales de Access: TA, PÑ, STM…) y un consecutivo de 4 dígitos por agencia (ej.: TA0969). No lleva el «SD» de la resolución DIAN. El consecutivo sigue la numeración de Access: en El Tambo la última remesa de Access fue TA0968, así que la siguiente es TA0969.</p>
<p><strong>RN-11.2</strong> Cada factura sale completa (todo su saldo) en una sola remisión; no hay salidas parciales. La cantidad no se puede cambiar.</p>
<p><strong>RN-11.3</strong> La remesa lleva los kilos netos completos de cada factura incluida.</p>
<p><strong>RN-11.4</strong> Una factura usada en una remisión queda marcada y ya no aparece como disponible. Las facturas que ya están en una remesa (incluidas las de Access) tampoco aparecen; el servidor las rechaza aunque se manden a mano.</p>
<p><strong>RN-11.5</strong> La salida de empaques se registra en la remisión: la cantidad sugerida es la suma de los sacos de lo que sale y se puede cambiar; el tipo es NUEVO o USADO. Se registra en EMPAQUES con el número de la remisión y el detalle «Remisión».</p>
<p><strong>RN-11.6</strong> Para deshacer se usa Anular Remisión (RF-22.2), que devuelve las facturas, el inventario y los empaques y quita las facturas de la remesa. Las remesas viejas sin remisión (de Access o hechas antes con Genera Remesa) solo se pueden desmarcar con Desmarcar Remesa (RF-22.2), exclusivo del Administrador.</p>
<p><strong>RN-11.7</strong> No se puede anular ni corregir una compra que ya está en una remesa.</p>
<p><strong>RN-11.9</strong> El prefijo del punto se guarda en cada agencia (Usuarios › Agencias). La carga lo toma de las remisiones de Access (ej.: El Peñol = PÑ, Santa María = STM) y el Administrador lo puede cambiar. Sin prefijo, la agencia no genera remisiones ni anuncios y sale un aviso.</p></td>
</tr>
<tr class="even">
<td><strong>Tablas afectadas</strong></td>
<td>INVENTARIO, COMPRAS, REMISIONES, REMESAS, EMPAQUES, CONSECUTIVOS_REMISION_AGENCIA</td>
</tr>
</tbody>
</table>

**Campos del formulario — RF-11**

| **Campo**                   | **Tipo**            | **Origen / regla**                                                  |
|-----------------------------|---------------------|---------------------------------------------------------------------|
| Tipo de café                | Lista               | Filtra las facturas disponibles (RF-22.1).                          |
| Facturas                    | Selección           | Facturas con saldo que no están en ninguna remesa; salen completas. |
| Número de remisión / remesa | Automático          | Prefijo del punto + 4 dígitos (ej.: TA0969).                        |
| Cantidad de empaques        | Digitado (numérico) | Sugerida: suma de los sacos; editable.                              |
| Tipo de empaque             | Lista               | NUEVO / USADO.                                                      |

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RF-12 | Archivos de la remesa</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Compras</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Sistema</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Al guardar una remisión, el sistema produce los cuatro archivos de su remesa: Para Operaciones, Para Open, Genera Plano y Para Almacafé, que se descargan desde Registrar Salidas o, después, desde Reimprimir Remisión.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-12.1</strong> ParaOperaciones: Excel (.xlsx) nombrado con el nombre del archivo, el número de la remisión y el tipo especial de café, pegados (ej.: ParaOperacionesTA0970NESPRESSO - FTUSA.xlsx). Es el único que incluye totales y dos columnas adicionales (ver fórmulas).</p>
<p><strong>RN-12.2</strong> ParaOpen: Excel (.xlsx) nombrado igual (ej.: ParaOpenTA0970NESPRESSO - FTUSA.xlsx).</p>
<p><strong>RN-12.3</strong> GeneraPlano: texto CSV separado por comas, nombrado igual (ej.: GeneraPlanoTA0970NESPRESSO - FTUSA.csv). Sin fila de encabezados, solo datos; mismas 18 columnas y orden de Access; fecha como texto AAAAMMDD; decimales con punto y todos sus decimales; enteros sin puntos de miles; un texto con coma va entre comillas; codificación Windows-1252 (ANSI).</p>
<p><strong>RN-12.4</strong> ParaAlmacafé: Excel (.xlsx) nombrado igual (ej.: ParaAlmacafeTA0970NESPRESSO - FTUSA.xlsx). Lleva el tipo especial de las compras de la remesa; si hay varios, van unidos con «+». Solo se quitan los caracteres que Windows no acepta en un nombre de archivo (\ / : * ? " &lt; &gt; |).</p>
<p><strong>RN-12.5</strong> En ParaOperaciones se muestran debajo de los datos las sumas de Cantidad, KAS y PR_TOTAL, el FACTOR PONDERADO y el VR KG PROM REMISION, como en el archivo del área (ParaOperacionesSA9987). Es la única diferencia de contenido frente a la exportación de Access.</p>
<p><strong>RN-12.6</strong> Los tres Excel salen como los generaba Access: Excel 2007 (.xlsx) con fila de encabezados, una hoja con el nombre de la consulta, las mismas columnas, orden y tipos de dato, la fecha de ParaOpen con formato mm-dd-yy y la fuente MS Sans Serif 11. Verificado celda por celda contra archivos reales de Access (23 y 24-nov-2026).</p>
<p><strong>RN-12.7</strong> El botón «Descargar las 4» baja los cuatro archivos; si el navegador pregunta si el sitio puede descargar varios archivos, se elige «Permitir». También hay un botón por archivo, y los mismos nombres se usan al descargar desde Reimprimir Remisión.</p></td>
</tr>
</tbody>
</table>

**Fórmulas — RF-12**

| **Concepto**                           | **Fórmula**                                         | **Ejemplo numérico**                       |
|----------------------------------------|-----------------------------------------------------|--------------------------------------------|
| **pr_Base**                            | Precio de la carga vigente al momento de la factura | —                                          |
| **vrSprTtl (valor sobreprecio total)** | Sobreprecio por kilo × Total de kilos               | —                                          |
| **SPR_Nest_Total**                     | pr_Base sin el costo                                | —                                          |
| **PR_Total**                           | Total bruto antes de descuentos                     | —                                          |
| **Vr_Kl_Remision**                     | Σ PR_TOTAL ÷ Σ Cantidad                             | Calculado sobre los totales de la remisión |
| **Factor_ponderado**                   | Σ KAS ÷ Σ Cantidad                                  | Calculado sobre los totales de la remisión |

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RF-13 | Compra de café seco — encabezado y datos del vendedor</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Compras Café Seco</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Registra la compra de café pergamino seco a un caficultor, cargando automáticamente los datos de la agencia, del anuncio vigente y del vendedor.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-13.1</strong> Para el Usuario la agencia es la que tiene asignada; para el Administrador es la seleccionada en el botón Agencias (RF-05.1). El campo no es editable.</p>
<p><strong>RN-13.2</strong> El campo Fondo aparece seleccionado para que el usuario elija entre RP y LF.</p>
<p><strong>RN-13.3</strong> El número de anuncio es un consecutivo propio de cada agencia: cada vez que se publica un anuncio (Administrador u Operaciones), el consecutivo de anuncio de la agencia aumenta en 1 por cada tipo de café (ej.: si la agencia tenía el 23, pasa al 24).</p>
<p><strong>RN-13.4</strong> Anuncio y Fecha Anuncio se llenan al seleccionar el tipo de café especial; la Fecha Anuncio es la fecha en que se publicó el anuncio.</p>
<p><strong>RN-13.5</strong> El número de factura es automático: prefijo de la agencia + consecutivo.</p>
<p><strong>RN-13.6</strong> Al digitar la cédula, el sistema llena los datos del vendedor desde TERCEROS. La tabla NESS solo se usa para confirmar si pertenece a un programa y validar su cupo; el bloque Información Federación se llena cuando el especial elegido es uno de sus programas.</p>
<p><strong>RN-13.7</strong> El sistema identifica si el vendedor es asociado (se muestra "S") o caficultor no asociado (se muestra "C").</p>
<p><strong>RN-13.8</strong> La compra se guarda con el anuncio (y los valores del Registro de Control) con que empezó, aunque el Administrador publique un anuncio nuevo mientras tanto; el servidor acepta el anuncio de la compra si es un anuncio de esa agencia, fondo y especial. Si el usuario intenta salir sin guardar y el precio cambió, el aviso dice: «El precio de este tipo de café se actualizó. Si sale, la próxima compra tomará el precio nuevo. ¿Está seguro?»</p>
<p><strong>RN-13.9</strong> Si hoy no se publicó anuncio, la compra toma el último anuncio vigente de la agencia, fondo y especial.</p>
<p><strong>RN-13.10</strong> Cédula inexistente: «Este número de cédula no existe.» Fallecido: «No se le puede facturar a un fallecido.» Especial de programa con una cédula que no está en ese programa: «CAFICULTOR NO PERTENECE A NINGUN PROGRAMA, NO LE PUEDE FACTURAR ESTE TIPO DE CAFE.» Kilos que pasan el cupo NESS: «CAFICULTOR EXCEDE CUPO ASIGNADO, NO LE PUEDE FACTURAR».</p>
<p><strong>RN-13.11</strong> No se puede facturar si la resolución DIAN de la agencia está vencida o se agotó su rango (RF-30).</p></td>
</tr>
<tr class="even">
<td><strong>Tablas afectadas</strong></td>
<td>REGISTRO_CONTROL, ANUNCIOS, PRODUCTO, NESS (lectura)</td>
</tr>
</tbody>
</table>

**Campos del formulario — RF-13**

| **Campo**                                                                 | **Tipo**   | **Origen / regla**                                                                                      |
|---------------------------------------------------------------------------|------------|---------------------------------------------------------------------------------------------------------|
| **Agencia**                                                               | Automático | Agencia del Usuario o la seleccionada por el Administrador en el botón Agencias (RF-05.1). No editable. |
| **Fondo**                                                                 | Lista      | RP / LF.                                                                                                |
| **Fecha**                                                                 | Automático | Fecha del día.                                                                                          |
| **Anuncio**                                                               | Automático | Consecutivo de anuncio de la agencia.                                                                   |
| **Fecha Anuncio**                                                         | Automático | Fecha de publicación del anuncio.                                                                       |
| **Factura**                                                               | Automático | Prefijo de agencia + consecutivo.                                                                       |
| **Cod Prod**                                                              | Automático | Tabla PRODUCTO, según el tipo de café.                                                                  |
| **Precio Base Carga PC**                                                  | Calculado  | Ver RF-14.                                                                                              |
| **Precio Pasilla**                                                        | Automático | Tomado del anuncio vigente.                                                                             |
| **Cédula (búsqueda)**                                                     | Digitado   | Cédula del vendedor.                                                                                    |
| **Cédula, Nombres y Apellidos, Programa, Cupo, Tipo, Dirección, Celular** | Automático | Tabla NESS.                                                                                             |
| **Especial**                                                              | Lista      | Tipo de café.                                                                                           |

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RF-14 | Compra de café seco — cálculo de calidad y valor del kilo</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Compras Café Seco</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Sistema</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Calcula los indicadores de calidad de la muestra y el valor a pagar por kilo a partir del anuncio y del Registro de Control.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-14.1</strong> Todos los parámetros (BaseCarga, TamMuestra, KgExcelso, FactorBase, PasillaRef, Costos) se leen del Registro de Control de la agencia.</p>
<p><strong>RN-14.2</strong> Si el anuncio tiene bonificación 0, la Bonificación de la compra es 0.</p>
<p><strong>RN-14.3</strong> Los campos de peso solo aceptan números.</p>
<p><strong>RN-14.4</strong> El campo Castigo se digita manualmente; al confirmarlo con Enter, el sistema ejecuta los cálculos de Vr. Kilo, Vr. Bruto, descuentos y Neto a Pagar y los muestra.</p>
<p><strong>RN-14.5</strong> Cuando la pasilla total es menor que la pasilla de referencia, el segundo término del Vr. Kilo es negativo y reduce el valor del kilo.</p>
<p><strong>RN-14.6</strong> Vr. Bruto corresponde al valor del inventario de la compra.</p>
<p><strong>RN-14.7</strong> El Castigo solo acepta cero o valores negativos. Si el usuario presiona Enter sin digitar, queda en 0; si digita un valor positivo (ej.: 23), el sistema lo registra como negativo (−23).</p>
<p><strong>RN-14.8</strong> El costo se resta una sola vez, en el Precio Base Carga PC; Pr Sustentación y Precio Base ya lo traen descontado.</p>
<p><strong>RN-14.9</strong> Validaciones de la muestra, al dar Enter en cada campo: Peso Tot Alm mayor que 0 y no mayor que el Tamaño de Muestra («Peso Tot Alm no puede ser mayor que la muestra (250 g)»); Peso Tot Pasilla entre 0 y Peso Tot Alm y menor que él («La pasilla debe ser menor que la almendra total»).</p>
<p><strong>RN-14.10</strong> El Destare debe ser menor que los Kilos Brutos: «El destare no puede ser mayor o igual que los Kilos Brutos». Aplica en todas las pantallas de compra.</p>
<p><strong>RN-14.11</strong> En cafés especiales, si el Factor supera el Umbral Cafés Especiales del Registro de Control (ej.: 93,33), el café no se acepta en ese especial y debe facturarse en una categoría inferior; el sistema avisa y vacía la muestra.</p>
<p><strong>RN-14.12</strong> El Vr. Kilo y el Vr. Bruto se redondean al peso (desde ,50 sube).</p></td>
</tr>
</tbody>
</table>

**Campos del formulario — RF-14**

| **Campo**            | **Tipo**   | **Origen / regla**                                                                                          |
|----------------------|------------|-------------------------------------------------------------------------------------------------------------|
| **Pr Sustentación**  | Calculado  | Ver fórmulas.                                                                                               |
| **Bonificación**     | Calculado  | Ver fórmulas.                                                                                               |
| **Costos**           | Automático | Registro de Control.                                                                                        |
| **Peso Tot Alm**     | Digitado   | Solo números (gramos).                                                                                      |
| **Porc Merma %**     | Calculado  |                                                                                                             |
| **Peso Tot Pasilla** | Digitado   | Gramos de pasilla en la muestra.                                                                            |
| **Porc Kg Pas %**    | Calculado  |                                                                                                             |
| **Peso Alm Sana**    | Digitado   | Peso del excelso en gramos.                                                                                 |
| **Factor**           | Calculado  |                                                                                                             |
| **Sacos**            | Digitado   |                                                                                                             |
| **Kilos Brutos**     | Digitado   |                                                                                                             |
| **Destare**          | Digitado   | Valor estimado.                                                                                             |
| **Kilos Netos**      | Calculado  |                                                                                                             |
| **Castigo**          | Digitado   | Solo cero o negativos; un valor positivo se convierte en negativo. Al confirmarlo se ejecutan los cálculos. |
| **Vr. Kilo**         | Calculado  |                                                                                                             |
| **Vr. Bruto**        | Calculado  |                                                                                                             |

**Fórmulas — RF-14**

| **Concepto**                 | **Fórmula**                                              | **Ejemplo numérico**                          |
|------------------------------|----------------------------------------------------------|-----------------------------------------------|
| **Precio Base Carga PC**     | PrecioCarga − (Costos × BaseCarga)                       | 1.546.900 − (0 × 125) = 1.546.900             |
| **Pr Sustentación (por kg)** | Precio Base Carga PC ÷ Base Carga                        | 1.546.900 ÷ 125 = 12.375,20                   |
| **Bonificación (por kg)**    | SobrePrCargaEsp ÷ BaseCarga                              | 80.000 ÷ 125 = 640,00                         |
| **Precio Base (por kg)**     | Pr Sustentación + Bonificación                           | 12.375,20 + 640,00 = 13.015,20                |
| **Porc Merma %**             | (TamMuestra − PesoTotAlm) ÷ TamMuestra × 100             | (250 − 198,3) ÷ 250 × 100 = 20,68 %           |
| **Porc Kg Pas %**            | PesoTotPasilla ÷ TamMuestra × 100                        | 7,1 ÷ 250 × 100 = 2,84 %                      |
| **Factor**                   | (TamMuestra × KgExcelso) ÷ PesoAlmSana                   | 250 × 70 ÷ 186,17 = 94,00                     |
| **Kilos Netos**              | KilosBrutos − Destare                                    | —                                             |
| **Pasilla Total Kg**         | Factor × (PorcKgPas ÷ 100)                               | 94,0001 × 0,0284 = 2,6696                     |
| **Vr. Kilo — término 1**     | (FactorBase ÷ Factor) × PrecioBase                       | (94 ÷ 94,0001) × 13.015,20 = 13.015,19        |
| **Vr. Kilo — término 2**     | ((PasillaTotalKg − PasillaRef) ÷ Factor) × PrecioPasilla | ((2,6696 − 6,36) ÷ 94,0001) × 6.000 = −235,56 |
| **Vr. Kilo**                 | Término 1 + Término 2                                    | 13.015,19 + (−235,56) = 12.779,63             |
| **Vr. Bruto**                | Vr. Kilo × Kilos Netos                                   | —                                             |

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RF-15 | Descuentos y neto a pagar</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Compras Café Seco / Café Verde</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Sistema, Usuario</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Calcula los descuentos de ley y de la cooperativa sobre el valor de la compra y obtiene el neto a pagar.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-15.1</strong> Si el vendedor es asociado (S): no se aplica descuento cooperativo; se aplica Aporte Asociado = PorcAporte sobre el Vr. Bruto.</p>
<p><strong>RN-15.2</strong> Si el vendedor no es asociado (C): se aplica Descuento Cooperativo = PorcDescCoop sobre el Vr. Bruto.</p>
<p><strong>RN-15.3</strong> Descuento Financiero: valor digitado que corresponde al valor del cheque.</p>
<p><strong>RN-15.4</strong> Otros Descuentos: valor digitado con los valores a descontar.</p>
<p><strong>RN-15.5</strong> El Neto a Pagar se muestra de forma temporal tras aplicar el aporte o descuento cooperativo y se actualiza al digitar Descuento Financiero y Otros Descuentos.</p>
<p><strong>RN-15.6</strong> La retención en la fuente se calcula según RF-16.</p>
<p><strong>RN-15.7</strong> Todos los valores en pesos son enteros (desde ,50 sube).</p>
<p><strong>RN-15.8</strong> La sección de liquidación es igual en todas las compras (Seco, Verde, Pasilla, Facturar Anunciadas y Facturar con Cupos): fila 1 Vr. Kilo, Vr. Bruto y Neto a Pagar (resaltado); fila 2 Aporte Socio o Descuento Coop (según el tipo del vendedor), Retefuente y, a la derecha, Otros Desctos.</p></td>
</tr>
</tbody>
</table>

**Fórmulas — RF-15**

| **Concepto**                  | **Fórmula**                                                                                              | **Ejemplo numérico**   |
|-------------------------------|----------------------------------------------------------------------------------------------------------|------------------------|
| **Aporte Asociado (S)**       | Vr. Bruto × PorcAporte                                                                                   | Ej.: Vr. Bruto × 0,8 % |
| **Descuento Cooperativo (C)** | Vr. Bruto × PorcDescCoop                                                                                 | Ej.: Vr. Bruto × 0,8 % |
| **Neto a Pagar**              | Vr. Bruto − (Aporte Asociado ó Desc. Cooperativo) − Retefuente − Descuento Financiero − Otros Descuentos | —                      |

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RF-16 | Retención en la fuente acumulada diaria</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Compras Café Seco / Café Verde</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Sistema</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Aplica la retención en la fuente sobre el acumulado diario de compras de cada vendedor (cédula), de modo que al final del día la retención total sea exactamente PorcRete del total comprado, si ese total supera la base.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-16.1</strong> La base (BaseRete) y el porcentaje (PorcRete) se leen del Registro de Control. El porcentaje vigente es 0,5 % (el valor se divide entre 100, igual que en Access).</p>
<p><strong>RN-16.2</strong> El acumulado se controla por vendedor (cédula) y por día: suma las compras de café seco, café verde y pasilla del vendedor en la fecha, en todas las agencias y fondos.</p>
<p><strong>RN-16.3</strong> Si el acumulado del día, incluida la compra actual, no supera la base, la retención es 0.</p>
<p><strong>RN-16.4</strong> Si lo supera: Retención de la compra = Acumulado del día × PorcRete − retención ya cobrada ese día. Así, la compra que pasa la base cobra también lo pendiente de las compras anteriores del día, y las siguientes cobran solo lo suyo.</p>
<p><strong>RN-16.5</strong> Si antes se retuvo de más en el día (por ejemplo por un porcentaje mal digitado), la fórmula puede dar negativo y la factura devuelve la diferencia. El área lo confirmó como correcto (18-nov-2026).</p>
<p><strong>RN-16.6</strong> La retención se redondea al peso (desde ,50 sube).</p>
<p><strong>RN-16.7</strong> Al día siguiente el acumulado del vendedor empieza en cero.</p>
<p><strong>RN-16.8</strong> Aplica en café seco, café verde, pasilla, Facturar Compras Anunciadas y Facturar con Cupos.</p></td>
</tr>
</tbody>
</table>

**Fórmulas — RF-16**

| **Concepto**           | **Fórmula**                                                                              | **Ejemplo numérico**                           |
|------------------------|------------------------------------------------------------------------------------------|------------------------------------------------|
| Acumulado del día      | Σ Vr. Bruto del vendedor (cédula) en la fecha, en todas las agencias, incluida la actual | 3.551.863 + 5.247.263 = 8.799.126              |
| Retención de la compra | Acumulado × PorcRete − retención ya cobrada en el día (si el acumulado supera la base)   | Base 8.379.840; 8.799.126 × 0,5 % − 0 = 43.996 |
| Compra siguiente       | Nuevo acumulado × PorcRete − retención ya cobrada                                        | 14.305.131 × 0,5 % − 43.996 = 27.530           |
| Total del día          | Σ retenciones del día = Acumulado final × PorcRete                                       | 43.996 + 27.530 = 71.526                       |

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RF-17 | Formas de pago</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Compras (Café Seco, Café Verde, Pasilla, Compras a Futuro)</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Usuario</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Distribuye el neto a pagar entre efectivo, cheque, datáfono y transferencia.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-17.1</strong> El campo Efectivo se habilita solo cuando el Neto a Pagar ya está calculado.</p>
<p><strong>RN-17.2</strong> Si el usuario presiona Enter sin digitar valor, todo el Neto a Pagar pasa a Efectivo.</p>
<p><strong>RN-17.3</strong> Las formas de pago se diligencian en este orden: <strong>Efectivo, Cheque, Datáfono y Transferencia</strong>.</p>
<p><strong>RN-17.4</strong> Cada forma de pago aparece solo si las anteriores no cubren el Neto a Pagar. Si el efectivo cubre todo, no aparece Cheque; si efectivo + cheque no lo cubren, aparece Datáfono; si aún falta, aparece Transferencia.</p>
<p><strong>RN-17.5</strong> Al aparecer Cheque se muestran el valor del cheque y el Número de Cheque.</p>
<p><strong>RN-17.6</strong> Cuando la suma de las formas de pago es igual al Neto a Pagar, se llena el Total F. de Pago y se habilita la generación de la factura.</p>
<p><strong>RN-17.7</strong> Los campos de formas de pago se muestran en forma horizontal, uno al lado del otro, y van apareciendo en orden a medida que se necesitan.</p>
<p><strong>RN-17.8</strong> El número de cheque son los últimos 4 dígitos: sin número, «Digite el número de cheque»; con 3 o 5 dígitos, «El cheque son los últimos 4 dígitos».</p>
<p><strong>RN-17.9</strong> Si las formas de pago no suman el Neto a Pagar: «FORMA DE PAGO DESCUADRADA, REVISE» y no se habilita Imprimir.</p></td>
</tr>
</tbody>
</table>

**Fórmulas — RF-17**

| **Concepto**         | **Fórmula**                                  | **Ejemplo numérico**           |
|----------------------|----------------------------------------------|--------------------------------|
| **Total F. de Pago** | Efectivo + Cheque + Datáfono + Transferencia | Debe ser igual al Neto a Pagar |

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RF-18 | Registro de la compra y generación de facturas</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Compras Café Seco / Café Verde</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Sistema</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Guarda la compra, actualiza las tablas relacionadas y genera los documentos soporte.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-18.1</strong> Al guardar, el sistema actualiza las tablas COMPRAS, INVENTARIO, CAJA y SUMINISTROS.</p>
<p><strong>RN-18.2</strong> SUMINISTROS funciona como la caja donde se actualizan los valores de la cuenta corriente.</p>
<p><strong>RN-18.3</strong> Se generan dos facturas: una para el caficultor y otra para operaciones.</p>
<p><strong>RN-18.4</strong> El consecutivo de factura de la agencia se incrementa en 1.</p>
<p><strong>RN-18.5</strong> Un doble clic en Imprimir genera una sola factura.</p>
<p><strong>RN-18.6</strong> Después de imprimir sale «Compra registrada. Documento soporte generado.»; se cierra con Enter, Esc o Aceptar y el cursor queda en el primer campo (Fondo) para la siguiente compra.</p>
<p><strong>RN-18.7</strong> Según la forma de pago, el efectivo va a CAJA; el cheque y la transferencia afectan la cuenta corriente (SUMINISTROS); el datáfono queda pendiente en el Informe Datáfono.</p></td>
</tr>
<tr class="even">
<td><strong>Tablas afectadas</strong></td>
<td>COMPRAS, INVENTARIO, CAJA, SUMINISTROS</td>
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
<td colspan="2"><strong>RF-19 | Compra de café verde</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Compras Café Verde</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Registra la compra de café verde, cuyo valor se calcula a partir de los kilos verdes y el valor del kilo comprado.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-19.1</strong> El fondo siempre es RP (Recursos Propios) y no es modificable.</p>
<p><strong>RN-19.2</strong> Los campos de agencia, fecha, anuncio, fecha anuncio, código de producto, factura y precio base se comportan igual que en café seco (RF-13).</p>
<p><strong>RN-19.3</strong> Información Federación: al digitar la cédula se cargan Cédula, Nombres y Apellidos, Programa y el indicador de Asociado.</p>
<p><strong>RN-19.4</strong> El Especial es siempre CV y la Bonificación es siempre 0.</p>
<p><strong>RN-19.5</strong> Pr Alm Sana, Pr_AlmDefec, Peso Tot Alm, Peso Tot Pasilla y Peso Alm Sana se toman del Registro de Control (valores de café verde). Porc Merma, Porc Kg Pas y Factor se calculan con las fórmulas de café seco a partir de esos valores.</p>
<p><strong>RN-19.6</strong> El usuario solo digita: Cédula, Sacos (solo números), Kilos Brutos, Destare, Vr. Kilo Comp, Castigo y Descuento Fro. Castigo y Descuento Fro se digitan según la compra; todo lo demás se llena o se calcula solo.</p>
<p><strong>RN-19.7</strong> Kilos Netos y Kilos Verdes se calculan como Kilos Brutos − Destare.</p>
<p><strong>RN-19.8</strong> El valor de la compra es Vr. Kilo Comp × Kilos Verdes.</p>
<p><strong>RN-19.9</strong> Los Costos se toman del Registro de Control, igual que en café seco.</p>
<p><strong>RN-19.10</strong> El Castigo sigue la misma regla de café seco: solo acepta cero o valores negativos.</p>
<p><strong>RN-19.11</strong> Los descuentos, retención en la fuente, formas de pago y actualización de tablas son iguales a café seco (RF-15 a RF-18).</p>
<p><strong>RN-19.12</strong> La liquidación muestra Vr. Kilo, Vr. Bruto, Aporte Socio o Descuento Coop, Retefuente, Otros Desctos y Neto a Pagar, acomodados igual que en café seco (RN-15.8). Ej.: 497 kilos verdes × 8.000 = 3.976.000; Aporte 2 % = 79.520; Neto 3.896.480.</p>
<p><strong>RN-19.13</strong> Kilos Netos (equivalente en pergamino) = Kilos Verdes × Porcentaje Café Verde (50 %); se usa para inventario y remesa, no para pagar.</p>
<p><strong>RN-19.14</strong> Si faltan los valores de café verde en el Registro de Control, la pantalla no deja comprar: «Faltan los valores de café verde en el Registro de Control … Pídale al Administrador que los digite.»</p></td>
</tr>
<tr class="even">
<td><strong>Tablas afectadas</strong></td>
<td>COMPRAS, INVENTARIO, CAJA, SUMINISTROS; REGISTRO_CONTROL (lectura)</td>
</tr>
</tbody>
</table>

**Campos del formulario — RF-19**

| **Campo**                                                                           | **Tipo**            | **Origen / regla**                                         |
|-------------------------------------------------------------------------------------|---------------------|------------------------------------------------------------|
| **Agencia, Fecha, Anuncio, Fecha Anuncio, Cód Prod, Factura, Precio Base Carga PC** | Automático          | Igual que café seco.                                       |
| **Fondo**                                                                           | Automático          | Siempre RP.                                                |
| **Información Federación**                                                          | Automático          | Cédula, Nombres y Apellidos, Programa, Asociado.           |
| **Cédula**                                                                          | Digitado            |                                                            |
| **Especial**                                                                        | Automático          | Siempre CV.                                                |
| **Pr Alm Sana, Pr_AlmDefec**                                                        | Automático          | Registro de Control (café verde).                          |
| **Bonificación**                                                                    | Automático          | Siempre 0.                                                 |
| **Costos**                                                                          | Automático          | Registro de Control.                                       |
| **Peso Tot Alm, Peso Tot Pasilla, Peso Alm Sana**                                   | Automático          | Registro de Control (café verde). Ej.: 140, 12,5 y 186,18. |
| **Porc Merma %, Porc Kg Pas %, Factor**                                             | Calculado           | Ej.: 44 %, 5 % y 94.                                       |
| **Sacos**                                                                           | Digitado (numérico) |                                                            |
| **Kilos Brutos**                                                                    | Digitado            |                                                            |
| **Destare**                                                                         | Digitado            |                                                            |
| **Kilos Netos**                                                                     | Calculado           | Kilos Brutos − Destare.                                    |
| **Kilos Verdes**                                                                    | Calculado           | Kilos Brutos − Destare.                                    |
| **Vr. Kilo Comp**                                                                   | Digitado            | Valor pagado por kilo verde.                               |
| **Castigo**                                                                         | Digitado            | Solo cero o negativos.                                     |
| **Descuento Fro**                                                                   | Digitado            | Descuento financiero.                                      |
| **Efectivo, Tot F de Pago**                                                         | Pago                | Ver RF-17.                                                 |
| **Vr. Kilo, Retefuente, Otros Dscts**                                               | Liquidación         | Liquidación del documento soporte.                         |

**Fórmulas — RF-19**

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
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RF-20 | Compra Pasilla</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Compras</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Registra la compra de pasilla a un caficultor; el valor del kilo se calcula con el precio por punto del anuncio de pasilla y el porcentaje de almendra de la muestra.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-20.1</strong> Para el Usuario la agencia es la que tiene asignada; para el Administrador es la seleccionada en el botón Agencias (RF-05.1). El campo no es editable.</p>
<p><strong>RN-20.2</strong> El Fondo siempre es RP y se llena automáticamente.</p>
<p><strong>RN-20.3</strong> La Fecha es la del día y no es editable.</p>
<p><strong>RN-20.4</strong> Anuncio, Fecha Anuncio y Pr Punto se toman del anuncio de pasilla publicado en RF-09.</p>
<p><strong>RN-20.5</strong> La factura se numera con el prefijo de la agencia y un consecutivo propio de pasilla, independiente del de café seco.</p>
<p><strong>RN-20.6</strong> El Cod Prod se toma de inventario. El campo Especial siempre es Pasilla.</p>
<p><strong>RN-20.7</strong> Al digitar la cédula (solo números) se llenan Información Federación, Nombres, Apellidos, Tipo, Dirección y Celular desde la base de datos.</p>
<p><strong>RN-20.8</strong> Los parámetros TamMuestra, BasePasilla (hoy 12,5), BaseCarga y Costos se leen del Registro de Control.</p>
<p><strong>RN-20.9</strong> Descuentos, retención en la fuente, formas de pago y generación de facturas funcionan igual que en café seco (RF-15 a RF-18).</p>
<p><strong>RN-20.10</strong> Al generar la factura se actualizan COMPRAS, INVENTARIO, CAJA y SUMINISTROS.</p>
<p><strong>RN-20.11</strong> Peso Almendra debe ser mayor que 0 y no mayor que el Tamaño de Muestra; se valida al dar Enter.</p>
<p><strong>RN-20.12</strong> La liquidación se muestra igual que en café seco (RN-15.8).</p></td>
</tr>
<tr class="even">
<td><strong>Tablas afectadas</strong></td>
<td>COMPRAS, INVENTARIO, CAJA, SUMINISTROS; ANUNCIOS, REGISTRO_CONTROL, TERCEROS (lectura)</td>
</tr>
</tbody>
</table>

**Campos del formulario — RF-20**

| **Campo**                                                            | **Tipo**             | **Origen / regla**                                                                                      |
|----------------------------------------------------------------------|----------------------|---------------------------------------------------------------------------------------------------------|
| **Agencia**                                                          | Automático           | Agencia del Usuario o la seleccionada por el Administrador en el botón Agencias (RF-05.1). No editable. |
| **Fondo**                                                            | Automático           | Siempre RP.                                                                                             |
| **Fecha**                                                            | Automático           | Fecha del día. No editable.                                                                             |
| **Anuncio**                                                          | Automático           | Del anuncio de pasilla.                                                                                 |
| **Fecha Anuncio**                                                    | Automático           | Fecha en que se publicó el anuncio.                                                                     |
| **Factura**                                                          | Automático           | Prefijo + consecutivo de pasilla.                                                                       |
| **Cod Prod**                                                         | Automático           | Tomado de inventario.                                                                                   |
| **Pr Base Carga Perg Seco**                                          | Calculado            | Igual que café seco.                                                                                    |
| **Cédula**                                                           | Digitado (numérico)  | Al digitarla se llenan los datos del vendedor.                                                          |
| **Información Federación, Nombres, Apellidos, Tipo, Dirección, Cel** | Automático           | Base de datos de terceros.                                                                              |
| **Especial**                                                         | Automático           | Siempre Pasilla.                                                                                        |
| **Pr Punto**                                                         | Automático           | Del anuncio de pasilla.                                                                                 |
| **Peso Almendra**                                                    | Digitado             | Gramos de almendra en la muestra.                                                                       |
| **% Almendra**                                                       | Calculado            |                                                                                                         |
| **Sacos**                                                            | Digitado             |                                                                                                         |
| **Kilos Brutos**                                                     | Digitado             |                                                                                                         |
| **Destare**                                                          | Digitado             |                                                                                                         |
| **Kilos Netos**                                                      | Calculado            |                                                                                                         |
| **Descuento Fro**                                                    | Digitado             | Descuento financiero.                                                                                   |
| **Efectivo, Cheque, Datáfono, Transferencia, Tot F de Pago**         | Pago                 | Ver RF-17.                                                                                              |
| **Vr. Kilo**                                                         | Calculado            |                                                                                                         |
| **Vr. Bruto**                                                        | Calculado            |                                                                                                         |
| **Vr. Inventario**                                                   | Calculado            | Igual al Vr. Bruto.                                                                                     |
| **Neto a Pagar, Retefuente, Otros Dscts**                            | Calculado / Digitado | Ver RF-15 y RF-16.                                                                                      |

**Fórmulas — RF-20**

| **Concepto**                | **Fórmula**                                  | **Ejemplo numérico**                     |
|-----------------------------|----------------------------------------------|------------------------------------------|
| **Pr Base Carga Perg Seco** | PrecioCarga − (Costos × BaseCarga)           | —                                        |
| **% Almendra**              | (PesoAlmendra ÷ TamMuestra) × 100            | —                                        |
| **Kilos Netos**             | KilosBrutos − Destare                        | —                                        |
| **Vr. Kilo**                | (PrPunto × %Almendra ÷ BasePasilla) − Costos | BasePasilla = 12,5 (Registro de Control) |
| **Vr. Bruto**               | Kilos Netos × Vr. Kilo                       | —                                        |
| **Vr. Inventario**          | = Vr. Bruto                                  | —                                        |

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RF-21 | Compras a Futuro</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Compras</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Presenta el submenú de Compras a Futuro con las opciones: Asignar Cupo a Anuncios, Facturar Anuncios con Cupos, Anunciadas Hoy, Ingresar Compras a Futuro, Facturar Compras Anunciadas, Generar Informe Anuncios a Futuro, Generar Informe Saldo Anuncios y Volver al Panel de Control Compras.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-21.1</strong> Cada opción abre la pantalla descrita en los requerimientos RF-21.1 a RF-21.7.</p>
<p><strong>RN-21.2</strong> "Volver al Panel de Control Compras" regresa al Menú de Compras (RF-10).</p>
<p><strong>RN-21.3</strong> El módulo maneja dos controles de saldo distintos: el cupo de la agencia por anuncio (RF-21.1 y RF-21.2) y lo comprometido por cada productor según su cédula (RF-21.4 y RF-21.5).</p></td>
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
<td colspan="2"><strong>RF-21.1 | Asignar Cupo a Anuncios</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Compras a Futuro</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Permite asignar a un anuncio su cupo, es decir, el total de kilos permitidos para comprar con ese anuncio.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-21.1.1</strong> El Usuario solo ve los anuncios de su agencia; al Administrador se le muestran los de la agencia seleccionada en el botón Agencias (RF-05.1). El campo Agencia no es editable.</p>
<p><strong>RN-21.1.2</strong> El anuncio se elige de una lista desplegable (se muestra como TA-3755 · especial · precio) o escribiendo su número o su precio.</p>
<p><strong>RN-21.1.3</strong> La lista no muestra anuncios de pasilla ni de café verde, ni anuncios que ya tienen cupo.</p>
<p><strong>RN-21.1.4</strong> Al seleccionar el anuncio se llenan Fecha, Especial, Pr Base CPS, Pr Sustentación, Pr Almendra Defec, Bonificación y Costos.</p>
<p><strong>RN-21.1.5</strong> Kilos Entregados es informativo: suma los kilos netos de todas las compras válidas (no anuladas) con ese anuncio y ese tipo de café, normales y de cupo.</p>
<p><strong>RN-21.1.6</strong> Kilos con Cupo muestra solo lo comprado por Facturar Anuncios con Cupos.</p>
<p><strong>RN-21.1.7</strong> Al digitar el Cupo y dar Enter, el Saldo queda igual al Cupo (Cupo 200 → Saldo 200), aunque el anuncio ya tenga Kilos Entregados.</p>
<p><strong>RN-21.1.8</strong> Saldo = Cupo − Kilos con Cupo: solo baja con las compras de Facturar con Cupos y sube si se restauran. Las compras normales con ese anuncio no descuentan del cupo ni se frenan por él.</p>
<p><strong>RN-21.1.9</strong> Un anuncio que ya tiene cupo no se puede cambiar: «Este anuncio ya tiene cupo; no se puede cambiar».</p>
<p><strong>RN-21.1.10</strong> Al guardar sale «Cupo guardado correctamente.» y el cupo queda en CUPOS_ANUNCIOS.</p></td>
</tr>
<tr class="even">
<td><strong>Tablas afectadas</strong></td>
<td>CUPOS_ANUNCIOS (escritura), COMPRAS (lectura de kilos)</td>
</tr>
</tbody>
</table>

**Campos del formulario — RF-21.1**

| **Campo**         | **Tipo**         | **Origen / regla**                                                                                                                               |
|-------------------|------------------|--------------------------------------------------------------------------------------------------------------------------------------------------|
| Anuncio           | Lista / Digitado | Lista de anuncios de la agencia (sin pasilla ni verde). Permite escribir el número de anuncio o el precio (Pr Base Carg Perg Seco) para filtrar. |
| Agencia           | Automático       | Agencia del Usuario o la seleccionada por el Administrador en el botón Agencias (RF-05.1). No editable.                                          |
| Fecha             | Automático       | Fecha del anuncio seleccionado.                                                                                                                  |
| Especial          | Automático       | Tomado del anuncio.                                                                                                                              |
| Pr Base CPS       | Automático       | Tomado del anuncio.                                                                                                                              |
| Pr Sustentación   | Automático       | Tomado del anuncio.                                                                                                                              |
| Pr Almendra Defec | Automático       | Tomado del anuncio.                                                                                                                              |
| Bonificación      | Automático       | Tomado del anuncio.                                                                                                                              |
| Costos            | Automático       | Tomado del anuncio.                                                                                                                              |
| Kilos Entregados  | Calculado        | Todas las compras válidas con el anuncio y su tipo de café (informativo).                                                                        |
| Kilos con Cupo    | Calculado        | Solo las compras hechas por Facturar con Cupos.                                                                                                  |
| Cupo              | Digitado         | Total de kilos permitidos para el anuncio.                                                                                                       |
| Saldo             | Calculado        | Al asignar = Cupo. Luego Cupo − Kilos con Cupo.                                                                                                  |

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RF-21.2 | Facturar Anuncios con Cupos</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Compras a Futuro</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Registra la compra de café con un anuncio que tiene cupo asignado, controlando que los kilos no superen el saldo del anuncio.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-21.2.1</strong> Para el Usuario la agencia es la que tiene asignada; para el Administrador es la seleccionada en el botón Agencias (RF-05.1). El campo no es editable.</p>
<p><strong>RN-21.2.2</strong> El formulario se diligencia igual que la compra de café seco, con las mismas reglas, fórmulas y operaciones (RF-13 a RF-18).</p>
<p><strong>RN-21.2.3</strong> Después de seleccionar el Fondo, el usuario elige el Especial. Al seleccionarlo se abre una ventana emergente con la lista de anuncios con cupo de ese especial para elegir.</p>
<p><strong>RN-21.2.4</strong> La ventana muestra la información del anuncio elegido: Anuncio, Agencia, Fecha, Pr Almendra Sana, Pr Almendra Defec, Bonificación, Costos, Pr Inc Calidad, Pr Base CPS, Especial, Cupo, Kl_Entregados y Saldo.</p>
<p><strong>RN-21.2.5</strong> Esta Entrega es el único campo editable de la ventana: los kilos que se van a entregar con ese anuncio. Si superan el saldo del cupo, el sistema no lo permite.</p>
<p><strong>RN-21.2.6</strong> Al aceptar la ventana, Kilos Netos queda de una vez igual a Esta Entrega; después se digitan Kilos Brutos y el Destare se calcula solo (Brutos − Netos), como en Access.</p>
<p><strong>RN-21.2.7</strong> El saldo del anuncio se descuenta con los kilos digitados en Estado entrega.</p>
<p><strong>RN-21.2.8</strong> Si el usuario sale del formulario o no completa la compra hasta generar la factura, la información no se guarda y el saldo queda intacto. Antes de salir, el sistema pregunta si está seguro, advirtiendo que la información se borrará y no se podrá recuperar.</p>
<p><strong>RN-21.2.9</strong> Una vez generada la factura, el saldo disminuye y la compra ya no se puede borrar ni editar desde esta pantalla.</p>
<p><strong>RN-21.2.10</strong> Cuando el saldo llega a cero, el anuncio deja de aparecer en la lista.</p>
<p><strong>RN-21.2.11</strong> La compra se guarda en la tabla COMPRAS.</p>
<p><strong>RN-21.2.12</strong> La compra toma los precios del anuncio al que se le asignó el cupo, no los del anuncio del día.</p>
<p><strong>RN-21.2.13</strong> La compra queda marcada como compra de cupo; solo esas compras bajan el saldo del cupo (RN-21.1.8).</p></td>
</tr>
<tr class="even">
<td><strong>Tablas afectadas</strong></td>
<td>ANUNCIOS (saldo), COMPRAS</td>
</tr>
</tbody>
</table>

**Campos de la ventana emergente — RF-21.2**

| **Campo**             | **Tipo**   | **Origen / regla**                                                             |
|-----------------------|------------|--------------------------------------------------------------------------------|
| **Anuncio**           | Automático | Número del anuncio.                                                            |
| **Agencia**           | Automático | Nombre de la agencia.                                                          |
| **Fecha**             | Automático | Fecha en que se hizo el anuncio.                                               |
| **Pr Almendra Sana**  | Automático | Tomado del anuncio.                                                            |
| **Pr Almendra Defec** | Automático | Tomado del anuncio.                                                            |
| **Bonificación**      | Automático | Tomado del anuncio.                                                            |
| **Costos**            | Automático | Tomado del anuncio.                                                            |
| **Pr Inc Calidad**    | Automático | Tomado del anuncio.                                                            |
| **Pr Base CPS**       | Automático | Tomado del anuncio.                                                            |
| **Especial**          | Automático | Tipo de café al que pertenece el anuncio.                                      |
| **Cupo**              | Automático | Valor del cupo establecido (RF-21.1).                                          |
| **Kl_Entregados**     | Automático | Kilos entregados hasta el momento.                                             |
| **Saldo**             | Automático | Kilos que aún se pueden facturar; disminuye hasta llegar a cero.               |
| **Estado entrega**    | Digitado   | Kilos de café que se van a entregar con el anuncio. No puede superar el Saldo. |

**Campos del formulario — RF-21.2**

| **Campo**                                                                                  | **Tipo**        | **Origen / regla**                                                                                      |
|--------------------------------------------------------------------------------------------|-----------------|---------------------------------------------------------------------------------------------------------|
| **Agencia**                                                                                | Automático      | Agencia del Usuario o la seleccionada por el Administrador en el botón Agencias (RF-05.1). No editable. |
| **Fondo**                                                                                  | Lista           | RP / LF.                                                                                                |
| **Especial**                                                                               | Lista           | Al seleccionarlo se abre la ventana emergente de anuncios con cupo.                                     |
| **Kilos Entregados**                                                                       | Automático      | Recuadro con el valor digitado en Estado entrega.                                                       |
| **Fecha, Anuncio, Fecha Anuncio, Factura, Cod Prod, Precio Base Carga PC, Precio Pasilla** | Automático      | Igual que café seco (RF-13).                                                                            |
| **Cédula (búsqueda)**                                                                      | Digitado        | Cédula del vendedor.                                                                                    |
| **Información Federación: Cédula, Nombres y Apellidos, Programa**                          | Automático      | Se completan con la información de la cédula digitada.                                                  |
| **Tipo, Dirección, Cel**                                                                   | Automático      | Datos del vendedor.                                                                                     |
| **Pr Alm Sana, Bonificación, Costos**                                                      | Automático      | Igual que café seco (RF-14).                                                                            |
| **Peso Tot Alm, Porc Merma %, Peso Tot Pasilla, Porc Kg Pas %, Peso Alm Sana, Factor**     | Según café seco | Mismas reglas y fórmulas de RF-14.                                                                      |
| **Sacos, Kilos Brutos, Destare, Kilos Netos, Castigo**                                     | Según café seco | Mismas reglas y fórmulas de RF-14.                                                                      |

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RF-21.3 | Anunciadas de Hoy</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Compras a Futuro</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Muestra las compras a futuro registradas, agrupadas por anuncio, con los kilos anunciados, entregados y el saldo.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-21.3.1</strong> Por defecto muestra las compras a futuro registradas hoy (por la fecha en que se registró la compra a futuro, en hora de Colombia), aunque usen el anuncio de un día anterior.</p>
<p><strong>RN-21.3.2</strong> Tiene Desde y Hasta para ver las de otras fechas y la casilla «Ver todas las que tienen saldo pendiente», que muestra todas las que aún tienen kilos por entregar, de cualquier fecha.</p>
<p><strong>RN-21.3.3</strong> Columnas: Anuncio, Fecha Anuncio, Especial, Pr Alm Sana, Productores, Kilos Anunciados, Kl_Entregados y Saldo.</p>
<p><strong>RN-21.3.4</strong> La pantalla es solo de consulta.</p></td>
</tr>
<tr class="even">
<td><strong>Tablas afectadas</strong></td>
<td>COMPRAS_ANUNCIADAS, ANUNCIOS (lectura)</td>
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
<td colspan="2"><strong>RF-21.4 | Ingresar Compras a Futuro</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Compras a Futuro</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Registra el compromiso de compra a futuro con un productor: los kilos que entregará con un anuncio del día.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-21.4.1</strong> El usuario solo digita la Cédula, la Fecha Entrega y los Kilos, y selecciona el Especial y el Anuncio; todo lo demás se calcula automáticamente.</p>
<p><strong>RN-21.4.2</strong> Hay dos campos de cédula: en uno se digita la cédula y el otro (Información Federación) se completa con la misma información, junto con Nombres y Apellidos y Programa.</p>
<p><strong>RN-21.4.3</strong> La lista de anuncios trae el último anuncio vigente de cada tipo de café de la agencia; si hoy no se publicó anuncio, toma el último publicado, como en Access (cambia la regla de la v1.4, que pedía solo los del día).</p>
<p><strong>RN-21.4.4</strong> En la lista de anuncios se muestra el número de anuncio y su precio.</p>
<p><strong>RN-21.4.5</strong> Fecha_Anuncio se llena automáticamente al escoger el anuncio con la fecha en que este se hizo. Los precios, la bonificación y los costos se toman del anuncio.</p>
<p><strong>RN-21.4.6</strong> Al registrar la compra, el Saldo toma el mismo valor de los Kilos y va disminuyendo a medida que el productor entrega (RF-21.5).</p>
<p><strong>RN-21.4.7</strong> Si el productor no entrega en la Fecha Entrega, la compra sigue abierta; solo deja de aparecer cuando el saldo llega a cero, es decir, cuando entregó todos los kilos.</p>
<p><strong>RN-21.4.8</strong> Al guardar, el sistema imprime el manifiesto (compromiso de entrega firmado por el productor); «Imprimir Manifiesto» lo reimprime.</p>
<p><strong>RN-21.4.9</strong> La compra a futuro se guarda en la tabla COMPRAS_ANUNCIADAS.</p>
<p><strong>RN-21.4.10</strong> La Fecha Entrega no puede ser anterior a hoy: «La fecha de entrega no puede ser anterior a hoy».</p>
<p><strong>RN-21.4.11</strong> Los Kilos deben ser mayores que 0: «Los kilos anunciados deben ser mayores que 0» (se valida al dar Enter).</p>
<p><strong>RN-21.4.12</strong> Todo lo digitado, incluida la fecha, se puede corregir mientras no se haya guardado.</p>
<p><strong>RN-21.4.13</strong> Finca, Mpio y Vereda son opcionales (como en Access), van en una fila propia y, si la cédula ya tiene compras a futuro, se traen de la última para corregir solo lo que cambió.</p>
<p><strong>RN-21.4.14</strong> La Información Federación se llena al elegir el especial. Si el especial es de un programa y la cédula no está en él: «CAFICULTOR NO PERTENECE A NINGUN PROGRAMA, NO PUEDE ANUNCIAR ESTE TIPO DE CAFE» (se avisa al elegir el especial). Fallecido: «No se le puede anunciar una entrega futura a un caficultor fallecido.»</p></td>
</tr>
<tr class="even">
<td><strong>Tablas afectadas</strong></td>
<td>COMPRAS_ANUNCIADAS, ANUNCIOS (lectura)</td>
</tr>
</tbody>
</table>

**Campos del formulario — RF-21.4**

| **Campo**                                                                           | **Tipo**   | **Origen / regla**                                                                                      |
|-------------------------------------------------------------------------------------|------------|---------------------------------------------------------------------------------------------------------|
| **Cédula (búsqueda)**                                                               | Digitado   | Cédula del productor.                                                                                   |
| **Información Federación: Cédula, Nombres y Apellidos, Programa**                   | Automático | Se completan con la información de la cédula digitada.                                                  |
| **Tipo, Dirección**                                                                 | Automático | Datos del productor.                                                                                    |
| **Agencia**                                                                         | Automático | Agencia del Usuario o la seleccionada por el Administrador en el botón Agencias (RF-05.1). No editable. |
| **Especial**                                                                        | Lista      | Tipo de café.                                                                                           |
| **Anuncio**                                                                         | Lista      | Anuncios del día del especial seleccionado; muestra número y precio.                                    |
| **Fecha_Anuncio**                                                                   | Automático | Fecha en que se hizo el anuncio.                                                                        |
| **Pr Carga Perg S, Pr Alm Sana, Pr Alm Defec, Bonificación, Costos, Pr IncCalidad** | Automático | Tomados del anuncio.                                                                                    |
| **Fecha Entrega**                                                                   | Digitado   | Fecha en que el productor entregará el café.                                                            |
| **Kilos**                                                                           | Digitado   | Kilos comprometidos.                                                                                    |
| **Saldo**                                                                           | Calculado  | Inicia igual a Kilos y disminuye con cada entrega facturada.                                            |

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RF-21.5 | Facturar Compras Anunciadas</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Compras a Futuro</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Factura las entregas de café de un productor que tiene compras anunciadas, descontando los kilos de su saldo comprometido.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-21.5.1</strong> El formulario funciona igual que la compra normal, con las mismas reglas, fórmulas y operaciones (RF-13 a RF-18).</p>
<p><strong>RN-21.5.2</strong> Al digitar la cédula se abre la misma ventana emergente descrita en RF-21.2, con todos los anuncios que tiene esa persona.</p>
<p><strong>RN-21.5.3</strong> El usuario digita en Estado entrega los kilos que entrega, sin superar el saldo de la compra anunciada; el saldo se descuenta con ese valor.</p>
<p><strong>RN-21.5.4</strong> Cuando el productor cumple con el anuncio y el saldo llega a cero, ese anuncio desaparece y no vuelve a aparecer.</p>
<p><strong>RN-21.5.5</strong> Si el usuario sale sin generar la factura, la compra no se guarda en ninguna tabla y el saldo sigue igual. Antes de salir, el sistema pregunta si está seguro, advirtiendo que la información se borrará y no se podrá recuperar.</p>
<p><strong>RN-21.5.6</strong> Una vez generada la factura, la compra se guarda, el saldo disminuye y no se puede deshacer desde esta pantalla.</p>
<p><strong>RN-21.5.7</strong> La compra se guarda en la tabla COMPRAS.</p>
<p><strong>RN-21.5.8</strong> Al aceptar la ventana, Kilos Netos queda igual a Esta Entrega; con Kilos Brutos el Destare se calcula solo. Si Kilos Brutos es menor que Esta Entrega, Netos = Brutos y Destare 0 (entrega parcial).</p>
<p><strong>RN-21.5.9</strong> La compra toma los precios del anuncio de la compra anunciada.</p>
<p><strong>RN-21.5.10</strong> No se pueden facturar más kilos que el saldo de la compra anunciada.</p></td>
</tr>
<tr class="even">
<td><strong>Tablas afectadas</strong></td>
<td>COMPRAS, COMPRAS_ANUNCIADAS (saldo)</td>
</tr>
</tbody>
</table>

**Campos del formulario — RF-21.5**

| **Campo**                                                                                   | **Tipo**             | **Origen / regla**                                                                                      |
|---------------------------------------------------------------------------------------------|----------------------|---------------------------------------------------------------------------------------------------------|
| **Agencia**                                                                                 | Automático           | Agencia del Usuario o la seleccionada por el Administrador en el botón Agencias (RF-05.1). No editable. |
| **Fondo**                                                                                   | Lista                | RP / LF.                                                                                                |
| **Fecha, Anuncio, Fecha Anuncio, Factura, Cod Prod, Pr Carga Pergamino PC, Precio Pasilla** | Automático           | Igual que café seco (RF-13); el anuncio corresponde al elegido en la ventana emergente.                 |
| **Cédula**                                                                                  | Digitado             | Al digitarla se abre la ventana con los anuncios de la persona.                                         |
| **Tipo, Dirección, Cel**                                                                    | Automático           | Datos del productor.                                                                                    |
| **Especial, Pr Sustentación, Bonificación, Costos**                                         | Automático           | Igual que café seco (RF-14).                                                                            |
| **Peso Tot Alm, Porc Merma %, Peso Tot Pasilla, % Kg Pasilla, Peso Alm Sana, Factor**       | Según café seco      | Mismas reglas y fórmulas de RF-14.                                                                      |
| **Sacos, Kilos Brutos, Destare, Kilos Netos, Castigo**                                      | Según café seco      | Mismas reglas y fórmulas de RF-14.                                                                      |
| **Vr. Kilo, Vr. Bruto**                                                                     | Calculado            | Ver RF-14.                                                                                              |
| **Neto a Pagar, Retefuente, Otros Dscts, Aporte Socio**                                     | Calculado / Digitado | Ver RF-15 y RF-16.                                                                                      |

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RF-21.6 | Generar Informe Anuncios a Futuro</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Compras a Futuro</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Genera el reporte detallado y el resumido de un anuncio en un rango de fechas.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-21.6.1</strong> La pantalla solicita el número de Anuncio, Desde Fecha y Hasta Fecha.</p>
<p><strong>RN-21.6.2</strong> Al presionar Aceptar, el sistema genera los dos reportes de ese anuncio entre las fechas indicadas: el detallado y el resumido.</p>
<p><strong>RN-21.6.3</strong> El encabezado de ambos muestra "COMPRAS A FUTURO — ANUNCIO", Cooperativa de Caficultores de Occidente de Nariño Ltda., NIT 891.200.986-8, Agencia y Fecha.</p>
<p><strong>RN-21.6.4</strong> El reporte detallado muestra cada factura, agrupada por tipo de café (Cod_Prod), con subtotal "Suma" por tipo y "Suma total" al final.</p>
<p><strong>RN-21.6.5</strong> El reporte resumido muestra solo los totales del anuncio.</p>
<p><strong>RN-21.6.6</strong> Al pie: firmas de Fiel, Contabilidad, Operaciones y Revisoría Fiscal.</p>
<p><strong>RN-21.6.7</strong> Los reportes se generan a partir de las tablas existentes y no guardan información.</p></td>
</tr>
<tr class="even">
<td><strong>Tablas afectadas</strong></td>
<td>COMPRAS, ANUNCIOS (lectura)</td>
</tr>
</tbody>
</table>

**Columnas del reporte detallado — RF-21.6**

| **Campo**            | **Tipo** | **Origen / regla** |
|----------------------|----------|--------------------|
| **Factura**          | Columna  |                    |
| **Cédula**           | Columna  |                    |
| **Fecha**            | Columna  |                    |
| **Fondo**            | Columna  |                    |
| **Nombre**           | Columna  |                    |
| **Apellidos**        | Columna  |                    |
| **KV**               | Columna  | Kilos verdes.      |
| **KN**               | Columna  | Kilos netos.       |
| **Factor**           | Columna  |                    |
| **Vr Kilo**          | Columna  |                    |
| **Vr Bruto**         | Columna  |                    |
| **Aporte Socio**     | Columna  |                    |
| **Dcto Coop**        | Columna  |                    |
| **Dcto Fro**         | Columna  |                    |
| **Rete Fte**         | Columna  |                    |
| **Otros Descuentos** | Columna  |                    |
| **Neto a Pagar**     | Columna  |                    |
| **FP**               | Columna  | Forma de pago.     |

**Columnas del reporte resumido — RF-21.6**

| **Campo**             | **Tipo** | **Origen / regla**   |
|-----------------------|----------|----------------------|
| **KV**                | Columna  | Total kilos verdes.  |
| **KN**                | Columna  | Total kilos netos.   |
| **Percent Ponderado** | Columna  |                      |
| **Vr Bruto**          | Columna  |                      |
| **Aporte Socio**      | Columna  |                      |
| **Dcto Coop**         | Columna  |                      |
| **Dcto Fro**          | Columna  |                      |
| **Retefuente**        | Columna  |                      |
| **Neto a Pagar**      | Columna  |                      |
| **Suma Total**        | Columna  | Totales del anuncio. |

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RF-21.7 | Generar Informe Saldo Anuncios</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Compras a Futuro</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Genera un reporte de las personas que pertenecen a un anuncio y lo que les falta por entregar para cumplirlo.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-21.7.1</strong> Al entrar se muestra una ventana con el mensaje "Digite el número de anuncio a imprimir" y el espacio para digitarlo.</p>
<p><strong>RN-21.7.2</strong> Al digitarlo, el sistema muestra el reporte "COMPRAS A FUTURO" con las personas que pertenecen a ese anuncio, los kilos anunciados, los entregados y el saldo que les falta.</p>
<p><strong>RN-21.7.3</strong> El encabezado muestra "COMPRAS A FUTURO", Cooperativa de Caficultores de Occidente de Nariño Ltda., NIT 891.200.986-8 y Agencia.</p>
<p><strong>RN-21.7.4</strong> Los registros se agrupan por anuncio, con subtotal "Sum" y "Suma total" de K Anun, K Entr y Saldo Kg.</p>
<p><strong>RN-21.7.5</strong> Al pie: firmas de Fiel, Contabilidad, Operaciones y Revisoría Fiscal.</p>
<p><strong>RN-21.7.6</strong> El reporte se genera a partir de las tablas existentes y no guarda información.</p></td>
</tr>
<tr class="even">
<td><strong>Tablas afectadas</strong></td>
<td>COMPRAS_ANUNCIADAS (lectura)</td>
</tr>
</tbody>
</table>

**Columnas del reporte — RF-21.7**

| **Campo**       | **Tipo** | **Origen / regla**             |
|-----------------|----------|--------------------------------|
| **Fecha**       | Columna  |                                |
| **Cédula**      | Columna  |                                |
| **Nombre**      | Columna  |                                |
| **Apellidos**   | Columna  |                                |
| **K Anun**      | Columna  | Kilos anunciados.              |
| **K Entr**      | Columna  | Kilos entregados.              |
| **Saldo Kg**    | Columna  | Kilos que faltan por entregar. |
| **Pr Alm Sana** | Columna  |                                |
| **Bonif**       | Columna  |                                |
| **Esp**         | Columna  | Tipo de café.                  |
| **F Entrega**   | Columna  | Fecha de entrega.              |

**Fórmulas — RF-21.7**

| **Concepto** | **Fórmula**     | **Ejemplo numérico** |
|--------------|-----------------|----------------------|
| **Saldo Kg** | K Anun − K Entr | —                    |

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RF-22 | Inventarios</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Compras</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Presenta el submenú de Inventarios: Registrar Salidas, Reporte Inventario por Especial, Reporte Inventario por Código, Ingresar Conductores, Reimprimir Remisión y Volver.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-22.1</strong> Cada compra válida entra al inventario de la agencia con sus kilos netos, sacos, kilos brutos y valor; sale con la remisión (RF-22.1).</p>
<p><strong>RN-22.2</strong> El saldo y el valor de inventario por código de producto se calculan con todas las entradas y salidas históricas (no solo las del año), para que el café comprado en diciembre y no despachado siga disponible en enero (ver RF-32).</p></td>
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
<td colspan="2"><strong>RF-22.1 | Registrar Salidas (remisión con remesa)</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Inventarios</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Registra la salida de café de la bodega (remisión) y genera su remesa con los cuatro archivos.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-22.1.1</strong> Campos: Fecha, Destino, Cédula Conductor (opcional; si no existe ofrece Ingresar Conductor), Placa, Fondo y Tipo de café.</p>
<p><strong>RN-22.1.2</strong> Después de elegir el Fondo, el usuario elige el Tipo de café; solo entonces aparece la lista de facturas de ese tipo con saldo, ordenadas por fecha y factura. Al cambiar el tipo se recarga la lista y se limpia lo marcado.</p>
<p><strong>RN-22.1.3</strong> Cada factura marcada sale completa (RN-11.2) y abajo se ve el «Total marcado» de kilos netos, sacos y kilos brutos.</p>
<p><strong>RN-22.1.4</strong> Todas las facturas de la remisión deben ser del mismo fondo.</p>
<p><strong>RN-22.1.5</strong> Guardar Remisión imprime la remisión, genera la remesa con el mismo número (RF-11) y muestra los cuatro archivos (RF-12). No se puede guardar sin marcar facturas.</p>
<p><strong>RN-22.1.6</strong> Valor de la salida = kilos que salen × valor promedio del renglón inmediatamente anterior del mismo código de producto (saldo en pesos ÷ saldo en kilos, con toda la historia). Se usa el promedio exacto y se redondea solo el resultado al peso. Ej.: TA0970, código RP de NESPRESSO - FTUSA: 7 × 18.792,03 = 131.544.</p></td>
</tr>
<tr class="even">
<td><strong>Tablas afectadas</strong></td>
<td>INVENTARIO, REMISIONES, REMESAS, COMPRAS, EMPAQUES</td>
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
<td colspan="2"><strong>RF-22.2 | Reimprimir Remisión, Anular Remisión y Desmarcar Remesa</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Inventarios</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador, Usuario (Anular Remisión: Administrador o permiso ANULAR_REMISION; Desmarcar Remesa: solo Administrador)</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Busca una remisión por número, la reimprime, vuelve a bajar los cuatro archivos de su remesa y permite anularla. También permite desmarcar remesas viejas que no tienen remisión.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-22.2.1</strong> Se busca por número (ej.: TA0969); si no existe: «No existe una remisión con ese número».</p>
<p><strong>RN-22.2.2</strong> Anular Remisión pide confirmación con el foco en «No». Al anular: la remisión queda ANULADA (no se borra), se devuelve el saldo de inventario, se reversa la salida de empaques, sus facturas vuelven a estar disponibles y salen de la remesa. Queda en el Historial con quién y cuándo.</p>
<p><strong>RN-22.2.3</strong> Una remisión anulada no se puede anular otra vez: «La remisión … ya está anulada».</p>
<p><strong>RN-22.2.4</strong> Desmarcar Remesa (solo Administrador) busca por número de remesa y solo aplica a remesas sin remisión: devuelve sus compras a pendientes, reversa los empaques y queda en el Historial. Si la remesa tiene remisión, avisa que se deshace con Anular Remisión.</p></td>
</tr>
<tr class="even">
<td><strong>Tablas afectadas</strong></td>
<td>REMISIONES, REMESAS, INVENTARIO, COMPRAS, EMPAQUES, HISTORIAL_CAMBIOS</td>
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
<td colspan="2"><strong>RF-22.3 | Reporte Inventario por Especial y por Código</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Inventarios</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Media</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Genera en PDF el movimiento del inventario (entradas, salidas y saldo) de un especial o de un código de producto.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-22.3.1</strong> Se elige el Especial o el Código de producto.</p>
<p><strong>RN-22.3.2</strong> Sin movimientos: «No hay movimientos de ese producto en &lt;año&gt;».</p>
<p><strong>RN-22.3.3</strong> A partir de enero arranca con una fila «Saldo inicial — viene de &lt;año anterior&gt;» calculada, sin copiar datos (ver RF-32).</p></td>
</tr>
<tr class="even">
<td><strong>Tablas afectadas</strong></td>
<td>INVENTARIO (lectura)</td>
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
<td colspan="2"><strong>RF-22.4 | Ingresar Conductores</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Inventarios</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Media</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Registra o actualiza los conductores que transportan las remisiones.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-22.4.1</strong> Campos: Cédula (lista con búsqueda), Fecha, Nombre, Apellidos, Agencia, Dirección, Empresa de transporte y Vehículo (placa). Los textos quedan en mayúsculas.</p>
<p><strong>RN-22.4.2</strong> Una cédula que ya existe como tercero: «Ya existe un caficultor/conductor con esa cedula».</p>
<p><strong>RN-22.4.3</strong> Al guardar y aceptar el mensaje, la pantalla se cierra y vuelve al menú.</p></td>
</tr>
<tr class="even">
<td><strong>Tablas afectadas</strong></td>
<td>TERCEROS</td>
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
<td colspan="2"><strong>RF-23 | Anular Documento</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Compras</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador, Usuario con el permiso Anular Documento</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Permite al Administrador anular una compra registrada.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-23.1</strong> Solo el Administrador puede anular; un Usuario puede hacerlo si el Administrador le concede el permiso Anular Documento (RF-02).</p>
<p><strong>RN-23.2</strong> La pantalla muestra, una por una, todas las compras realizadas, con un buscador para filtrar por número de factura.</p>
<p><strong>RN-23.3</strong> Cada compra tiene un botón "Anular documento". Al presionarlo, el sistema pregunta "¿Está seguro de querer anular este documento?" con las opciones Aceptar y Cancelar.</p>
<p><strong>RN-23.4</strong> Al aceptar, en la tabla COMPRAS el registro no se borra: sus valores quedan en cero y su estado cambia a "Anulado".</p>
<p><strong>RN-23.5</strong> En las tablas CAJA, INVENTARIO y SUMINISTROS el registro de la compra se elimina.</p>
<p><strong>RN-23.6</strong> Si la compra pertenecía a un anuncio con cupo o a una compra anunciada, los kilos se devuelven al saldo del anuncio.</p>
<p><strong>RN-23.7</strong> La anulación queda en el Historial (RF-31).</p>
<p><strong>RN-23.8</strong> No se puede anular una compra que ya salió en una remisión o que está en una remesa (primero se anula la remisión), ni una compra ya exportada en el sistema anterior: «IMPOSIBLE ANULAR: ES UNA COMPRA CERRADA EN EL SISTEMA ANTERIOR.»</p>
<p><strong>RN-23.9</strong> La confirmación «¿Está seguro de querer anular este documento?» abre con el foco en Cancelar.</p></td>
</tr>
<tr class="even">
<td><strong>Tablas afectadas</strong></td>
<td>COMPRAS (anulación), CAJA, INVENTARIO, SUMINISTROS (eliminación), ANUNCIOS / COMPRAS_ANUNCIADAS (saldo)</td>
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
<td colspan="2"><strong>RF-24 | Generar Reporte Anuncio</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Compras</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Genera, como en Access, el RESUMEN ANUNCIO y el ANUNCIO detallado de las compras hechas con un anuncio o con los anuncios de un rango de fechas.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-24.1</strong> Filtros: Anuncio (número, opcional) y Desde/Hasta. Con anuncio, trae las compras de ese anuncio (de cualquier fecha si no se ponen fechas); sin anuncio, trae todos los anuncios del rango, cada uno por separado.</p>
<p><strong>RN-24.2</strong> Tipo: Resumen, Detallado o Ambos. Cada uno es un PDF aparte con su propio botón Imprimir.</p>
<p><strong>RN-24.3</strong> Cada anuncio va en su propia hoja, horizontal: encabezado con cooperativa, NIT, «ANUNCIO &lt;número&gt; &lt;especial&gt;», agencia y fecha del anuncio.</p>
<p><strong>RN-24.4</strong> Resumen: una fila por código de producto (KV, KN, Factor Ponderado, Vr Bruto, Aporte Socio, Dcto Coop, Dcto Fro, Retefuente, Neto a Pagar) y SUMA TOTAL. Factor Ponderado = Σ(KN × Factor) ÷ Σ KN.</p>
<p><strong>RN-24.5</strong> Detallado: por código de producto, una fila por compra (Factura, Cédula, Fecha, Fondo, Nombre, Apellidos, KV, KN, Factor, Vr Kilo, Vr Bruto, Aporte Socio, Dcto Coop, Dcto Fro, Retefuente, Otros Dctos, Neto a Pagar, FP), con suma por código (y número de compras) y suma total. FP es el estado de la compra (VALIDA o ANULADA).</p>
<p><strong>RN-24.6</strong> Al pie: «Fiel:» con su línea de firma y las firmas CONTABILIDAD, OPERACIONES y REVISORÍA FISCAL.</p>
<p><strong>RN-24.7</strong> Solo los anuncios de la agencia del usuario (o la de trabajo del Administrador). Fechas al revés: «Indique Desde Fecha y Hasta Fecha (Desde no puede ser posterior a Hasta)». Sin compras: «No hay compras para esas fechas» / «No hay compras con el anuncio …».</p>
<p><strong>RN-24.8</strong> Es de solo lectura.</p></td>
</tr>
<tr class="even">
<td><strong>Tablas afectadas</strong></td>
<td>COMPRAS, ANUNCIOS (lectura)</td>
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
<td colspan="2"><strong>RF-25 | Consulta compras por fecha</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Compras</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Genera el reporte "Compras por fecha" con las compras realizadas entre dos fechas.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-25.1</strong> Los campos Desde Fecha y Hasta Fecha se eligen con un calendario.</p>
<p><strong>RN-25.2</strong> El reporte corresponde a la agencia del Usuario o, para el Administrador, a la seleccionada en el botón Agencias (RF-05.1).</p>
<p><strong>RN-25.3</strong> El reporte agrupa las compras por agencia y muestra fecha de generación y número de página.</p>
<p><strong>RN-25.4</strong> El reporte es solo informativo y no guarda información.</p>
<p><strong>RN-25.5</strong> Además del PDF, el botón «Excel» descarga el reporte en .xlsx con las mismas columnas, agrupación por agencia y totales.</p>
<p><strong>RN-25.6</strong> Mientras se arma el PDF se muestra «Generando PDF…» y la pantalla no se congela.</p></td>
</tr>
<tr class="even">
<td><strong>Tablas afectadas</strong></td>
<td>COMPRAS (lectura)</td>
</tr>
</tbody>
</table>

**Columnas del reporte — RF-25**

| **Campo**         | **Tipo** | **Origen / regla**     |
|-------------------|----------|------------------------|
| **Anun**          | Columna  | Número de anuncio.     |
| **Fecha Compra**  | Columna  |                        |
| **Fdo**           | Columna  | RP / LF.               |
| **Factura**       | Columna  | Prefijo y número.      |
| **Cédula**        | Columna  | Vendedor.              |
| **KN**            | Columna  | Kilos netos.           |
| **Porc**          | Columna  | Factor de la compra.   |
| **VR Kilo**       | Columna  |                        |
| **Vr Inventario** | Columna  |                        |
| **Ap Socio**      | Columna  | Aporte asociado.       |
| **Dto Coop**      | Columna  | Descuento cooperativo. |
| **Dto Fro**       | Columna  | Descuento financiero.  |
| **Retefuente**    | Columna  |                        |
| **Ot Dsctos**     | Columna  |                        |
| **Neto a Pag**    | Columna  |                        |
| **Especial**      | Columna  | Tipo de café.          |

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RF-26 | Consultar Compras</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Compras</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Muestra en un formulario de solo lectura todos los datos de cada compra realizada en la agencia.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-26.1</strong> El usuario recorre las compras con flechas de navegación (anterior / siguiente).</p>
<p><strong>RN-26.2</strong> Tiene un buscador por número de factura que muestra directamente esa compra.</p>
<p><strong>RN-26.3</strong> Se muestran las compras de la agencia del Usuario o, para el Administrador, de la seleccionada en el botón Agencias (RF-05.1).</p>
<p><strong>RN-26.4</strong> Ningún campo es editable.</p>
<p><strong>RN-26.5</strong> El campo ESTADO indica si la compra es VÁLIDA o ANULADA (RF-23).</p>
<p><strong>RN-26.6</strong> El botón <strong>Reimprimir Dcto Equiv</strong> reimprime el documento equivalente (factura) de la compra mostrada.</p>
<p><strong>RN-26.7</strong> Los valores se muestran con el formato de la sección 1.4 (plata sin decimales, fechas dd/mm/aaaa).</p></td>
</tr>
<tr class="even">
<td><strong>Tablas afectadas</strong></td>
<td>COMPRAS (lectura)</td>
</tr>
</tbody>
</table>

**Campos mostrados (solo lectura) — RF-26**

| **Campo**                                                                             | **Tipo** | **Origen / regla**        |
|---------------------------------------------------------------------------------------|----------|---------------------------|
| **Agencia, Fecha de Compra, Anuncio, Fecha de Anuncio, Remisión**                     | Lectura  |                           |
| **Fondo, Factura, Pr Base Carga Pergamino Seco, Cód Prod**                            | Lectura  |                           |
| **Cédula, Nombre, Apellido, Tipo, Dirección, Cel**                                    | Lectura  | Datos del vendedor.       |
| **Especial, Pr Alm Sana, Pr Alm Defec, Bonificación, Costos**                         | Lectura  |                           |
| **Peso Tot Alm, Porc Merma %, Peso Tot Pasilla, % Kg Pasilla, Peso Alm Sana, Factor** | Lectura  |                           |
| **Sacos, Kilos Brutos, Kilos Verdes, Destare, Kilos Netos, Castigo**                  | Lectura  |                           |
| **Descuento Fro, ESTADO**                                                             | Lectura  | ESTADO: VÁLIDA / ANULADA. |
| **Efectivo, Cheque, Núm Cheque, Transferencia, Datáfono, Tot F de Pago**              | Lectura  | Formas de pago.           |
| **Vr Kilo, Vr Bruto, Neto a Pagar**                                                   | Lectura  | Liquidación.              |
| **Aporte Socio, Dto Coop, Retefuente, Otros Dscts**                                   | Lectura  | Descuentos.               |

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RF-27 | Menú de Suministros</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Menú principal</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Presenta las opciones: Registrar Suministro Efectivo, Informe Caja, Relación Cheques, Rel Cheques Especial, Rel Formas de Pago, Suministro Empaques, Préstamo Empaques, Informe Empaques, Ingresar Suministros, Cheques Girados, Informe Suministros RP, Informe Suministros LF y Caja Menor.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-27.1</strong> SUMINISTROS es la tabla donde llega toda la información de las cuentas corrientes de los puntos de compra.</p>
<p><strong>RN-27.2</strong> En todas las pantallas el campo Agencia muestra la agencia del Usuario o, para el Administrador, la seleccionada en el botón Agencias (RF-05.1), sin poder editarlo.</p>
<p><strong>RN-27.3</strong> Los saldos de caja, cuenta corriente y caja menor pueden quedar negativos: el sistema no bloquea el registro y sigue operando normalmente.</p>
<p><strong>RN-27.4</strong> Los Id de transacción se generan según la tabla de la sección 2.1.</p>
<p><strong>RN-27.5</strong> El menú muestra todas las opciones y el botón «Volver al Panel de Control Principal» sin scroll.</p>
<p><strong>RN-27.6</strong> Los textos (Detalle, nombres) quedan en mayúsculas y los valores muestran puntos de miles al digitar.</p></td>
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
<td colspan="2"><strong>RF-27.1 | Registrar Suministro Efectivo</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Suministros</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Registra el paso de recursos de la cuenta corriente a la caja del punto de compra.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-27.1.1</strong> La Transacción se genera automáticamente: PREFIJO + 1 + consecutivo para LF y PREFIJO + 2 + consecutivo para RP, según el fondo elegido.</p>
<p><strong>RN-27.1.2</strong> Para registrar el suministro debe haber recursos en la cuenta corriente; si el valor supera el saldo, el sistema no bloquea y el saldo queda negativo.</p>
<p><strong>RN-27.1.3</strong> La cédula solo acepta números. El detalle acepta letras y números.</p>
<p><strong>RN-27.1.4</strong> El campo Cheque recibe los últimos 4 dígitos del cheque para efectos de conciliación.</p>
<p><strong>RN-27.1.5</strong> Al guardar, el movimiento se registra en dos partes: como entrada en CAJA y como salida (Gastos o Comp) en SUMINISTROS.</p>
<p><strong>RN-27.1.6</strong> Al guardar y aceptar el mensaje con Enter, la pantalla se cierra y vuelve al menú de Suministros.</p></td>
</tr>
<tr class="even">
<td><strong>Tablas afectadas</strong></td>
<td>CAJA, SUMINISTROS</td>
</tr>
</tbody>
</table>

**Campos del formulario — RF-27.1**

| **Campo**          | **Tipo**            | **Origen / regla**                                                                                      |
|--------------------|---------------------|---------------------------------------------------------------------------------------------------------|
| **Transacción**    | Automático          | PREFIJO + 1 (LF) / 2 (RP) + consecutivo.                                                                |
| **Agencia**        | Automático          | Agencia del Usuario o la seleccionada por el Administrador en el botón Agencias (RF-05.1). No editable. |
| **Cédula**         | Digitado (numérico) |                                                                                                         |
| **Fondo**          | Lista               | LF / RP.                                                                                                |
| **Fecha**          | Automático          | Fecha del día.                                                                                          |
| **Detalle**        | Digitado            | Texto libre.                                                                                            |
| **Vr. Suministro** | Digitado (numérico) |                                                                                                         |
| **Forma de Pago**  | Lista               | Cheque / Efectivo.                                                                                      |
| **Cheque**         | Digitado            | Últimos 4 dígitos del cheque.                                                                           |

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RF-27.2 | Informe Caja</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Suministros</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Genera el reporte "Movimiento Caja" de la agencia y el fondo seleccionados.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-27.2.1</strong> Al abrir, el usuario elige el fondo; la agencia es la actual (ver RF-05.1).</p>
<p><strong>RN-27.2.2</strong> El usuario confirma con Aceptar o sale con Cancelar.</p>
<p><strong>RN-27.2.3</strong> El reporte lista las entradas (suministros de efectivo) y salidas (compras pagadas en efectivo) con su saldo acumulado.</p>
<p><strong>RN-27.2.4</strong> Es solo informativo.</p></td>
</tr>
<tr class="even">
<td><strong>Tablas afectadas</strong></td>
<td>CAJA (lectura)</td>
</tr>
</tbody>
</table>

**Columnas del reporte — RF-27.2**

| **Campo**    | **Tipo** | **Origen / regla**                     |
|--------------|----------|----------------------------------------|
| **Trans**    | Columna  | Id de transacción o número de factura. |
| **Fd**       | Columna  | Fondo.                                 |
| **Fecha**    | Columna  |                                        |
| **Detalle**  | Columna  |                                        |
| **Entradas** | Columna  |                                        |
| **Salidas**  | Columna  |                                        |
| **Saldo**    | Columna  | Saldo anterior + Entradas − Salidas.   |

**Fórmulas — RF-27.2**

| **Concepto** | **Fórmula**                         | **Ejemplo numérico**              |
|--------------|-------------------------------------|-----------------------------------|
| **Saldo**    | Saldo anterior + Entradas − Salidas | 97.000.000 − 587.824 = 96.412.176 |

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RF-27.3 | Relación Cheques</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Suministros</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Genera la relación de los cheques nuevos, aún no relacionados.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-27.3.1</strong> El reporte solo muestra los cheques que no han aparecido en una relación anterior.</p>
<p><strong>RN-27.3.2</strong> Una vez generado, esos cheques quedan marcados como relacionados: si el usuario sale y vuelve a entrar, el reporte aparece vacío hasta que haya cheques nuevos.</p>
<p><strong>RN-27.3.3</strong> Para volver a ver cheques ya relacionados se usa Rel Cheques Especial (RF-27.4).</p>
<p><strong>RN-27.3.4</strong> El encabezado muestra "Cooperativa de Caficultores de Occidente de Nariño Ltda. NIT 891.200.986-8 — Relación Cheques" y agrupa por agencia.</p>
<p><strong>RN-27.3.5</strong> Además del PDF, se puede exportar a Excel (.xlsx) y a Word (.docx) con las mismas columnas y totales.</p></td>
</tr>
<tr class="even">
<td><strong>Tablas afectadas</strong></td>
<td>SUMINISTROS, COMPRAS (lectura y marca de relacionado)</td>
</tr>
</tbody>
</table>

**Columnas del reporte — RF-27.3**

| **Campo**     | **Tipo** | **Origen / regla**                |
|---------------|----------|-----------------------------------|
| **Fecha**     | Columna  |                                   |
| **Cédula**    | Columna  |                                   |
| **Nombre**    | Columna  |                                   |
| **Apellidos** | Columna  |                                   |
| **Cheque**    | Columna  | Número del cheque.                |
| **Por Sum**   | Columna  | Valor del cheque por suministros. |
| **Por Comp**  | Columna  | Valor del cheque por compras.     |

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RF-27.4 | Rel Cheques Especial</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Suministros</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Genera la relación de cheques de un rango de fechas, incluidos los ya relacionados.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-27.4.1</strong> El usuario digita Desde Fecha y Hasta Fecha y presiona Aceptar.</p>
<p><strong>RN-27.4.2</strong> El reporte muestra todos los cheques del rango, hayan sido relacionados o no, con el mismo formato de Relación Cheques.</p>
<p><strong>RN-27.4.3</strong> Es solo informativo.</p>
<p><strong>RN-27.4.4</strong> Además del PDF, se puede exportar a Excel (.xlsx) y a Word (.docx) con las mismas columnas y totales.</p></td>
</tr>
<tr class="even">
<td><strong>Tablas afectadas</strong></td>
<td>SUMINISTROS, COMPRAS (lectura)</td>
</tr>
</tbody>
</table>

**Columnas del reporte — RF-27.4**

| **Campo**     | **Tipo** | **Origen / regla**                |
|---------------|----------|-----------------------------------|
| **Fecha**     | Columna  |                                   |
| **Cédula**    | Columna  |                                   |
| **Nombre**    | Columna  |                                   |
| **Apellidos** | Columna  |                                   |
| **Cheque**    | Columna  | Número del cheque.                |
| **Por Sum**   | Columna  | Valor del cheque por suministros. |
| **Por Comp**  | Columna  | Valor del cheque por compras.     |

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RF-27.5 | Rel Formas de Pago</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Suministros</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Genera el "Reporte por Forma de Pago" de un rango de fechas.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-27.5.1</strong> El usuario elige Desde Fecha, Hasta Fecha y la Forma de Pago en una lista con las opciones EFECTIVO, TRANSFERENCIA, CHEQUE, DATÁFONO y * (todas).</p>
<p><strong>RN-27.5.2</strong> El reporte muestra el Punto de Compra en el encabezado.</p>
<p><strong>RN-27.5.3</strong> Es netamente informativo.</p></td>
</tr>
<tr class="even">
<td><strong>Tablas afectadas</strong></td>
<td>CAJA, SUMINISTROS, COMPRAS (lectura)</td>
</tr>
</tbody>
</table>

**Columnas del reporte — RF-27.5**

| **Campo**         | **Tipo** | **Origen / regla**   |
|-------------------|----------|----------------------|
| **Transacción**   | Columna  |                      |
| **Fdo**           | Columna  | Fondo.               |
| **Fecha**         | Columna  |                      |
| **Cédula**        | Columna  |                      |
| **Detalle**       | Columna  | Nombre del vendedor. |
| **Entradas**      | Columna  |                      |
| **Salidas**       | Columna  |                      |
| **Forma de Pago** | Columna  |                      |

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RF-27.6 | Suministro Empaques</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Suministros</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Registra los empaques que Operaciones suministra a cada fiel de compra.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-27.6.1</strong> Al seleccionar el Tipo se genera el Id: PREFIJO + 5 + SUM + consecutivo para USADO (ej.: BU5SUM001) y PREFIJO + 6 + SUM + consecutivo para NUEVO (ej.: BU6SUM001).</p>
<p><strong>RN-27.6.2</strong> El código SUM identifica los suministros; el préstamo de empaques usa el código PRE, así que los números nunca se repiten. Cada tipo lleva su propio consecutivo.</p>
<p><strong>RN-27.6.3</strong> La cédula del fiel debe existir en la tabla TERCEROS; si no existe, el sistema muestra un error y no guarda.</p>
<p><strong>RN-27.6.4</strong> Entradas es el número de empaques suministrados.</p>
<p><strong>RN-27.6.5</strong> Se guarda en la tabla EMPAQUES.</p>
<p><strong>RN-27.6.6</strong> Al guardar y aceptar el mensaje con Enter, la pantalla se cierra y vuelve al menú de Suministros.</p></td>
</tr>
<tr class="even">
<td><strong>Tablas afectadas</strong></td>
<td>EMPAQUES; TERCEROS (lectura)</td>
</tr>
</tbody>
</table>

**Campos del formulario — RF-27.6**

| **Campo**          | **Tipo**            | **Origen / regla**                                   |
|--------------------|---------------------|------------------------------------------------------|
| **Id Transacción** | Automático          | PREFIJO + 5 (usado) / 6 (nuevo) + SUM + consecutivo. |
| **Agencia**        | Automático          |                                                      |
| **Tipo**           | Lista               | NUEVO / USADO.                                       |
| **Cédula**         | Digitado            | Cédula del fiel; debe existir.                       |
| **Fecha**          | Automático          | Fecha del día.                                       |
| **Detalle**        | Digitado            |                                                      |
| **Entradas**       | Digitado (numérico) | Cantidad de empaques suministrados.                  |

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RF-27.7 | Préstamo Empaques</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Suministros</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Registra los empaques que el punto de compra presta a los caficultores.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-27.7.1</strong> Al seleccionar el Tipo Empaque se genera el Préstamo No.: PREFIJO + 5 + PRE + consecutivo para USADO (ej.: BU5PRE001) y PREFIJO + 6 + PRE + consecutivo para NUEVO (ej.: BU6PRE001).</p>
<p><strong>RN-27.7.2</strong> El código PRE identifica los préstamos; el suministro de empaques usa el código SUM, así que los números nunca se repiten. Cada tipo lleva su propio consecutivo.</p>
<p><strong>RN-27.7.3</strong> La cédula del caficultor debe existir en TERCEROS; si no existe, el sistema no guarda.</p>
<p><strong>RN-27.7.4</strong> Salidas es la cantidad de empaques prestados.</p>
<p><strong>RN-27.7.5</strong> Se guarda en la tabla EMPAQUES.</p></td>
</tr>
<tr class="even">
<td><strong>Tablas afectadas</strong></td>
<td>EMPAQUES; TERCEROS (lectura)</td>
</tr>
</tbody>
</table>

**Campos del formulario — RF-27.7**

| **Campo**        | **Tipo**            | **Origen / regla**                                   |
|------------------|---------------------|------------------------------------------------------|
| **Préstamo No.** | Automático          | PREFIJO + 5 (usado) / 6 (nuevo) + PRE + consecutivo. |
| **Agencia**      | Automático          |                                                      |
| **Cédula**       | Digitado            | Cédula del caficultor; debe existir.                 |
| **Tipo Empaque** | Lista               | NUEVO / USADO.                                       |
| **Fecha**        | Automático          | Fecha del día.                                       |
| **Detalle**      | Digitado            |                                                      |
| **Salidas**      | Digitado (numérico) | Cantidad de empaques prestados.                      |

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RF-27.8 | Informe Empaques</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Suministros</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Genera el reporte de movimiento de empaques por tipo ("Empaque USADO" o "Empaque NUEVO").</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-27.8.1</strong> Al entrar aparece una ventana "Digite el tipo de empaque" con la lista USADO / NUEVO.</p>
<p><strong>RN-27.8.2</strong> Al presionar Aceptar se genera el reporte del tipo elegido con su saldo acumulado.</p>
<p><strong>RN-27.8.3</strong> Las entradas corresponden a los suministros de empaques (RF-27.6); las salidas, a los préstamos (RF-27.7) y a las remisiones (RF-11), estas últimas con el detalle "Remisión".</p>
<p><strong>RN-27.8.4</strong> Es solo informativo.</p></td>
</tr>
<tr class="even">
<td><strong>Tablas afectadas</strong></td>
<td>EMPAQUES (lectura)</td>
</tr>
</tbody>
</table>

**Columnas del reporte — RF-27.8**

| **Campo**    | **Tipo** | **Origen / regla**                      |
|--------------|----------|-----------------------------------------|
| **Transac**  | Columna  | Id de transacción o número de remisión. |
| **Fecha**    | Columna  |                                         |
| **Detalle**  | Columna  |                                         |
| **Entradas** | Columna  |                                         |
| **Salidas**  | Columna  |                                         |
| **Saldo**    | Columna  | Saldo anterior + Entradas − Salidas.    |

**Fórmulas — RF-27.8**

| **Concepto** | **Fórmula**                         | **Ejemplo numérico** |
|--------------|-------------------------------------|----------------------|
| **Saldo**    | Saldo anterior + Entradas − Salidas | 555 − 36 = 519       |

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RF-27.9 | Ingresar Suministros</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Suministros</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Registra los recursos que Tesorería gira a la cuenta corriente de cada punto de compra.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-27.9.1</strong> El Id Transacción se genera automáticamente: PREFIJO + 3 + SUM + consecutivo para RP (ej.: BU3SUM001) y PREFIJO + 4 + SUM + consecutivo para LF (ej.: BU4SUM001).</p>
<p><strong>RN-27.9.2</strong> El código SUM identifica los suministros; Cheques Girados usa el código CHQ, así que los números nunca se repiten. Cada fondo lleva su propio consecutivo.</p>
<p><strong>RN-27.9.3</strong> La cédula del fiel de compra debe existir (USUARIOS / TERCEROS); si no existe, el sistema no guarda.</p>
<p><strong>RN-27.9.4</strong> Solo se considera duplicado el número de transacción; al ser automático, el sistema evita la duplicidad.</p>
<p><strong>RN-27.9.5</strong> Al presionar Enter, el valor se registra como entrada en SUMINISTROS y se puede ver en Informe Suministros RP o LF (RF-27.11).</p>
<p><strong>RN-27.9.6</strong> La fecha se puede cambiar: la digita el usuario (decisión del área).</p></td>
</tr>
<tr class="even">
<td><strong>Tablas afectadas</strong></td>
<td>SUMINISTROS</td>
</tr>
</tbody>
</table>

**Campos del formulario — RF-27.9**

| **Campo**            | **Tipo**            | **Origen / regla**                                                                                      |
|----------------------|---------------------|---------------------------------------------------------------------------------------------------------|
| **Id Transacción**   | Automático          | PREFIJO + 3 (RP) / 4 (LF) + SUM + consecutivo.                                                          |
| **Agencia**          | Automático          | Agencia del Usuario o la seleccionada por el Administrador en el botón Agencias (RF-05.1). No editable. |
| **Cédula**           | Digitado            | Cédula del fiel de compra.                                                                              |
| **Fondo**            | Lista               | LF / RP.                                                                                                |
| **Detalle**          | Digitado            |                                                                                                         |
| **Fecha**            | Automático          | Fecha del día.                                                                                          |
| **Valor Suministro** | Digitado (numérico) | Valor ingresado a la cuenta.                                                                            |

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RF-27.10 | Cheques Girados</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Suministros</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Registra la salida de recursos de la cuenta corriente mediante cheque, sin afectar la caja.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-27.10.1</strong> El Id Transacción se genera automáticamente: PREFIJO + 3 + CHQ + consecutivo para RP (ej.: BU3CHQ001) y PREFIJO + 4 + CHQ + consecutivo para LF (ej.: BU4CHQ001).</p>
<p><strong>RN-27.10.2</strong> El código CHQ identifica los cheques girados; Ingresar Suministros usa el código SUM, así que los números nunca se repiten. Cada fondo lleva su propio consecutivo.</p>
<p><strong>RN-27.10.3</strong> El campo Cheque recibe los últimos 4 dígitos del cheque.</p>
<p><strong>RN-27.10.4</strong> Al presionar Enter se guarda en SUMINISTROS y la pantalla se cierra. No afecta CAJA.</p></td>
</tr>
<tr class="even">
<td><strong>Tablas afectadas</strong></td>
<td>SUMINISTROS</td>
</tr>
</tbody>
</table>

**Campos del formulario — RF-27.10**

| **Campo**          | **Tipo**            | **Origen / regla**                                                                                      |
|--------------------|---------------------|---------------------------------------------------------------------------------------------------------|
| **Cédula**         | Digitado            | Cédula del fiel de compra.                                                                              |
| **Agencia**        | Automático          | Agencia del Usuario o la seleccionada por el Administrador en el botón Agencias (RF-05.1). No editable. |
| **Id Transacción** | Automático          | PREFIJO + 3 (RP) / 4 (LF) + CHQ + consecutivo.                                                          |
| **Fondo**          | Lista               | LF / RP.                                                                                                |
| **Detalle**        | Digitado            |                                                                                                         |
| **Fecha**          | Automático          | Fecha del día.                                                                                          |
| **Valor Cheque**   | Digitado (numérico) |                                                                                                         |
| **Cheque**         | Digitado            | Últimos 4 dígitos.                                                                                      |

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RF-27.11 | Informe Suministros RP / Informe Suministros LF</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Suministros</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Dos opciones del menú que generan el reporte de la cuenta corriente del fondo respectivo (RP o LF).</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-27.11.1</strong> Muestra los suministros recibidos y las salidas de la cuenta corriente: compras pagadas con cheque, cheques girados y suministros de efectivo.</p>
<p><strong>RN-27.11.2</strong> Solo aparecen las compras pagadas con cheque.</p>
<p><strong>RN-27.11.3</strong> El saldo es acumulado y puede quedar negativo.</p>
<p><strong>RN-27.11.4</strong> Es solo informativo.</p></td>
</tr>
<tr class="even">
<td><strong>Tablas afectadas</strong></td>
<td>SUMINISTROS (lectura)</td>
</tr>
</tbody>
</table>

**Columnas del reporte — RF-27.11**

| **Campo**         | **Tipo** | **Origen / regla**                              |
|-------------------|----------|-------------------------------------------------|
| **Transacción**   | Columna  |                                                 |
| **Fondo**         | Columna  |                                                 |
| **Fecha**         | Columna  |                                                 |
| **Detalle**       | Columna  |                                                 |
| **Vr Suministro** | Columna  | Entradas a la cuenta.                           |
| **Gastos o Comp** | Columna  | Salidas de la cuenta.                           |
| **Saldo**         | Columna  | Saldo anterior + Vr Suministro − Gastos o Comp. |

**Fórmulas — RF-27.11**

| **Concepto** | **Fórmula**                                    | **Ejemplo numérico**                 |
|--------------|------------------------------------------------|--------------------------------------|
| **Saldo**    | Saldo anterior + Vr Suministro − Gastos o Comp | 100.000.000 − 97.000.000 = 3.000.000 |

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RF-27.12 | Caja Menor</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Suministros</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Submenú para los gastos menores del punto de compra: cargue y descargue, calibración del café, implementos de aseo y papelería. Opciones: Ingresar Suministros Caja Menor, Registrar Gastos Caja Menor e Informe Caja Menor.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-27.12.1</strong> Caja menor siempre maneja el fondo RP.</p>
<p><strong>RN-27.12.2</strong> Los Id usan el dígito 7 con un código por pantalla: PREFIJO + 7 + ING + consecutivo para ingresos (ej.: BU7ING001) y PREFIJO + 7 + GAS + consecutivo para gastos (ej.: BU7GAS001). Cada uno lleva su propio consecutivo y los números nunca se repiten.</p>
<p><strong>RN-27.12.3</strong> La caja menor puede quedar con saldo negativo; el sistema permite registrar gastos igual que hoy.</p></td>
</tr>
<tr class="even">
<td><strong>Tablas afectadas</strong></td>
<td>CAJA_MENOR</td>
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
<td colspan="2"><strong>RF-27.12.1 | Ingresar Suministros Caja Menor</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Caja Menor</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Registra los recursos que recibe la caja menor.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-27.12.1.1</strong> La Transacción se genera automáticamente con PREFIJO + 7 + ING + consecutivo (ej.: BU7ING001).</p>
<p><strong>RN-27.12.1.2</strong> La Cédula se toma automáticamente del Registro de Control de la agencia (campo Fiel).</p>
<p><strong>RN-27.12.1.3</strong> Agencia, Fondo (RP) y Fecha se llenan automáticamente.</p>
<p><strong>RN-27.12.1.4</strong> Al presionar Enter o Guardar se registra como entrada en CAJA_MENOR y se cierra la pantalla.</p></td>
</tr>
<tr class="even">
<td><strong>Tablas afectadas</strong></td>
<td>CAJA_MENOR</td>
</tr>
</tbody>
</table>

**Campos del formulario — RF-27.12.1**

| **Campo**          | **Tipo**            | **Origen / regla**               |
|--------------------|---------------------|----------------------------------|
| **Transacción**    | Automático          | PREFIJO + 7 + ING + consecutivo. |
| **Agencia**        | Automático          |                                  |
| **Cédula**         | Automático          | Registro de Control.             |
| **Fondo**          | Automático          | Siempre RP.                      |
| **Fecha**          | Automático          | Fecha del día.                   |
| **Detalle**        | Digitado            | Letras y números.                |
| **Vr. Suministro** | Digitado (numérico) |                                  |
| **Forma de Pago**  | Lista               | Efectivo / Cheque.               |

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RF-27.12.2 | Registrar Gastos Caja Menor</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Caja Menor</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Registra un gasto pagado con recursos de la caja menor.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-27.12.2.1</strong> La cédula de la persona a quien se paga debe existir en TERCEROS; si no existe, el sistema muestra "no está registrada" y no permite continuar.</p>
<p><strong>RN-27.12.2.2</strong> El Id Transacción se genera automáticamente con PREFIJO + 7 + GAS + consecutivo (ej.: BU7GAS001).</p>
<p><strong>RN-27.12.2.3</strong> Agencia, Fondo (RP) y Fecha se llenan automáticamente.</p>
<p><strong>RN-27.12.2.4</strong> Al guardar se registra como salida en CAJA_MENOR, aunque el saldo quede negativo.</p></td>
</tr>
<tr class="even">
<td><strong>Tablas afectadas</strong></td>
<td>CAJA_MENOR; TERCEROS (lectura)</td>
</tr>
</tbody>
</table>

**Campos del formulario — RF-27.12.2**

| **Campo**          | **Tipo**            | **Origen / regla**                               |
|--------------------|---------------------|--------------------------------------------------|
| **Cédula**         | Digitado            | Beneficiario del pago; debe existir en TERCEROS. |
| **Agencia**        | Automático          |                                                  |
| **Id Transacción** | Automático          | PREFIJO + 7 + GAS + consecutivo.                 |
| **Fondo**          | Automático          | Siempre RP.                                      |
| **Detalle**        | Digitado            |                                                  |
| **Fecha**          | Automático          | Fecha del día.                                   |
| **Valor**          | Digitado (numérico) |                                                  |

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RF-27.12.3 | Informe Caja Menor</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Caja Menor</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Genera el reporte "Movimiento Caja Menor".</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-27.12.3.1</strong> Muestra los ingresos y gastos de caja menor con su saldo acumulado.</p>
<p><strong>RN-27.12.3.2</strong> Es solo informativo.</p></td>
</tr>
<tr class="even">
<td><strong>Tablas afectadas</strong></td>
<td>CAJA_MENOR (lectura)</td>
</tr>
</tbody>
</table>

**Columnas del reporte — RF-27.12.3**

| **Campo**    | **Tipo** | **Origen / regla**                   |
|--------------|----------|--------------------------------------|
| **Trans**    | Columna  |                                      |
| **Fd**       | Columna  | Fondo.                               |
| **Fecha**    | Columna  |                                      |
| **Detalle**  | Columna  |                                      |
| **Entradas** | Columna  |                                      |
| **Salidas**  | Columna  |                                      |
| **Saldo**    | Columna  | Saldo anterior + Entradas − Salidas. |

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RF-28 | Menú de Vendedores</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Menú principal</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Presenta las opciones: Catalogar Terceros, Genera Inf Ventas Benef, Inf Ventas Benef por Fechas, Consultar Asociados, Actualiza Cupos NESS, Consulta Cupos Ness y Consulta Saldos Cupos Ness.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-28.1</strong> La opción "Ingresar Vendedores" cambia de nombre a "Catalogar Terceros".</p>
<p><strong>RN-28.2</strong> Inf Ventas Benef por Fechas y Consulta Saldos Cupos Ness se conservan para todos (decisión del área). Se eliminan Actualizar Vendedores, Exportar Información, Importar Información, Exportado Especial, Compras Cafés Otros y Genera Remesa Otros, porque la base de datos es centralizada.</p>
<p><strong>RN-28.3</strong> La tabla ASOCIADOS del sistema actual pasa a llamarse TERCEROS.</p></td>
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
<td colspan="2"><strong>RF-28.1 | Catalogar Terceros</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Vendedores</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Registra terceros nuevos (vendedores), sean personas naturales o jurídicas.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-28.1.1</strong> Al entrar aparece la pregunta "¿Qué tipo de vendedor va a ingresar?" con las opciones Persona Jurídica y Persona Natural, y los botones Aceptar y Cancelar.</p>
<p><strong>RN-28.1.2</strong> Según la opción, se abre el formulario de persona natural o de persona jurídica.</p>
<p><strong>RN-28.1.3</strong> El Tipo siempre es C y se llena automáticamente.</p>
<p><strong>RN-28.1.4</strong> Los campos marcados con * son obligatorios.</p>
<p><strong>RN-28.1.5</strong> En persona jurídica el Id Vendedor es el NIT, se registra la Razón Social y se clasifica como Asociación o Fundación.</p>
<p><strong>RN-28.1.6</strong> Al guardar, los datos se registran en la tabla TERCEROS.</p>
<p><strong>RN-28.1.7</strong> Los textos se guardan en mayúsculas (excepto el correo) y, al guardar y aceptar el mensaje, la pantalla se cierra y vuelve al menú de Vendedores.</p></td>
</tr>
<tr class="even">
<td><strong>Tablas afectadas</strong></td>
<td>TERCEROS</td>
</tr>
</tbody>
</table>

**Campos — Persona Natural — RF-28.1**

| **Campo**            | **Tipo**   | **Origen / regla**       |
|----------------------|------------|--------------------------|
| **Fecha Afiliación** | Automático | Fecha del día.           |
| **Tipo**             | Automático | Siempre C.               |
| **Id Vendedor \***   | Digitado   | Cédula.                  |
| **1er Nombre \***    | Digitado   |                          |
| **2o Nombre**        | Digitado   |                          |
| **1er Apellido**     | Digitado   |                          |
| **2o Apellido**      | Digitado   |                          |
| **Agencia**          | Automático |                          |
| **Sexo**             | Lista      | M / F / E (E = Empresa). |
| **Tel / Cel**        | Digitado   |                          |
| **Dirección**        | Digitado   |                          |
| **Código Postal**    | Digitado   |                          |
| **Email**            | Digitado   |                          |

**Campos — Persona Jurídica — RF-28.1**

| **Campo**            | **Tipo**   | **Origen / regla**       |
|----------------------|------------|--------------------------|
| **Fecha Afiliación** | Automático | Fecha del día.           |
| **Tipo**             | Automático | Siempre C.               |
| **Id Vendedor \***   | Digitado   | NIT.                     |
| **Razón Social**     | Digitado   | Nombre de la entidad.    |
| **Clasificación**    | Lista      | Asociación / Fundación.  |
| **Agencia**          | Automático |                          |
| **Sexo**             | Lista      | M / F / E (E = Empresa). |
| **Tel / Cel**        | Digitado   |                          |
| **Dirección**        | Digitado   |                          |
| **Código Postal**    | Digitado   |                          |
| **Email**            | Digitado   |                          |

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RF-28.2 | Genera Inf Ventas Benef</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Vendedores</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Genera el reporte "Beneficiario" con las ventas de un caficultor a la cooperativa, para entregarlo al cliente que lo solicite.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-28.2.1</strong> Al seleccionar la opción aparece la ventana "Ingrese el número de cédula del Beneficiario a consultar".</p>
<p><strong>RN-28.2.2</strong> Al digitar la cédula se genera el reporte de ese beneficiario. También hay una opción para generar el reporte de todos los beneficiarios.</p>
<p><strong>RN-28.2.3</strong> El reporte incluye las compras de la agencia actual.</p>
<p><strong>RN-28.2.4</strong> El Administrador tiene además la opción de generar el reporte con todas las agencias.</p>
<p><strong>RN-28.2.5</strong> El encabezado muestra "Cooperativa de Caficultores de Occidente de Nariño Ltda. NIT 891.200.986-8", la cédula y el nombre del beneficiario.</p>
<p><strong>RN-28.2.6</strong> Las compras se agrupan por tipo de café (Cod_Prod), con un subtotal "Suma" por cada tipo.</p>
<p><strong>RN-28.2.7</strong> El reporte es solo informativo y no guarda información.</p></td>
</tr>
<tr class="even">
<td><strong>Tablas afectadas</strong></td>
<td>COMPRAS, TERCEROS (lectura)</td>
</tr>
</tbody>
</table>

**Columnas del reporte — RF-28.2**

| **Campo**       | **Tipo** | **Origen / regla**      |
|-----------------|----------|-------------------------|
| **Agencia**     | Columna  |                         |
| **Factura**     | Columna  |                         |
| **Fecha**       | Columna  |                         |
| **Fdo**         | Columna  | RP / LF.                |
| **KVerdes**     | Columna  | Kilos verdes.           |
| **KNetos**      | Columna  | Kilos netos.            |
| **Porc**        | Columna  | Factor de la compra.    |
| **Vr. Bruto**   | Columna  |                         |
| **Ap. Socio**   | Columna  | Aporte asociado.        |
| **Dcto Coop**   | Columna  | Descuento cooperativo.  |
| **Dcto Fro**    | Columna  | Descuento financiero.   |
| **Retefte**     | Columna  | Retención en la fuente. |
| **Ot Dsctos**   | Columna  | Otros descuentos.       |
| **Neto Pagado** | Columna  |                         |
| **Esp**         | Columna  | Tipo de café.           |

**Fórmulas — RF-28.2**

| **Concepto**                         | **Fórmula**                                                                                               | **Ejemplo numérico**             |
|--------------------------------------|-----------------------------------------------------------------------------------------------------------|----------------------------------|
| **Suma (subtotal por tipo de café)** | Σ de KNetos, Vr. Bruto, Ap. Socio, Dcto Coop, Dcto Fro, Retefte, Ot Dsctos y Neto Pagado del tipo de café | 440 + 1.000 + 250 = 1.690 KNetos |

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RF-28.2.1 | Inf Ventas Benef por Fechas</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Vendedores</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Media</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Genera el informe de ventas de un beneficiario (o de todos) en un rango de fechas.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-28.2.1.1</strong> Filtros: Cédula o «Todos los beneficiarios», Punto de compra o Todas, Desde y Hasta.</p>
<p><strong>RN-28.2.1.2</strong> Mismas columnas y subtotales por tipo de café que RF-28.2.</p>
<p><strong>RN-28.2.1.3</strong> Fechas al revés: rechazo con mensaje.</p></td>
</tr>
<tr class="even">
<td><strong>Tablas afectadas</strong></td>
<td>COMPRAS, TERCEROS (lectura)</td>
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
<td colspan="2"><strong>RF-28.3 | Consultar Asociados</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Vendedores</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Muestra en un formulario de solo lectura la información de todos los terceros registrados.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-28.3.1</strong> Los registros se recorren uno por uno con flechas de navegación (anterior / siguiente).</p>
<p><strong>RN-28.3.2</strong> Tiene un buscador donde se digita la cédula para mostrar directamente ese tercero.</p>
<p><strong>RN-28.3.3</strong> Tanto el Administrador como el Usuario ven todos los terceros, de todas las agencias.</p>
<p><strong>RN-28.3.4</strong> Ningún campo es editable.</p>
<p><strong>RN-28.3.5</strong> Se muestran todos los campos de la pantalla actual de Asociados.</p></td>
</tr>
<tr class="even">
<td><strong>Tablas afectadas</strong></td>
<td>TERCEROS (lectura)</td>
</tr>
</tbody>
</table>

**Campos mostrados (solo lectura) — RF-28.3**

| **Campo**        | **Tipo** | **Origen / regla**          |
|------------------|----------|-----------------------------|
| **IdAsociado**   | Lectura  | Identificación del tercero. |
| **1er Nombre**   | Lectura  |                             |
| **2o Nombre**    | Lectura  |                             |
| **1er Apellido** | Lectura  |                             |
| **2o Apellido**  | Lectura  |                             |
| **Agencia**      | Lectura  |                             |
| **FechaNacim**   | Lectura  |                             |
| **LugarNacimi**  | Lectura  |                             |
| **EstadoCivil**  | Lectura  |                             |
| **CedulaCafet**  | Lectura  |                             |
| **Direccion**    | Lectura  |                             |
| **Telefono**     | Lectura  |                             |
| **FechaAfiliac** | Lectura  |                             |
| **Acta**         | Lectura  |                             |
| **Aceptado**     | Lectura  | Verdadero / Falso.          |
| **Habil**        | Lectura  | Verdadero / Falso.          |
| **Retirado**     | Lectura  | Verdadero / Falso.          |
| **Fallecido**    | Lectura  | Verdadero / Falso.          |
| **Observacion**  | Lectura  |                             |
| **Tipo**         | Lectura  |                             |
| **Emp_Transp**   | Lectura  |                             |
| **Vehiculo**     | Lectura  |                             |
| **Exportado**    | Lectura  | Verdadero / Falso.          |
| **Asociacion**   | Lectura  | Verdadero / Falso.          |
| **Nuevo**        | Lectura  | Casilla.                    |
| **Ciu**          | Lectura  |                             |
| **Sexo**         | Lectura  | M / F / E.                  |
| **Pais**         | Lectura  |                             |

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RF-28.4 | Actualiza Cupos NESS</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Vendedores</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Actualiza los cupos de los caficultores de los programas NESPRESSO, RN4C y LEY HARVEST a partir de un archivo Excel.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-28.4.1</strong> Solo el Administrador tiene acceso; los Usuarios no ven esta opción.</p>
<p><strong>RN-28.4.2</strong> El Administrador usa el botón <strong>Cargar archivo</strong> para seleccionar el archivo desde su computador. En Access el archivo se leía de la unidad D; como el sistema nuevo está en la nube, se carga desde el navegador.</p>
<p><strong>RN-28.4.3</strong> Solo se acepta archivo Excel (.xlsx).</p>
<p><strong>RN-28.4.4</strong> El archivo debe tener las columnas CEDULA, NOMBRES, PROGRAMA y CUPO, con esos nombres exactos. Si falta alguna o su nombre no coincide, el sistema muestra un error y no actualiza.</p>
<p><strong>RN-28.4.5</strong> Al cargar un archivo válido, el sistema borra todo el contenido de la tabla NESS y la llena con los datos del archivo.</p>
<p><strong>RN-28.4.6</strong> Si el archivo tiene errores, la tabla NESS queda sin cambios.</p>
<p><strong>RN-28.4.7</strong> Al terminar, se muestra el mensaje "Cupos actualizados correctamente".</p></td>
</tr>
<tr class="even">
<td><strong>Tablas afectadas</strong></td>
<td>NESS (reemplazo total)</td>
</tr>
</tbody>
</table>

**Columnas obligatorias del archivo — RF-28.4**

| **Campo**    | **Tipo** | **Origen / regla**              |
|--------------|----------|---------------------------------|
| **CEDULA**   | Columna  | Cédula del caficultor.          |
| **NOMBRES**  | Columna  | Nombres del caficultor.         |
| **PROGRAMA** | Columna  | NESPRESSO / RN4C / LEY HARVEST. |
| **CUPO**     | Columna  | Cupo asignado.                  |

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RF-28.5 | Consulta Cupos Ness y Consulta Saldos Cupos Ness</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Vendedores</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Muestra la tabla NESS con los cupos de los caficultores, en modo de solo lectura.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-28.5.1</strong> Tienen acceso el Administrador y el Usuario.</p>
<p><strong>RN-28.5.2</strong> Tiene un buscador donde se digita la cédula para filtrar.</p>
<p><strong>RN-28.5.3</strong> No permite editar ni eliminar información.</p>
<p><strong>RN-28.5.4</strong> Consulta Saldos Cupos Ness (por punto de compra) muestra Cédula, Nombres, Programa, Cupo, Facturados y Saldo. Como en Access, solo cuenta las compras cuyo especial es exactamente NESPRESSO, RAINFOREST, NESPRESSO LATE HARVEST o REGIONAL NARIÑO 4C. La pantalla no muestra notas técnicas.</p></td>
</tr>
<tr class="even">
<td><strong>Tablas afectadas</strong></td>
<td>NESS (lectura)</td>
</tr>
</tbody>
</table>

**Columnas mostradas — RF-28.5**

| **Campo**    | **Tipo** | **Origen / regla** |
|--------------|----------|--------------------|
| **CEDULA**   | Lectura  |                    |
| **NOMBRES**  | Lectura  |                    |
| **PROGRAMA** | Lectura  |                    |
| **CUPO**     | Lectura  |                    |

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>RF-29 | Contabilizado</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Administración / Contabilidad</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Genera para contabilidad los archivos ArchPlano y ArchPlanoDS de las compras nuevas, igual que el botón Contabilizar del Access central, y las marca como contabilizadas.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-29.1</strong> Solo el Administrador ve la opción <strong>Contabilizado</strong> del menú principal.</p>
<p><strong>RN-29.2</strong> Cada compra (café seco, café verde y pasilla) tiene la marca Contabilizado (0 = por contabilizar, 1 = contabilizada). Toda compra nueva entra en 0. Todo lo cargado de Access entra en 1, porque ya está contabilizado en el Access central.</p>
<p><strong>RN-29.3</strong> La pantalla muestra un reporte por punto y por fondo (RP y LF): cantidad y valor de las compras contabilizadas y por contabilizar.</p>
<p><strong>RN-29.4</strong> «Generar» toma todas las compras en 0, sin rango de fechas, y arma un .zip con <strong>ArchPlano.xlsx</strong> y <strong>ArchPlanoDS.xlsx</strong>, con las mismas columnas, tipos de dato y formato que genera el Access central (CENTRAL2026, botón Contabilizar), ordenados por agencia, fecha, factura y secuencia. Después las marca en 1. Cada .zip queda guardado para volver a bajarlo y la operación queda en el Historial.</p>
<p><strong>RN-29.5</strong> ArchPlano lleva hasta 7 líneas por factura y no incluye las que valen 0: 1 Cta por pagar documento soporte (2420051600, D); 2 Aporte socio (3105050100, C); 3 Descuento cooperativo (4230950100, C); 4 Retefuente (2445400200, C; base = retención ÷ % de retención del Registro de Control); 5 Descuento financiero (4240900800, C); 6 Compra café RP (1630151500) o LF (1630152000), C, por el neto a pagar y con la cédula de quien registró la compra; 7 Abono créditos cuenta puente (1630951000, C), por otros descuentos. El café verde usa 1630151500 en los dos fondos.</p>
<p><strong>RN-29.6</strong> ArchPlanoDS lleva 2 líneas por factura: 1 Compra café (D) y 2 Cta por pagar documento soporte (2420051600, C), por el mismo valor.</p>
<p><strong>RN-29.7</strong> Las cuentas y los códigos contables de cada agencia (CCosto, SCCosto, CodVend, CodCiudad, CodBodega, TipoComp, CodComp, CodComp del documento soporte y una cuenta especial opcional para la línea 6) están en tablas que el Administrador edita en Contabilizado, cargadas con los valores del Access central. El centro de costo de la línea 2 es el de la ciudad del vendedor.</p>
<p><strong>RN-29.8</strong> Si a una agencia le faltan sus códigos contables o el % de retención, o tiene compras sin la cédula de quien registró, sus compras siguen en 0 y salen en un aviso con el motivo; las demás agencias se contabilizan normal.</p>
<p><strong>RN-29.9</strong> Las compras anuladas quedan en ceros y su registro va en Anulaciones: si estaban en 0 se marcan en 1 sin generar líneas. Anular una compra ya contabilizada no genera nada nuevo; contabilidad la reversa a mano.</p>
<p><strong>RN-29.10</strong> No se contabiliza dos veces lo mismo: el botón se desactiva mientras genera y el servidor bloquea la operación. Sin compras en 0 aparece «No hay compras nuevas por contabilizar».</p></td>
</tr>
<tr class="even">
<td><strong>Resultado esperado</strong></td>
<td>Contabilidad recibe los mismos archivos que con Access. Se comprobó celda por celda con dos lotes reales: 251 compras del 4 al 6-dic-2026 y 143 facturas de café verde del 13 al 19-jun-2026.</td>
</tr>
<tr class="odd">
<td><strong>Tablas afectadas</strong></td>
<td>COMPRAS_CAFE_SECO, COMPRAS_CAFE_VERDE, COMPRAS_PASILLA (marca), CUENTAS_CONTABILIZADO, CODIGOS_CONTABLES_AGENCIA, LOTES DE CONTABILIZADO, HISTORIAL</td>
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
<td colspan="2"><strong>RF-30 | Alerta y bloqueo por resolución DIAN</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Administración / Compras</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Sistema, Administrador, Usuario con permiso de Registro de Control</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Avisa con anticipación que la resolución DIAN de facturación de una agencia va a vencer y bloquea la facturación si se vence o se agota su rango. Pedido del área del 17-nov-2026; Access no lo tenía.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-30.1</strong> El vencimiento es Fecha Res + Vigencia (meses) del Registro de Control.</p>
<p><strong>RN-30.2</strong> Desde 10 días antes, al entrar y en el Menú Principal se muestra: «La resolución DIAN de &lt;agencia&gt; vence el dd/mm/aaaa (faltan N días). Registre la nueva resolución en el Registro de Control.» La ven solo el Administrador (todas las agencias) y quien tenga permiso de Registro de Control (su agencia).</p>
<p><strong>RN-30.3</strong> El día del vencimiento todavía se factura; desde el día siguiente el servidor bloquea las compras que generan documento soporte (Seco, Verde, Pasilla, Facturar Anunciadas y Facturar con Cupos) de esa agencia: «La resolución DIAN de esta agencia venció el … El Administrador debe registrar la nueva resolución en el Registro de Control.»</p>
<p><strong>RN-30.4</strong> Si el siguiente número de factura pasa del Hasta de la resolución, también se bloquea («Se agotó el rango de facturas autorizado por la resolución DIAN vigente»). Cuando quedan menos de 100 números se avisa (umbral por confirmar con el área).</p>
<p><strong>RN-30.5</strong> La alerta y el bloqueo se quitan solos al registrar la resolución nueva.</p></td>
</tr>
<tr class="even">
<td><strong>Tablas afectadas</strong></td>
<td>REGISTRO_CONTROL (lectura), COMPRAS</td>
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
<td colspan="2"><strong>RF-31 | Historial de cambios</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Administración</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Media</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Registra quién, cuándo y qué cambió en los datos sensibles, con el antes y el después.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-31.1</strong> Se registran: Registro de Control, anuncios, usuarios y permisos, compras (registro, corrección y anulación) y remisiones (anulación).</p>
<p><strong>RN-31.2</strong> Filtros: Qué, Agencia, Usuario, Desde y Hasta. Desde posterior a Hasta: «La fecha Desde no puede ser posterior la fecha Hasta». Sin resultados: «No hay cambios con esos filtros.»</p>
<p><strong>RN-31.3</strong> Las contraseñas nunca aparecen; solo se indica «cambiada».</p>
<p><strong>RN-31.4</strong> Solo el Administrador ve el Historial (decisión del área).</p></td>
</tr>
<tr class="even">
<td><strong>Tablas afectadas</strong></td>
<td>HISTORIAL_CAMBIOS</td>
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
<td colspan="2"><strong>RF-32 | Manejo por año (sin cierre)</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Transversal</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>El sistema no tiene cierre de año: las tablas se van llenando y cada registro queda con su fecha. Por defecto se ve el año en curso y se puede consultar cualquier año anterior. Decisión del área (24-nov-2026), que reemplaza la propuesta de cierre del 19-nov.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-32.1</strong> La base de datos nunca se borra, mueve ni copia por el cambio de año (a diferencia de Access, que borraba el año anterior). No hay pantalla ni proceso de cierre.</p>
<p><strong>RN-32.2</strong> Las pantallas de consulta e informes muestran por defecto el año en curso y tienen un filtro «Año» para ver los anteriores.</p>
<p><strong>RN-32.3</strong> Los saldos (inventario, caja, caja menor, empaques y cuenta corriente) se calculan con toda la historia; los informes arrancan con la fila «Saldo inicial — viene de &lt;año&gt;», calculada sin copiar datos.</p>
<p><strong>RN-32.4</strong> Lo pendiente sigue disponible al cambiar de año: compras sin remisión, compras a futuro y cupos con saldo, datáfono pendiente y cheques sin relacionar.</p>
<p><strong>RN-32.5</strong> Los informes por fechas pueden cruzar de año (ej.: del 28-dic al 3-ene) y los consecutivos no se reinician.</p>
<p><strong>RN-32.6</strong> El valor de salida del inventario usa el promedio del código de producto con toda la historia: kilos que salen × valor promedio del renglón anterior (promedio exacto, resultado redondeado al peso).</p></td>
</tr>
<tr class="even">
<td><strong>Tablas afectadas</strong></td>
<td>Todas (lectura)</td>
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
<td colspan="2"><strong>RF-33 | Simulador de compra</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Compras</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Usuario, Administrador</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Media</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Permite simular una compra de café seco, pasilla o café verde para mostrarle al vendedor cuánto recibiría, sin guardar nada ni generar documento.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-33.1</strong> Usa la misma pantalla de la compra real del tipo elegido, con el letrero «SIMULACIÓN — NO SE GUARDA NI GENERA FACTURA».</p>
<p><strong>RN-33.2</strong> Arriba se elige el Tipo de compra (Café seco, Pasilla o Café verde). La cédula es opcional: si no se escribe, se elige el Tipo de vendedor (Asociado, No asociado o Asociación); con cédula, el tipo sale del tercero.</p>
<p><strong>RN-33.3</strong> El cálculo es el mismo de la compra real, hecho en el servidor con el anuncio vigente del día y el Registro de Control de la agencia.</p>
<p><strong>RN-33.4</strong> No pide consecutivo de factura, no guarda, no imprime y no mueve inventario, caja ni cupos. La X y el menú cierran sin preguntar.</p>
<p><strong>RN-33.5</strong> Solo simula la compra normal: no aplica a la compra con cupo ni a la compra anunciada.</p></td>
</tr>
<tr class="even">
<td><strong>Resultado esperado</strong></td>
<td>El vendedor ve la liquidación (Vr. Kilo, Vr. Bruto, aportes, retención y Neto a Pagar) sin que quede ningún registro.</td>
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
<td colspan="2"><strong>RF-34 | Agencias permitidas por usuario</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Seguridad</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Un fiel de compra puede trabajar en varias agencias. El Administrador le asigna cuáles y, al ingresar, el usuario elige en cuál trabaja ese día.</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-34.1</strong> En Usuarios, además de la agencia principal, el Administrador marca las agencias adicionales en «También trabaja en» (RN-07.15). La lista de usuarios muestra todas sus agencias.</p>
<p><strong>RN-34.2</strong> Si el usuario tiene más de una agencia, al ingresar el sistema pregunta «¿En qué agencia trabaja hoy?» y muestra solo sus agencias. Con una sola agencia entra directo.</p>
<p><strong>RN-34.3</strong> La agencia elegida queda fija durante la sesión y el servidor la valida en cada operación: el usuario no ve ni registra información de otra agencia.</p>
<p><strong>RN-34.4</strong> Para cambiar de agencia, el usuario cierra sesión y vuelve a entrar.</p></td>
</tr>
<tr class="even">
<td><strong>Resultado esperado</strong></td>
<td>Cada compra, remisión o movimiento queda en la agencia que el usuario eligió al entrar.</td>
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
<td colspan="2"><strong>RF-35 | Trabajo con los datos migrados de Access</strong></td>
</tr>
<tr class="even">
<td><strong>Módulo</strong></td>
<td>Migración</td>
</tr>
<tr class="odd">
<td><strong>Actor(es)</strong></td>
<td>Administrador, Usuario</td>
</tr>
<tr class="even">
<td><strong>Prioridad</strong></td>
<td>Alta</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Definido</td>
</tr>
<tr class="even">
<td><strong>Descripción</strong></td>
<td>Define qué se puede hacer desde el 14 de diciembre de 2026 con la información cargada de Access (compras, remisiones, remesas, anuncios, compras a futuro, cupos y anulaciones).</td>
</tr>
<tr class="odd">
<td><strong>Reglas de negocio</strong></td>
<td><p><strong>RN-35.1</strong> De Access se cargan las compras de café seco y de pasilla; no hay compras de café verde de Access en la web.</p>
<p><strong>RN-35.2</strong> Una compra que Access ya había cerrado (marca «Exportado»), o que ya estaba en una remesa o una remisión de Access, no se anula ni se corrige: «IMPOSIBLE ANULAR: ES UNA COMPRA CERRADA EN EL SISTEMA ANTERIOR».</p>
<p><strong>RN-35.3</strong> Las remisiones de Access no se anulan: Access no guardaba de qué facturas salió cada kilo.</p>
<p><strong>RN-35.4</strong> Las compras a futuro vencidas o sin saldo y los cupos sin saldo no se cargaron.</p>
<p><strong>RN-35.5</strong> Las anulaciones de Access aparecen sin usuario, fecha ni motivo, porque Access no los guardaba.</p>
<p><strong>RN-35.6</strong> Desmarcar una remesa de Access y Restaurar Compras Anunciadas en una compra a futuro de Access quedan bloqueados: borrarían salidas de empaques o devolverían kilos ya entregados en Access.</p>
<p><strong>RN-35.7</strong> Sí se puede: consultar y reimprimir compras y remisiones de Access, sacar informes, meter las compras de Access sin remesar en una remisión nueva, facturar contra compras a futuro y cupos que tenían saldo, y anular o corregir una compra de Access abierta, sin remesar y con todos sus kilos.</p>
<p><strong>RN-35.8</strong> Las facturas, remisiones, remesas, anuncios e Id de transacción siguen después de los últimos números de Access, sin repetir.</p></td>
</tr>
<tr class="even">
<td><strong>Resultado esperado</strong></td>
<td>Cada agencia sigue trabajando normal desde el primer día con su historia completa.</td>
</tr>
</tbody>
</table>

# 5. Puntos pendientes por validar

Puntos que quedan por validar con el área de compras al 24 de noviembre de 2026:

| **\#** | **Tema**                 | **Detalle**                                                                                                                                                                                                         |
|--------|--------------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **1**  | Precios de café verde    | Para qué se usan Pr Alm Sana CV y Pr_AlmDefec CV del Registro de Control frente al anuncio CV (#7).                                                                                                                 |
| **2**  | Información Federación   | Si debe llenarse con una cédula NESS cuando el especial no es de programa (#4).                                                                                                                                     |
| **3**  | Tope del % de retención  | Hoy 0–3 %; confirmar el tope.                                                                                                                                                                                       |
| **4**  | Resolución DIAN          | Cuántos números antes de avisar que se agota el rango (hoy 100) y si el aviso también debe llegar por correo.                                                                                                       |
| **5**  | Razón social             | Si los reportes llevan «LTDA.» (los impresos de Access sí lo traen).                                                                                                                                                |
| **6**  | Archivos de la remesa    | Confirmar con Operaciones, Open y Almacafé que los cuatro archivos cargan bien (en especial que el CSV en Windows-1252 se lea bien, RN-12.3).                                                                       |
| **7**  | Datos migrados de Access | Decidir con el área: anuncios y cupos de Access en el fondo LF, reimpresión de facturas de Access con la resolución DIAN de la fecha de la compra, y que el usuario admin quede como creador de lo cargado (RF-35). |

# 6. Control de cambios — versión 1.7

| **Requerimiento** | **Cambio**                                                                                                                                                                                              |
|-------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **RF-08**         | RN-08.16: el anuncio se ve con las iniciales del punto y sin guion (YA4556). Pedido del área (7-dic).                                                                                                   |
| **RF-11 / RF-12** | La remisión lleva el prefijo del punto y 4 dígitos (TA0969), sin el «SD» de la DIAN; los cuatro archivos se nombran \<archivo\>\<remisión\>\<especial\>; RN-11.9 prefijo del punto por agencia (7-dic). |
| **RF-29**         | Contabilizado definido e implementado: ArchPlano y ArchPlanoDS como el Access central, marca 0/1 y cuentas y códigos editables (7-dic).                                                                 |
| **RF-35**         | La fecha de salida pasa al 14 de diciembre de 2026.                                                                                                                                                     |

## 6.1 Control de cambios — versión 1.6 (anterior)

| **Requerimiento** | **Cambio**                                                                                                                                                                                                  |
|-------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **RF-07**         | Contraseña de mínimo 10 caracteres que no puede ser el usuario ni la cédula; editar todos los datos, eliminar sin registros, desactivar frente a desbloquear, botón de ojo y agencias adicionales. (3-dic.) |
| **RF-08**         | «Aplicar todos» por columna y «Guardar todos»: solo publica lo que cambió, sin cambios no publica y el doble clic no duplica. Pasilla (RF-09) sin cambios. (4-dic.)                                         |
| **RF-33**         | Nuevo: Simulador de compra en las mismas pantallas de compra, sin guardar. (3-dic.)                                                                                                                         |
| **RF-34**         | Nuevo: agencias permitidas por usuario y pregunta «¿En qué agencia trabaja hoy?». (3-dic.)                                                                                                                  |
| **RF-35**         | Nuevo: reglas de trabajo con los datos migrados de Access. (3 y 4-dic.)                                                                                                                                     |
| **Portada**       | Se corrige el nombre del autor y se agrega la aprobación.                                                                                                                                                   |

## 6.2 Control de cambios — versión 1.5 (anterior)

| **Requerimiento**                 | **Cambio**                                                                                                                                                                                                                                                                                  |
|-----------------------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **1.4 Convenciones**              | Plata en pesos enteros sin decimales, kilos y factor con decimales solo si los tienen, fechas dd/mm/aaaa, puntos de miles al digitar, mayúsculas, uso del teclado y anuncio sin «SD». (Prueba a mano 16–23 nov.)                                                                            |
| **2. Parámetros**                 | Porcentaje Rete Fuente 0,5 % con rango permitido 0–3 %. (18-nov.)                                                                                                                                                                                                                           |
| **RF-01 / RF-07**                 | Límite de intentos de ingreso, sesión de 8 horas, contraseña mínima de 8 caracteres, editar usuario arriba y sin autocompletar. (Seguridad S1–S8 y prueba 18-nov.)                                                                                                                          |
| **RF-03**                         | Acceso a Tablas: buscador, orden, contador, permisos por agencia y columna «anio». (C8 y 23-nov.)                                                                                                                                                                                           |
| **RF-04 / RF-23**                 | Corregir y Anular: Administrador o Usuario con permiso; Historial; no se anula ni corrige lo remisionado o remesado. (Respuestas del área v1.4.)                                                                                                                                            |
| **RF-06 / RF-30**                 | Validaciones del Registro de Control, alerta de resolución DIAN desde 10 días antes y bloqueo al vencer o agotar el rango. (Área 17-nov.)                                                                                                                                                   |
| **RF-10 / RF-11 / RF-12 / RF-22** | Se elimina Genera Remesa; la remisión genera la remesa con el mismo número (TA0969), sin salidas parciales, con empaque, Anular Remisión y Desmarcar Remesa; archivos con número de remisión y tipo de café, Genera Plano en CSV; valor de salida con toda la historia. (Área 23 y 24-nov.) |
| **RF-13 a RF-20**                 | La compra se guarda con el anuncio con que empezó; validaciones al dar Enter; liquidación igual en todas las compras; mensajes con Enter; resolución DIAN. (Prueba 16–19 nov.)                                                                                                              |
| **RF-16**                         | Retención 0,5 % sobre el acumulado diario menos lo ya retenido; se permite la devolución. (Área 18-nov.)                                                                                                                                                                                    |
| **RF-21.1 a RF-21.5**             | Cupo: Saldo = Cupo al asignar, Kilos Entregados informativo y Kilos con Cupo; Kilos Netos = Esta Entrega; Anunciadas de Hoy por fecha de registro; Compras a Futuro con el último anuncio, fecha no pasada y campos editables. (Área 17–19 nov.)                                            |
| **RF-24**                         | Reporte Anuncio como Access: por anuncio o rango, Resumen/Detallado/Ambos, una hoja por anuncio y firmas. (Área 19-nov.)                                                                                                                                                                    |
| **RF-25 / RF-27.3 / RF-27.4**     | Exportar a Excel (Compras por Fecha) y a Excel y Word (Relación Cheques y Especial). (Demo 23-nov.)                                                                                                                                                                                         |
| **RF-27 / RF-28**                 | Salir al guardar en Caja, Empaque, Conductores y Terceros; menús sin scroll; Vendedores sin Actualizar Vendedores; se conservan Inf Ventas Benef por Fechas y Saldos Cupos Ness. (Demo 23-nov.)                                                                                             |
| **RF-31 / RF-32**                 | Se agregan Historial de cambios y Manejo por año: sin cierre, filtro «Año», saldos con toda la historia. (Área 24-nov.)                                                                                                                                                                     |
| **5. Pendientes**                 | Se actualiza la lista de puntos por validar.                                                                                                                                                                                                                                                |

# Anexo — Respuestas del área a la validación de la versión 1.4 (incorporadas en la 1.5)

**A. Cálculos de la compra de café seco**

1.  **Castigo y Valor Kilo.** La fórmula del Vr. Kilo del documento no incluye el Castigo, pero el documento dice que al digitar el Castigo se recalcula. Hoy Access lo resta del precio de sustentación.

    1.  ¿Cómo debe afectar el Castigo al Vr. Kilo? ¿Se resta igual que en Access?  
        >   
        > Si eso es correcto se resta igual que en acces

    2.  El documento dice que si se digita un castigo positivo (por ejemplo 23), el sistema lo convierte en negativo (−23). ¿Es correcto?  
        >   
        > Si eso se tabaja asi es correcto

    3.  ¿Hay un valor máximo de castigo, por ejemplo que no supere el precio de sustentación?  
        >   
        > No no tiene un tope como tal

2.  **Pesos de la muestra.** Hoy el sistema exige que Peso Total Almendra = Peso Pasilla + Peso Almendra Sana. El ejemplo del documento (198,3 / 7,1 / 186,17) no cumple esa igualdad: 7,1 + 186,17 = 193,27. ¿Esos pesos deben sumar exacto o pueden tener diferencia?  
    >   
    > Tiene que sumar escato es mas si le damos almendra total y le damso el peso de l apasilla o defectuosa automaticamente deveria de calcularse elde la sana y el del factor  
    >   
    > **Decimales.** El documento pide mostrar los valores con 2 decimales, cortando sin redondear (94,0001 → 94,00).

    1.  ¿Ese corte aplica solo a lo que se muestra en pantalla o también a lo que se guarda?  
        >   
        > Solo aplica a lo que se muestra en pantalla a lo que se guarada con 5 desimales

    2.  Los valores en pesos (Valor Bruto, descuentos, retención, neto a pagar, valor de la factura), ¿se manejan en pesos enteros o con 2 decimales?  
        >   
        > Se maneja enteros con la regla de que el decimal son superiores a 50 se lo aproxima al siguiente si son menores se lodeja

    3.  Los kilos, ¿llevan decimales?  
        >   
        > Suelen llevar desimales que aplica la regla de 2 desimales

    4.  Con valores negativos (por ejemplo −235,569), ¿el resultado debe ser −235,56 o −235,57?  
        >   
        > tambien pasa lo mismo se mostrarian los 2 desimales

3.  **Retención en la fuente.** El acumulado diario de compras de un vendedor para calcular la retención, ¿suma todos los tipos de café juntos (seco + verde + pasilla) o se calcula por separado para cada tipo?  
    >   
    > Suma todo

**B. Registro y anulación de compras**

1.  **Movimientos en Caja y Suministros.** Cuando se registra una compra, ¿debe quedar automáticamente un movimiento en CAJA y en SUMINISTROS por esa compra?  
    >   
    > Debe quedar en caja suministro e invetario con los valores correpondiente es decir si se trabaj con cheques es decir si pafo con metodo de pago cheque ese valor ira a suministros xq es cunat corriente y si es efectivo se va acaja tranfercia solo afectaria la cunata cortreinete es decir solo suministros  
    >   
    > Cuando se anula una compra, el documento dice que se borra de CAJA, INVENTARIO y SUMINISTROS.

2.  **Quién puede anular.** El documento dice que solo el Administrador puede anular compras, pero hoy el sistema también deja anular al Usuario de la agencia. ¿Queda solo para el Administrador?  
    >   
    > Si esa funcion solo queda para el administrador peor si el le da el permiso a un usario es otra cosa peor si solo el admin tendra ese acceso

3.  **Anulación con salida de inventario.** Hoy el sistema no deja anular una compra cuyo café ya salió en una remisión. ¿Se mantiene esa restricción?  
    >   
    > Si esa se sige manteniendo igual

4.  **Factura de pasilla.** El documento pide un consecutivo de factura propio para pasilla. ¿Pasilla tiene una resolución DIAN aparte (con su propio rango Desde/Hasta) o usa la misma resolución de la agencia con otro consecutivo?  
    >   
    > --- la resolucion varia dependiendo del punto de compra independientemennte del documento que espida

5.  **Datos del vendedor.** El documento dice que al digitar la cédula se consulta la tabla NESS para llenar Tipo, Dirección y Celular, pero el archivo NESS solo trae Cédula, Nombres, Programa y Cupo. ¿Los datos personales se toman de la tabla de Terceros/Asociados y de NESS solo el Programa y el Cupo? Si la cédula no está en NESS, ¿se puede comprar igual?  
    >   
    > ---- no la tabla nes es para confirmar que el usuario pertenese al programa y validar el cupo qu en se exeda del cupo  
    >   
    > los datos se llaman desd ela tabla d etereceros

**C. Opciones de menú y permisos**

1.  **Opciones que existen hoy pero no están en el documento.** Para cada una, ¿se elimina o se debe conservar?

    1.  Compras Cafés Otros  
        > Ese no va ese se tiene que eliminar

    2.  Fertifuturo (¿es lo mismo que “Facturar Compras Anunciadas”?)  
        >   
        > eso de fertifuturo nose que sera yo no tengo eso

    3.  Genera Remesa Otros  
        >   
        > ese tambien se lo eliminmari aya no va

    4.  Restaurar Anuncios con Cupos / Restaurar Compras Anunciadas  
        >   
        > se dejan pero unicamente para el admin

    5.  Exportar Información, Importar Información y Exportado Especial  
        >   
        > esto ya no va se elimina xq se trabajara bajo una base sentralizada

    6.  Ajustes Caja  
        >   
        > ese queda para todos los usuarios admin y usuarios

    7.  Conductores  
        >   
        > es si ba y queda para todos tambien

    8.  Informe de Ventas Beneficiario por Fechas y Consulta Saldos Cupos NESS  
        >   
        > ese si queda si va y para todos admin y suarios

    9.  Los campos Finca, Municipio y Vereda en las compras a futuro  
        >   
        > que pasa con eso campos

2.  **Asignar Cupo.** El documento dice que lo pueden usar el Administrador y el Usuario. Hoy solo lo usa el Administrador. ¿Lo puede usar también el Usuario?  
    >   
    > Asignar cupos lo maneja tanto administrador como usuario

3.  **Generar Reporte Anuncio.** El documento lo deja solo para el Administrador, pero el menú de Compras lo muestra a todos. ¿Se oculta para el Usuario?  
    >   
    > Ese va para todos no solo para el admin

**D. Registro de Control y otros**

1.  **Umbral Cafés Especiales.** ¿Qué valor guarda y para qué se usa en el cálculo? ¿Es distinto de Kg de Excelso (70) y Factor Base (94)?  
    >   
    > ese es un factor como tal ya qu elos cafes especioles son lso qu etiene igual o inferior a 93.33 y si supera ese hmbrar no se los asepta deben er facturados en una categoria inferiror  
    >   
    >   
    > y si es distiendto a eosos dos

2.  **Fecha en Ingresar Suministros.** En Access se podía cambiar la fecha. El documento dice que es la fecha del día, automática. ¿Se deja sin posibilidad de cambiarla?  
    >   
    > Dejemosla que la pueda cambair mejor que el usuario la coloque

3.  **Historial de cambios (opcional).** ¿Necesitan saber quién y cuándo modificó el Registro de Control o publicó un anuncio?  
    >   
    > Si ageremoslo peor solo tendria aseos el admin
