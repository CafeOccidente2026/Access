**Sprints y Cronograma del Proyecto**

Sistema de Compras de Café — Migración de Access a aplicación web

*Cooperativa de Caficultores de Occidente de Nariño — Café Occidente*

| **Dato**                    | **Valor**                                                                                                                                  |
|-----------------------------|--------------------------------------------------------------------------------------------------------------------------------------------|
| **Versión**                 | 1.1                                                                                                                                        |
| **Fecha**                   | 8 de diciembre de 2026                                                                                                                     |
| **Elaborado por**           | Daniers Alexander Solarte Limas — Practicante de Ingeniería de Software                                                                    |
| **Fuente**                  | Historial del repositorio (Pull Requests y fechas de git), versiones de los documentos de requerimientos y registro de pruebas con el área |
| **Revisado y aprobado por** | Juan Manuel — revisión visual (sin firma)                                                                                                  |

# 1. Introducción

## 1.1 Propósito

Este documento registra cómo se organizó en el tiempo la migración del sistema de compras de Access a la aplicación web ApliCompras: los sprints, lo que se entregó en cada uno, los hitos y la evidencia que lo respalda.

## 1.2 Forma de trabajo

> • Sprints de una a cuatro semanas según el tamaño del bloque de trabajo, con un único responsable de desarrollo (Daniers Alexander Solarte Limas) y revisión visual de Juan Manuel.
>
> • Cada historia o fase se trabaja en su propia rama desde develop y entra por Pull Request con CI en verde (compilación, pruebas y SonarCloud). main solo recibe bloques terminados y aprobados.
>
> • Las reglas de negocio se validan con el área de compras; las respuestas quedan en los documentos de requerimientos (RF) e historias de usuario (HU).
>
> • Horario de práctica: lunes a viernes, 7:30 a.m. a 12:30 p.m.; en la fase de salida a producción se trabajó también por fuera de ese horario.

# 2. Resumen de sprints

| **Sprint** | **Fechas (2026)** | **Objetivo**                                    | **Estado** |
|------------|-------------------|-------------------------------------------------|------------|
| **S0**     | 10 – 31 ago       | Inducción y análisis del sistema Access         | Terminado  |
| **S1**     | 1 – 20 sep        | Arquitectura, repositorio, CI y login           | Terminado  |
| **S2**     | 21 sep – 19 oct   | Requerimientos (RF/HU v1.1 a v1.4) y pantallas  | Terminado  |
| **S3**     | 20 oct – 4 nov    | Compras, anuncios y remesas (fases 0 a 7)       | Terminado  |
| **S4**     | 5 – 15 nov        | Suministros, compras a futuro y vendedores      | Terminado  |
| **S5**     | 16 – 24 nov       | Prueba a mano con el área y versión 1.5         | Terminado  |
| **S6**     | 25 – 30 nov       | Herramientas de carga y decisiones del área     | Terminado  |
| **S7**     | 1 – 4 dic         | Producción, ensayo, pruebas y ajustes del área  | Terminado  |
| **S8**     | 5 – 8 dic         | Ajustes del área, Contabilizado y documentación | Terminado  |
| **S9**     | 9 – 14 dic        | Ensayo final, carga definitiva y entrega        | En curso   |

<img src="img/sprints-y-cronograma/media/image1.png" style="width:6.5in;height:2.57163in" />

*Figura 1. Cronograma del proyecto*

# 3. Detalle de cada sprint

<table>
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="2"><strong>S0 | Inducción y análisis del sistema Access</strong></td>
</tr>
<tr class="even">
<td><strong>Fechas</strong></td>
<td>10 al 31 de agosto de 2026</td>
</tr>
<tr class="odd">
<td><strong>Objetivo</strong></td>
<td>Conocer el sistema AplicCompras en Access, sus pantallas y el trabajo diario de los puntos de compra.</td>
</tr>
<tr class="even">
<td><strong>Épicas / HU</strong></td>
<td>—</td>
</tr>
<tr class="odd">
<td><strong>Entregables</strong></td>
<td><p><strong>•</strong> Recorrido del sistema Access y de sus tablas.</p>
<p><strong>•</strong> Primeras reglas de negocio con el área de compras.</p>
<p><strong>•</strong> Alcance del proyecto y tecnologías.</p></td>
</tr>
<tr class="even">
<td><strong>Evidencia</strong></td>
<td>Documentos de trabajo de la práctica.</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Terminado</td>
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
<td colspan="2"><strong>S1 | Arquitectura, repositorio, CI y login</strong></td>
</tr>
<tr class="even">
<td><strong>Fechas</strong></td>
<td>1 al 20 de septiembre de 2026</td>
</tr>
<tr class="odd">
<td><strong>Objetivo</strong></td>
<td>Dejar la base técnica lista para desarrollar sin pisarse.</td>
</tr>
<tr class="even">
<td><strong>Épicas / HU</strong></td>
<td>E1 (HU-01, HU-08)</td>
</tr>
<tr class="odd">
<td><strong>Entregables</strong></td>
<td><p><strong>•</strong> Monorepo con Angular 22 y Spring Boot 4 (Java 21), PostgreSQL 18 en Docker y Flyway.</p>
<p><strong>•</strong> Ingreso con JWT, roles y usuario administrador inicial.</p>
<p><strong>•</strong> GitHub Actions (frontend y backend) y protección de la rama main.</p></td>
</tr>
<tr class="even">
<td><strong>Evidencia</strong></td>
<td>README inicial; repositorio CafeOccidente2026/Access.</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Terminado</td>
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
<td colspan="2"><strong>S2 | Requerimientos y pantallas</strong></td>
</tr>
<tr class="even">
<td><strong>Fechas</strong></td>
<td>21 de septiembre al 19 de octubre de 2026</td>
</tr>
<tr class="odd">
<td><strong>Objetivo</strong></td>
<td>Levantar las reglas de negocio y reproducir las pantallas de Access.</td>
</tr>
<tr class="even">
<td><strong>Épicas / HU</strong></td>
<td>E1 a E9 (definición)</td>
</tr>
<tr class="odd">
<td><strong>Entregables</strong></td>
<td><p><strong>•</strong> RF v1.2 (9-oct), v1.3 (14-oct) y v1.4 (19-oct); HU v1.1 (19-oct).</p>
<p><strong>•</strong> Trece pantallas maquetadas igual que Access, con textos en JSON.</p>
<p><strong>•</strong> Integración con SonarCloud.</p></td>
</tr>
<tr class="even">
<td><strong>Evidencia</strong></td>
<td>Documentos RF y HU; pantallas en el frontend.</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Terminado</td>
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
<td colspan="2"><strong>S3 | Compras, anuncios y remesas (fases 0 a 7)</strong></td>
</tr>
<tr class="even">
<td><strong>Fechas</strong></td>
<td>20 de octubre al 4 de noviembre de 2026</td>
</tr>
<tr class="odd">
<td><strong>Objetivo</strong></td>
<td>Construir el corazón del sistema: anuncios, compras y salida del café.</td>
</tr>
<tr class="even">
<td><strong>Épicas / HU</strong></td>
<td>E1, E2, E3, E7</td>
</tr>
<tr class="odd">
<td><strong>Entregables</strong></td>
<td><p><strong>•</strong> Registro de Control, anuncios con factor y de pasilla.</p>
<p><strong>•</strong> Compras de café seco, café verde y pasilla con liquidación y factura.</p>
<p><strong>•</strong> Remisión y remesa, compras por fecha (PR #34) y migración de prueba de El Tambo.</p>
<p><strong>•</strong> Paso de las fases 0 a 7 a main el 4 de noviembre (PR #52).</p></td>
</tr>
<tr class="even">
<td><strong>Evidencia</strong></td>
<td>PR #34 a #52.</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Terminado</td>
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
<td colspan="2"><strong>S4 | Suministros, compras a futuro y vendedores</strong></td>
</tr>
<tr class="even">
<td><strong>Fechas</strong></td>
<td>5 al 15 de noviembre de 2026</td>
</tr>
<tr class="odd">
<td><strong>Objetivo</strong></td>
<td>Completar los módulos del punto de compra.</td>
</tr>
<tr class="even">
<td><strong>Épicas / HU</strong></td>
<td>E4, E5, E6</td>
</tr>
<tr class="odd">
<td><strong>Entregables</strong></td>
<td><p><strong>•</strong> Fecha y hora de Colombia en todo el sistema (PR #55).</p>
<p><strong>•</strong> Suministros: caja, cuenta corriente, cheques, empaques y caja menor (PR #57 y #58).</p>
<p><strong>•</strong> Compras a futuro, cupos y vendedores (catalogar terceros, Cupos NESS).</p></td>
</tr>
<tr class="even">
<td><strong>Evidencia</strong></td>
<td>PR #55 a #58 y siguientes.</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Terminado</td>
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
<td colspan="2"><strong>S5 | Prueba a mano con el área y versión 1.5</strong></td>
</tr>
<tr class="even">
<td><strong>Fechas</strong></td>
<td>16 al 24 de noviembre de 2026</td>
</tr>
<tr class="odd">
<td><strong>Objetivo</strong></td>
<td>Validar todo con el área y corregir lo encontrado.</td>
</tr>
<tr class="even">
<td><strong>Épicas / HU</strong></td>
<td>E1 a E9</td>
</tr>
<tr class="odd">
<td><strong>Entregables</strong></td>
<td><p><strong>•</strong> Prueba a mano completa con el área (16 al 23 de noviembre) y correcciones.</p>
<p><strong>•</strong> RF v1.5, HU v1.2, Épicas v1.0 y RNF v1.0.</p>
<p><strong>•</strong> Historial de cambios y manejo por año; pruebas locales de seguridad (ZAP) y carga (k6).</p></td>
</tr>
<tr class="even">
<td><strong>Evidencia</strong></td>
<td>Documentos v1.5 / v1.2 / v1.0.</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Terminado</td>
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
<td colspan="2"><strong>S6 | Herramientas de carga y decisiones del área</strong></td>
</tr>
<tr class="even">
<td><strong>Fechas</strong></td>
<td>25 al 30 de noviembre de 2026</td>
</tr>
<tr class="odd">
<td><strong>Objetivo</strong></td>
<td>Preparar la carga de los datos reales de cada punto.</td>
</tr>
<tr class="even">
<td><strong>Épicas / HU</strong></td>
<td>E3, E7, E9</td>
</tr>
<tr class="odd">
<td><strong>Entregables</strong></td>
<td><p><strong>•</strong> Scripts de carga definitiva, correcciones, foto de la carga y comprobación de la resolución DIAN.</p>
<p><strong>•</strong> Documento de decisiones y anexo 2 para el aval del área.</p>
<p><strong>•</strong> Elección de la región de la nube (30-nov).</p></td>
</tr>
<tr class="even">
<td><strong>Evidencia</strong></td>
<td>Scripts en scripts/; documentos para el aval.</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Terminado</td>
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
<td colspan="2"><strong>S7 | Producción, ensayo, pruebas y ajustes del área</strong></td>
</tr>
<tr class="even">
<td><strong>Fechas</strong></td>
<td>1 al 4 de diciembre de 2026</td>
</tr>
<tr class="odd">
<td><strong>Objetivo</strong></td>
<td>Tener el sistema en la nube, seguro y probado por el área.</td>
</tr>
<tr class="even">
<td><strong>Épicas / HU</strong></td>
<td>E1, E2, E3</td>
</tr>
<tr class="odd">
<td><strong>Entregables</strong></td>
<td><p><strong>•</strong> 1-dic: servidor y base en DigitalOcean, respaldos y prueba de restauración (PR #159 a #162); ensayo de carga de 14 puntos.</p>
<p><strong>•</strong> 2-dic: pruebas en producción: ZAP, IDOR, k6 (20 y 40 usuarios), Lynis y reinicio.</p>
<p><strong>•</strong> 3-dic: entrega al área; marca ApliCompras (#163, #164); Simulador de compra (#172, #173, #176); editar y eliminar usuarios (#174) y agencias permitidas (#175); despliegue (#177).</p>
<p><strong>•</strong> 4-dic: Aplicar todos en anuncios (#178, #179) y acceso de consulta de solo lectura a la base.</p></td>
</tr>
<tr class="even">
<td><strong>Evidencia</strong></td>
<td>PR #159 a #179; informes de ZAP y k6.</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Terminado</td>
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
<td colspan="2"><strong>S8 | Ajustes del área, Contabilizado y documentación</strong></td>
</tr>
<tr class="even">
<td><strong>Fechas</strong></td>
<td>5 al 8 de diciembre de 2026</td>
</tr>
<tr class="odd">
<td><strong>Objetivo</strong></td>
<td>Atender lo que encontró el área en producción y completar la última función de Access.</td>
</tr>
<tr class="even">
<td><strong>Épicas / HU</strong></td>
<td>E2, E3, E7, E8</td>
</tr>
<tr class="odd">
<td><strong>Entregables</strong></td>
<td><p><strong>•</strong> Documentos RF v1.6, HU v1.3, Épicas v1.1, RNF v1.1, diagramas, manual de operación y guía de uso (4-dic).</p>
<p><strong>•</strong> Bloqueos para datos de Access (V39, #180) y un solo respaldo en la carga (#181).</p>
<p><strong>•</strong> 7-dic: anuncio, remisión y archivos de la remesa con las iniciales del punto, como en Access (V40, #182, #183).</p>
<p><strong>•</strong> 7-dic: Contabilizado (RF-29) igual al Access central, comprobado celda por celda con lotes reales (V41, #184 a #187).</p>
<p><strong>•</strong> 8-dic: documentos RF v1.7, HU v1.4, Épicas v1.2, RNF v1.2 y versiones 1.1 de diagramas, manual y guía.</p></td>
</tr>
<tr class="even">
<td><strong>Evidencia</strong></td>
<td>PR #180 a #187; tags v1.0-antes-prefijos y v1.1-antes-contabilizado.</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>Terminado</td>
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
<td colspan="2"><strong>S9 | Ensayo final, carga definitiva y entrega</strong></td>
</tr>
<tr class="even">
<td><strong>Fechas</strong></td>
<td>9 al 14 de diciembre de 2026</td>
</tr>
<tr class="odd">
<td><strong>Objetivo</strong></td>
<td>Entregar el sistema funcionando, con los datos reales y en manos de la empresa.</td>
</tr>
<tr class="even">
<td><strong>Épicas / HU</strong></td>
<td>Todas</td>
</tr>
<tr class="odd">
<td><strong>Entregables</strong></td>
<td><p><strong>•</strong> Ensayo de los puntos que faltan (Ancuya, Buesaco 2, Linares, Pasto Las Lunas y Tunja) y prueba de la limpieza.</p>
<p><strong>•</strong> Códigos contables, % de retención y prefijos que falten, completados por el área.</p>
<p><strong>•</strong> Carga definitiva en la noche del domingo 13 y salida a producción el lunes 14 de diciembre.</p>
<p><strong>•</strong> Repositorio privado y entrega de accesos.</p></td>
</tr>
<tr class="even">
<td><strong>Evidencia</strong></td>
<td>Informe de la carga definitiva.</td>
</tr>
<tr class="odd">
<td><strong>Estado</strong></td>
<td>En curso</td>
</tr>
</tbody>
</table>

# 4. Hitos

| **Fecha**            | **Hito**                                                       |
|----------------------|----------------------------------------------------------------|
| **10-ago-2026**      | Inicio de la práctica y del proyecto.                          |
| **19-oct-2026**      | RF v1.4 e HU v1.1.                                             |
| **4-nov-2026**       | Fases 0 a 7 en main.                                           |
| **16 a 23-nov-2026** | Prueba a mano completa con el área.                            |
| **1-dic-2026**       | Producción en DigitalOcean y ensayo de carga.                  |
| **3-dic-2026**       | El área empieza a probar en producción.                        |
| **7-dic-2026**       | Iniciales del punto y Contabilizado en producción (V40 y V41). |
| **13-dic-2026**      | Carga definitiva (noche).                                      |
| **14-dic-2026**      | Salida a producción: los puntos trabajan solo en la web.       |

# 5. Control de cambios

| **Versión** | **Cambio**                                                                                                                       |
|-------------|----------------------------------------------------------------------------------------------------------------------------------|
| **1.0**     | Versión inicial (4 de diciembre de 2026).                                                                                        |
| **1.1**     | 8 de diciembre de 2026: S8 con los ajustes del área y el Contabilizado; nuevo S9; la carga pasa al 13-dic y la salida al 14-dic. |
