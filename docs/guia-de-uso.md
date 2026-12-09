**Guía de Uso de ApliCompras**

Sistema de Compras de Café — Migración de Access a aplicación web

*Cooperativa de Caficultores de Occidente de Nariño — Café Occidente*

| **Dato**                    | **Valor**                                                               |
|-----------------------------|-------------------------------------------------------------------------|
| **Versión**                 | 1.1                                                                     |
| **Fecha**                   | 8 de diciembre de 2026                                                  |
| **Elaborado por**           | Daniers Alexander Solarte Limas — Practicante de Ingeniería de Software |
| **Dirigido a**              | Fieles de compra, Administradores y Operaciones de los puntos de compra |
| **Documento base**          | Requerimientos Funcionales v1.7                                         |
| **Revisado y aprobado por** | Juan Manuel — revisión visual (sin firma)                               |

# 1. Antes de empezar

> • Se entra desde cualquier navegador (Chrome o Edge) en **https://compras.cafeoccidente.co**. No hay que instalar nada.
>
> • Desde el **14 de diciembre de 2026** se trabaja solo en la web; Access queda únicamente para consulta.
>
> • Cada persona entra con **su propio usuario**. El usuario y la contraseña no se prestan.
>
> • Igual que en Access: **Enter** pasa al siguiente campo y cada campo se revisa al dar Enter.
>
> • Los textos que se escriben quedan en mayúsculas; la plata va en pesos enteros y las fechas en dd/mm/aaaa.

# 2. Entrar al sistema

> **1.** Escriba su usuario y su contraseña. Con el botón del **ojo** puede ver lo que escribió.
>
> **2.** Dé **Aceptar**.
>
> **3.** Si usted trabaja en varios puntos, aparece **«¿En qué agencia trabaja hoy?»**: elija la agencia donde está. Todo lo que registre quedará en esa agencia.
>
> **4.** Para cambiar de agencia: salga de la aplicación y vuelva a entrar.

<img src="img/guia-de-uso/media/image1.png" style="width:4.8in;height:2.69868in" />

*Figura 1. Pantalla de ingreso*

<img src="img/guia-de-uso/media/image2.png" style="width:4.8in;height:3.16252in" />

*Figura 2. Elegir la agencia del día*

|                                                                                                                                                                    |
|--------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **Si se equivoca 5 veces** de contraseña, la cuenta se bloquea 15 minutos. Si no puede esperar, pídale al Administrador que la desbloquee. La sesión dura 8 horas. |

# 3. Menú principal

Cada persona ve solo las opciones de su rol:

| **Rol**                      | **Opciones**                                                                                                                        |
|------------------------------|-------------------------------------------------------------------------------------------------------------------------------------|
| **Usuario (fiel de compra)** | Compras, Suministros, Vendedores, Volver Acceso Principal y Salir.                                                                  |
| **Administrador**            | Además: Agencias, Registro de Control, Usuarios, Permisos, Acceso a Tablas, Menú Habilitación, Actualizar Anuncios y Contabilizado. |
| **Operaciones**              | Solo Actualizar Anuncios.                                                                                                           |

<img src="img/guia-de-uso/media/image3.png" style="width:5.2in;height:2.92357in" />

*Figura 3. Menú principal del fiel de compra*

# 4. Usuarios (Administrador)

## 4.1 Crear un usuario

> **1.** Menú principal → **Usuarios**.
>
> **2.** Escriba Usuario, Cédula y Contraseña (mínimo 10 caracteres, con letras y números, y que no sea el usuario ni la cédula).
>
> **3.** Elija el **Rol** y la **Agencia** principal.
>
> **4.** Si la persona rota entre puntos, marque las demás agencias en **«También trabaja en»**.
>
> **5.** Dé **Crear usuario**.

<img src="img/guia-de-uso/media/image4.png" style="width:6in;height:3.95315in" />

*Figura 4. Crear usuario con varias agencias*

## 4.2 Corregir, desactivar, desbloquear o eliminar

En la lista, dé **Editar** en el usuario. El cuadro de edición aparece arriba.

| **Botón o campo**    | **Para qué**                                                                                                                                                                           |
|----------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **Guardar**          | Corrige los datos: usuario, cédula, nombres, rol, agencias o contraseña. Los nombres son los del tercero de esa cédula y cambian en todo el sistema. La contraseña vacía no se cambia. |
| **Activo (casilla)** | Desactivar: la persona ya no puede entrar. Se usa cuando alguien se va o cambia de cargo.                                                                                              |
| **Desbloquear**      | Quita el bloqueo de 15 minutos por contraseñas equivocadas. No cambia nada más.                                                                                                        |
| **Eliminar**         | Solo para usuarios creados por error y sin registros. Si ya tiene registros, el sistema pide desactivarlo.                                                                             |

|                                                                                                                                                               |
|---------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **Importante:** si el usuario lo va a usar otra persona, **no se edita**: se desactiva y se crea uno nuevo. Así cada compra queda con la persona que la hizo. |

<img src="img/guia-de-uso/media/image5.png" style="width:6in;height:3.95315in" />

*Figura 5. Editar un usuario*

Todo cambio queda en **Historial** (quién, cuándo, qué cambió).

<img src="img/guia-de-uso/media/image6.png" style="width:6in;height:3.95315in" />

*Figura 6. Historial de cambios*

# 5. Anuncios (Administrador y Operaciones)

## 5.1 Anuncio con factor

> **1.** Menú principal → **Actualizar Anuncios** → Actualizar Anuncio con Factor.
>
> **2.** Elija el **Fondo** (RP o LF) y escriba el **Pr Base Carg Perg Seco** del día; **Guardar** lo aplica a todos los tipos de café.
>
> **3.** Con **Actualizar** se ve la lista de tipos para cambiar precio, bonificación (SobrePr Carga Esp) o precio de pasilla de cada uno.

## 5.2 Aplicar un valor a todos

> **1.** En la fila **«Aplicar todos»** escriba el valor en la columna que quiere cambiar (por ejemplo, 12.000 en Precio Pasilla).
>
> **2.** El valor se copia en todos los tipos que tienen precio; los que están en 0 no se tocan (si hace falta, se llenan a mano).
>
> **3.** Revise y, si quiere, cambie alguna fila.
>
> **4.** Dé **Guardar todos**: solo se publican los tipos que cambiaron.

<img src="img/guia-de-uso/media/image7.jpg" style="width:6in;height:2.78038in" />

*Figura 7. Aplicar todos en Precio Pasilla*

|                                                                                                                                                                                                                                            |
|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Si da Guardar todos sin cambiar nada, aparece «No hubo cambios: no se publicó ningún anuncio.». Un doble clic no duplica anuncios. Cada agencia recibe su propio número de anuncio, con las iniciales del punto y sin guion (ej.: YA4556). |

## 5.3 Anuncio de pasilla

La pantalla **Actualizar Anuncio Pasilla** sigue igual que siempre; es la que usa el formulario de compra de pasilla.

# 6. Compras

Menú principal → **Compras** → Café Seco, Café Verde o Pasilla. Las pantallas son las mismas de Access:

> **1.** Escriba la **cédula** del vendedor y dé Enter: se traen sus datos (si no existe, se cataloga en Vendedores).
>
> **2.** Llene los datos de la compra campo por campo con Enter (especial, pesos, sacos, kilos, castigo…).
>
> **3.** El sistema calcula la liquidación con el anuncio vigente: Vr. Kilo, Vr. Bruto, aportes, retención y **Neto a Pagar**.
>
> **4.** Indique las formas de pago (efectivo, cheque, datáfono o transferencia) hasta cubrir el neto.
>
> **5.** Guarde e imprima la factura (documento soporte).

|                                                                                                                                                                                                                  |
|------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| La resolución DIAN de la agencia debe estar vigente. Diez días antes de vencer, el sistema avisa; si vence o se acaba el rango, no deja facturar hasta que el Administrador la actualice en Registro de Control. |

# 7. Simulador de compra

Sirve para mostrarle al vendedor cuánto recibiría, **sin guardar nada ni generar factura**.

> **1.** Abra el **Simulador de compra**.
>
> **2.** Arriba elija el **Tipo de compra** (Café seco, Pasilla o Café verde).
>
> **3.** Escriba la cédula del vendedor, o déjela vacía y elija el **Tipo de vendedor** (Asociado, No asociado o Asociación).
>
> **4.** Llene los datos como en una compra normal: el cálculo sale igual, con el precio del día.
>
> **5.** Cierre con la X: no queda ningún registro.

<img src="img/guia-de-uso/media/image8.png" style="width:6in;height:3.95315in" />

*Figura 8. Simulación de café seco*

El simulador no aplica a compras con cupo ni a compras anunciadas.

## 6.1 Remisión y archivos de la remesa

La remisión y su remesa llevan las **iniciales del punto y 4 dígitos**, como en Access (ej.: **YA0611** en Yacuanquer), y siguen después de la última de Access. Los cuatro archivos se llaman con el nombre del archivo, la remisión y el tipo especial de café: **ParaOperacionesYA0611NESPRESSO - FTUSA.xlsx**, ParaOpen…, ParaAlmacafe… y GeneraPlano…

|                                                                                                                                                                                                   |
|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Las iniciales de cada punto están en **Usuarios › Agencias** (Administrador). Si un punto no las tiene, no deja hacer remisiones ni anuncios y sale un aviso para que el Administrador las ponga. |

# 8. Contabilizado (Administrador)

Reemplaza el botón **Contabilizar** del Access central: arma los archivos para contabilidad con las compras nuevas de todos los puntos.

> **1.** Menú principal → **Contabilizado**.
>
> **2.** Revise el reporte: por punto y por fondo (RP y LF) ve cuántas compras y cuánto valor están **contabilizadas** y **por contabilizar**.
>
> **3.** Dé **Generar**: se descarga un **.zip** con **ArchPlano.xlsx** y **ArchPlanoDS.xlsx**, iguales a los del Access central, y esas compras quedan contabilizadas.
>
> **4.** Entregue el .zip a contabilidad. Los .zip anteriores se pueden volver a bajar desde la misma pantalla.

|                                                                                                                                                                                                                                                                                                                                                                                                                              |
|------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Lo que se cargó de Access ya está contabilizado. Si no hay nada nuevo aparece «No hay compras nuevas por contabilizar». Si a un punto le faltan sus códigos contables o el % de retención, o hay compras de un usuario sin cédula, ese punto queda pendiente y sale en un aviso; los demás se contabilizan. Las cuentas y los códigos por agencia se corrigen en la misma pantalla. Las compras anuladas no se contabilizan. |

# 9. Lo que viene de Access

<table>
<colgroup>
<col style="width: 50%" />
<col style="width: 50%" />
</colgroup>
<thead>
<tr class="header">
<th><strong>Sí se puede</strong></th>
<th><strong>No se puede</strong></th>
</tr>
</thead>
<tbody>
<tr class="odd">
<td><p><strong>•</strong> Consultar y reimprimir compras y remisiones de Access.</p>
<p><strong>•</strong> Sacar los informes (incluyen lo de Access).</p>
<p><strong>•</strong> Meter las compras de Access sin remesar en una remisión nueva.</p>
<p><strong>•</strong> Facturar contra compras a futuro y cupos que tenían saldo.</p>
<p><strong>•</strong> Anular o corregir una compra de Access abierta, sin remesar y con todos sus kilos.</p></td>
<td><p><strong>•</strong> Anular o corregir compras que Access ya había cerrado o remesado.</p>
<p><strong>•</strong> Anular remisiones de Access.</p>
<p><strong>•</strong> Usar compras a futuro vencidas o cupos sin saldo (no se cargaron).</p>
<p><strong>•</strong> Desmarcar remesas de Access ni restaurar compras anunciadas de Access.</p>
<p><strong>•</strong> Ver usuario, fecha o motivo de las anulaciones de Access.</p></td>
</tr>
</tbody>
</table>

Los números de factura, remisión, remesa y anuncio siguen después de los últimos de Access, sin repetirse.

# 10. Si algo no funciona

| **Situación**           | **Qué hacer**                                                                                      |
|-------------------------|----------------------------------------------------------------------------------------------------|
| **No me deja entrar**   | Revise mayúsculas y use el ojo. Después de 5 intentos espere 15 minutos o pida que lo desbloqueen. |
| **No veo mi agencia**   | Pida al Administrador que la marque en «También trabaja en».                                       |
| **No me deja facturar** | Revise el aviso: resolución DIAN vencida o anuncio del día sin publicar.                           |
| **La página no abre**   | Recargue (F5). Si sigue, avise al Administrador con una captura de pantalla.                       |
| **Algo se ve raro**     | Tome captura de toda la pantalla y envíela al Administrador antes de seguir.                       |

# 11. Control de cambios

| **Versión** | **Cambio**                                                                                                         |
|-------------|--------------------------------------------------------------------------------------------------------------------|
| **1.0**     | Versión inicial (4 de diciembre de 2026).                                                                          |
| **1.1**     | 8 de diciembre de 2026: Contabilizado; remisión, anuncio y archivos con las iniciales del punto; salida el 14-dic. |
