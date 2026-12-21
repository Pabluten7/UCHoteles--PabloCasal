# UCHoteles – Informe de la Práctica 3

**Procesos de la Ingeniería del Software** · 4º Grado en Ingeniería Informática · Universidad de Cantabria · Curso 2026-27

Diseño de una aplicación multicapa basada en componentes: **arquitectura, diseño detallado y plan de pruebas** (práctica 3.1), e implementación de las capas de **negocio** (práctica 3.2), **persistencia** (práctica 3.3) y **presentación web** (práctica 3.4), y **seguridad** (práctica 3.5).

> Documento generado con `docs/generar_informe.py` a partir de `3.1-supuestos.md`, `3.1-arquitectura.md`, `3.1-diseno-detallado.md`, `3.1-plan-pruebas.md`, `3.2-implementacion.md`, `3.3-persistencia.md`, `3.4-web.md` y `3.5-seguridad.md`. Si se cambia uno de ellos, se vuelve a generar. Los diagramas son las imágenes exportadas del modelo StarUML `docs/modelo/UCHoteles-diseno.mdj`.

## Índice

1. Resumen del análisis de la especificación
2. Supuestos
3. Arquitectura
4. Diseño detallado y comprobación de los casos de uso
5. Plan de pruebas
6. Implementación de la capa de negocio (práctica 3.2)
7. Capa de persistencia con JPA (práctica 3.3)
8. Capa de presentación web (práctica 3.4)
9. Seguridad (práctica 3.5)

---

## 1. Resumen del análisis de la especificación

El análisis completo está en `docs/3.1-analisis-especificacion.md`.

**Sistema.** UCHoteles gestiona la reserva de habitaciones de una cadena hotelera desde una web. Cualquier usuario puede reservar y gestionar sus reservas. Los gerentes, además, gestionan los hoteles. La aplicación móvil no forma parte de la práctica.

**Actores.** *Usuario* y *Gerente Hotel*. El gerente especializa al usuario.

**Casos de uso.**

| Id | Caso de uso | Actor | Relaciones |
|---|---|---|---|
| CU-01 | Buscar hotel por nombre | Usuario | Especializa *Buscar hotel* |
| CU-02 | Buscar hotel por localidad | Usuario | Especializa *Buscar hotel* |
| CU-03 | Reservar | Usuario | «include» Buscar hotel |
| CU-04 | Consultar reserva | Usuario | — |
| CU-05 | Cancelar reserva | Usuario | «include» Consultar reserva |
| CU-06 | Consultar hotel | Gerente | — |
| CU-07 | Consultar reservas por hotel | Gerente | «include» Consultar hotel |
| CU-08 | Modificar habitaciones disponibles | Gerente | «include» Consultar hotel |
| CU-09 | Añadir tipo de habitación en hotel | Gerente | «include» Consultar hotel |
| CU-10 | Eliminar tipo de habitación en hotel | Gerente | «include» Consultar hotel |

**Dominio (Figura 1 de la especificación).** Clases `Hotel`, `Habitacion` (tipo de habitación de un hotel), `Reserva`, la clase asociación `ReservaTipoHabitacion`, `DatosCliente` y `DatosPago`. Enumeraciones `Categoria`, `TipoHabitacion` y `TipoTarjeta`.

**Despliegue (Figura 5 de la especificación).** Un único `UCHoteles.ear`, en GlassFish, con `UCHotelesWeb.war`, `UCHotelesBusiness.jar`, `UCHotelesDAO.jar` y `UCHotelesCommon.jar`. Los datos se guardan en MySQL Server.

**Puntos abiertos.** La especificación deja 13 dudas: tipos de los atributos, multiplicidades, cálculo de disponibilidad por fechas, bloqueo de 10 minutos, fórmula del importe, discrepancias con la interfaz propuesta, etc. Se resuelven con los supuestos de la sección 2.


---

## 2. Supuestos

La especificación (`ps-2627-p3-especificacion.pdf` y `UCHoteles.mdj`) deja varios puntos abiertos. Están recogidos en la sección 7 de `3.1-analisis-especificacion.md`. Este documento fija cómo se resuelven en el diseño. Cada supuesto indica de qué duda del análisis procede.

Todos estos supuestos se reflejan en la arquitectura (`3.1-arquitectura.md`), el diseño detallado y el plan de pruebas.

---

### 2.1 Supuestos principales

#### S1. Habitaciones libres en unas fechas (duda 3)

`Habitacion.disponibles` es el número total de habitaciones de ese tipo que el hotel ofrece. Las **habitaciones libres** de un tipo para unas fechas se calculan así:

> libres(tipo, entrada, salida) = `disponibles` − Σ `numHabitaciones` de ese tipo en las reservas del hotel cuyas fechas **se solapan** con [entrada, salida)

- Dos estancias se solapan si `entrada1 < salida2` y `entrada2 < salida1`. El día de salida no cuenta como noche ocupada, así que una reserva que sale el día 10 no choca con otra que entra el día 10.
- El cálculo es lógica de negocio. Lo hace la capa de negocio con los datos que le da la capa DAO. La capa DAO solo hace consultas simples.
- Si todos los tipos del hotel tienen 0 libres, se muestra "No hay disponibilidad, pruebe otras fechas" (CU-03, 4a).

#### S2. Bloqueo de 10 minutos (duda 4)

- La selección de habitaciones la guarda un **componente de negocio con estado**. Cada cliente tiene su propia instancia mientras dura el proceso de reserva.
- En el paso 7 de CU-03 el componente comprueba que hay habitaciones suficientes, guarda la selección y anota la hora. **Esa selección retenida es el bloqueo.**
- **La reserva solo se guarda en la base de datos cuando el cliente confirma** (paso 10). Antes de guardarla se vuelve a comprobar la disponibilidad.
- Si pasan más de 10 minutos entre la selección y la confirmación, la selección caduca y el cliente tiene que volver a seleccionar. La especificación no da texto para este caso, así que se usa "Tiempo de bloqueo agotado, vuelva a seleccionar las habitaciones".
- **Limitación aceptada:** no se reservan las habitaciones en la base de datos durante esos 10 minutos. Otro cliente podría ocuparlas antes de la confirmación. En ese caso, la comprobación final lo detecta y se muestra "Habitación de tipo XXXX no disponible". Un bloqueo temporal real queda fuera del alcance de la práctica y se deja indicado como supuesto.

#### S3. Importe de la reserva (duda 5)

`/importe` es un atributo derivado:

> importe = Σ (`precioPorNoche` × `numHabitaciones` × noches), sumando cada tipo de habitación de la reserva

- noches = número de días entre `fechaEntrada` y `fechaSalida`.
- Se usa el precio por noche vigente en el momento de reservar.

---

### 2.2 Supuestos menores

| Nº | Duda | Supuesto |
|---|---|---|
| S4 | 1. Tipos de los atributos | Se fijan en el diseño detallado. En la arquitectura se usan tipos independientes de la tecnología (`String`, `Integer`, `Real`, `Boolean`, `Date`) y las clases del dominio. |
| S5 | 2. Multiplicidades que faltan | Donde el modelo no indica multiplicidad se toma **1**. Se revisan todas en el diseño detallado. |
| S6 | — (CU-03) | Fechas válidas: `fechaEntrada` no es anterior a hoy y `fechaSalida` es posterior a `fechaEntrada` (al menos 1 noche). |
| S7 | — (CU-03, paso 10) | El identificador único de la reserva es un número que genera el sistema al guardarla. |
| S8 | 6. Datos del cliente | Manda el modelo de dominio: `DatosCliente` (dni, nombre, primer y segundo apellido, email) y `DatosPago` (tipo de tarjeta, número, cvc, mes y año de caducidad). La interfaz de la página 7 es solo una propuesta. No se valida la tarjeta contra ningún sistema externo. |
| S9 | 7. Interfaz propuesta | No se incluye el tipo «Triple» (no está en `TipoHabitacion`) ni la opción *Modificar Reserva* (no hay caso de uso). La pantalla de reservas pide **id y DNI**, como dice CU-04. La lista de hoteles muestra **nombre, categoría y dirección**, como dicen CU-01 y CU-02. |
| S10 | 8. Nombres de casos de uso | Se usan los nombres del texto de la especificación. Los del diagrama se tratan como alias. |
| S11 | 9. Mensajes sin texto | Para CU-08 (7a) y CU-10 (5a) se usa el mensaje "Operación no válida", acompañado del motivo. |
| S12 | 10. Búsqueda por nombre | La búsqueda es exacta. El nombre del hotel es único y lo identifica. La búsqueda por localidad también es exacta. |
| S13 | 11. Gerente y hotel | No se restringe qué hotel gestiona cada gerente: cualquier gerente puede gestionar todos. El control de acceso se define en la práctica 3.5. |
| S14 | 12. Eliminar un tipo con reservas | No se puede eliminar un tipo de habitación si **alguna reserva** lo incluye. Así ninguna reserva guardada queda apuntando a un tipo que ya no existe. En ese caso se muestra el error de CU-10 (5a). |
| S15 | — (CU-08) | Al modificar: el precio por noche tiene que ser mayor que 0 y `disponibles` no puede ser negativo. Si no se cumple, se muestra el error de CU-08 (7a). |
| S16 | — (CU-09) | No se puede añadir un tipo que ya existe en el hotel. Los datos tienen que cumplir lo mismo que en S15. Si no, se muestra un error de operación no válida. |
| S17 | — (CU-05) | La cancelación se permite si faltan **2 días o más** para la fecha de entrada (hoy ≤ `fechaEntrada` − 2 días). Si faltan menos, se muestra "Límite de cancelación de reserva sobrepasado". |
| S18 | — (CU-07) | Las reservas de un hotel se ordenan por `fechaEntrada` ascendente. |
| S19 | 13. Elementos sobrantes del `.mdj` | Se toman como válidas las figuras del PDF. *Login* y *Gestión de acceso* se tratan en la práctica 3.5. |
| S20 | — (todos) | "Error en acceso a datos" se muestra ante cualquier fallo de la capa de persistencia. |

---

## 3. Arquitectura

Arquitectura de **tres capas basada en componentes** e **independiente de la tecnología**. El diagrama de componentes sigue UML 2 estándar: cada componente muestra sus **interfaces proporcionadas** (círculo) y **requeridas** (semicírculo), y todas las interfaces están especificadas por completo (operaciones, parámetros, retorno y excepciones).

Parte de `3.1-analisis-especificacion.md` y de los supuestos de `3.1-supuestos.md` (S1–S20).

Diagramas: modelo StarUML `docs/modelo/UCHoteles-diseno.mdj`, con sus imágenes exportadas en `docs/diagramas/`.

| Diagrama del modelo | Imagen | Contenido |
|---|---|---|
| *1. Arquitectura - Componentes* | `3.1-componentes.png` | Componentes de las tres capas con sus interfaces proporcionadas y requeridas |
| *2. Arquitectura - Interfaces* | `3.1-interfaces.png` | Interfaces completamente especificadas, tipo de datos `DisponibilidadHabitacion` y excepciones |

---

### 3.1 Visión general

| Capa | Componentes | Responsabilidad |
|---|---|---|
| Presentación | `VistaUsuario`, `VistaGerente` | Interacción con cada actor: recoger datos, invocar operaciones de negocio y mostrar resultados y mensajes de error. Sin lógica de negocio. |
| Negocio | `GestionHoteles`, `ProcesoReserva`, `GestionReservas` | Reglas de negocio: búsqueda de hoteles, cálculo de habitaciones libres e importe, bloqueo de la selección, validaciones, cancelación con límite de 2 días y gestión de tipos de habitación. |
| Acceso a datos (DAO) | `HotelesDAO`, `ReservasDAO` | Persistencia de las entidades raíz del dominio: CRUD completo y consultas simples. **Sin lógica de negocio.** |

Reglas de dependencia:

- Cada capa solo usa la capa inmediatamente inferior y solo a través de sus interfaces. La presentación nunca accede a la capa DAO.
- Las clases del dominio (`Hotel`, `Habitacion`, `Reserva`, `ReservaTipoHabitacion`, `DatosCliente`, `DatosPago` y las enumeraciones) son los datos que viajan entre capas. Lo mismo ocurre con el tipo `DisponibilidadHabitacion` y las excepciones del apartado «Tipos usados por las interfaces».

---

### 3.2 Diagrama de componentes

![Figura 1. Arquitectura de 3 capas: diagrama de componentes](diagramas/3.1-componentes.png)

Cada capa es un paquete: *Presentación* (`VistaUsuario`, `VistaGerente`), *Negocio* (`ProcesoReserva`, `GestionReservas`, `GestionHoteles`) y *Acceso a datos* (`ReservasDAO`, `HotelesDAO`). Entre presentación y negocio están las interfaces de negocio, y entre negocio y DAO, las interfaces DAO.

Cómo se lee: la línea de un componente a un círculo es una **interfaz proporcionada** (realización, *lollipop*). La línea de un componente que acaba en el semicírculo que abraza ese círculo es una **interfaz requerida** (dependencia de uso, *socket*). Es la notación UML 2 de ensamblaje *ball-and-socket*. Los componentes de cada capa están ordenados para cruzar el menor número de líneas. Entre negocio y DAO quedan 3 cruces, que es el mínimo posible: los tres componentes de negocio necesitan las dos interfaces DAO.

#### 3.2.1 Componentes, interfaces proporcionadas y requeridas

| Capa | Componente | Proporciona | Requiere | Notas |
|---|---|---|---|---|
| Presentación | **VistaUsuario** | — | `IConsultaHoteles`, `IRealizarReserva`, `IGestionReservas` | CU-01 a CU-05. |
| Presentación | **VistaGerente** | — | `IConsultaHoteles`, `IConsultaReservasHotel`, `IGestionHoteles` | CU-06 a CU-10. El gerente especializa al usuario, así que también puede usar `VistaUsuario`. |
| Negocio | **GestionHoteles** | `IConsultaHoteles`, `IGestionHoteles` | `IHotelesDAO`, `IReservasDAO` | Sin estado. Necesita `IReservasDAO` para comprobar S14 (no eliminar un tipo con reservas). |
| Negocio | **ProcesoReserva** | `IRealizarReserva` | `IHotelesDAO`, `IReservasDAO` | **Con estado**: una instancia por cliente durante el proceso de reserva. Guarda el hotel, las fechas, la selección y la hora en que se seleccionó (bloqueo de 10 min, S2). Calcula libres (S1) e importe (S3). |
| Negocio | **GestionReservas** | `IGestionReservas`, `IConsultaReservasHotel` | `IReservasDAO`, `IHotelesDAO` | Sin estado. Comprueba el DNI y el límite de cancelación (S17). Ordena las reservas por fecha de entrada (S18). |
| DAO | **HotelesDAO** | `IHotelesDAO` | — | Persiste `Hotel` junto con sus `Habitacion` (tipos de habitación). |
| DAO | **ReservasDAO** | `IReservasDAO` | — | Persiste `Reserva` junto con sus `ReservaTipoHabitacion`, `DatosCliente` y `DatosPago`. |

#### 3.2.2 Decisiones de diseño

1. **Un DAO por entidad raíz.** `Habitacion` solo existe dentro de un `Hotel`: una `Habitacion` es un tipo de habitación de un hotel. Por eso se guarda y se modifica a través de `IHotelesDAO` (`modificaHotel`). Del mismo modo, `ReservaTipoHabitacion`, `DatosCliente` y `DatosPago` solo existen dentro de una `Reserva` y se guardan con `IReservasDAO`. Así no hay DAO sin responsabilidad propia ni operaciones repetidas.
2. **Interfaces de negocio separadas por responsabilidad y actor**, sin repetir operaciones: consulta de hoteles (la usan ambos actores), gestión de hoteles (gerente), proceso de reserva (usuario), gestión de una reserva (usuario) y reservas de un hotel (gerente).
3. **Componente con estado para reservar** (S2). La reserva no se guarda hasta `confirmarReserva`. Antes de guardarla se vuelve a comprobar la disponibilidad.
4. **El cálculo de habitaciones libres es lógica de negocio** (S1). Lo hace `ProcesoReserva` con `IReservasDAO.reservasPorHotel`, que es una consulta simple. Ninguna operación DAO calcula disponibilidad ni filtra por solapamiento de fechas.
5. **Cómo se señalan los errores.** Si una consulta no encuentra nada, devuelve vacío: `[0..1]` sin valor o `[*]` vacía. Si se incumple una regla de negocio o falla la persistencia, la operación lanza una excepción (apartado «Tipos usados por las interfaces»). La presentación traduce cada caso al mensaje literal de la especificación (apartado «Trazabilidad»).

**Revisión (17-dic-2026).** Se mantienen sin cambios estas cuatro decisiones:

- un DAO por entidad raíz, sin `HabitacionesDAO` (decisión 1);
- las consultas sin resultado devuelven vacío y los errores son 6 excepciones (decisión 5 y apartado «Tipos usados por las interfaces»);
- los textos "Operación no válida" y "Tiempo de bloqueo agotado…" (supuestos S11 y S2);
- no se puede eliminar un tipo de habitación si tiene reservas (S14).

#### 3.2.3 Correcciones respecto al diseño inicial (feedback de la profesora)

| Problema señalado | Cómo queda resuelto |
|---|---|
| Aparecían elementos de tecnología (EntityManager, ManagedBeans, tipo de bean) | No aparece ningún elemento de Jakarta EE. Componentes, interfaces y tipos son independientes de la tecnología. Se usan tipos UML (`String`, `Integer`, `Real`, `Date`) y clases del dominio. |
| DAO sin CRUD completo | `IHotelesDAO` e `IReservasDAO` tienen crear, modificar, eliminar, buscar por id y listar todos, además de consultas simples (`hotelPorNombre`, `hotelesPorLocalidad`, `reservasPorHotel`). |
| `elimina` no devolvía nada | `eliminaHotel` y `eliminaReserva` devuelven la entidad eliminada. |
| Lógica de negocio en el DAO (`habitacionesReservadas`) | Se elimina de la capa DAO. El cálculo de habitaciones reservadas y libres pasa a `ProcesoReserva` (negocio). |
| Interfaces duplicadas | Cada operación está en una sola interfaz. Cada interfaz la proporciona un solo componente. |
| Interfaces de negocio sin operaciones | Las cinco interfaces de negocio están especificadas por completo (apartado «Especificación de las interfaces»). |

---

### 3.3 Especificación de las interfaces

![Figura 2. Interfaces completamente especificadas, tipo de datos y excepciones](diagramas/3.1-interfaces.png)

Notación: `T [0..1]` significa que la operación puede no devolver valor (no encontrado), `T [*]` es una colección que puede estar vacía y `T [1..*]` es una colección con al menos un elemento.

#### 3.3.1 Capa de negocio

##### IConsultaHoteles (proporcionada por GestionHoteles)

| Operación | Descripción | Excepciones | CU |
|---|---|---|---|
| `hotelPorNombre(nombre : String) : Hotel [0..1]` | Devuelve el hotel con ese nombre (búsqueda exacta, S12), con sus tipos de habitación. Sin valor si no existe. | `AccesoDatosException` | CU-01, CU-06 |
| `hotelesPorLocalidad(localidad : String) : Hotel [*]` | Devuelve los hoteles de esa localidad. Vacía si no hay ninguno. | `AccesoDatosException` | CU-02 |

##### IGestionHoteles (proporcionada por GestionHoteles)

| Operación | Descripción | Excepciones | CU |
|---|---|---|---|
| `anhadirTipoHabitacion(nombreHotel : String, habitacion : Habitacion) : Hotel` | Añade al hotel un nuevo tipo de habitación (tipo, precio por noche, disponibles). Devuelve el hotel actualizado. | `OperacionNoValidaException` (hotel inexistente, tipo ya existente o datos no válidos; S15 y S16), `AccesoDatosException` | CU-09 |
| `modificarHabitaciones(nombreHotel : String, habitaciones : Habitacion [1..*]) : Hotel` | Modifica el precio por noche y/o las disponibles de uno o varios tipos ya existentes. Devuelve el hotel con los datos modificados. | `OperacionNoValidaException` (hotel o tipo inexistente, o datos no válidos; S15), `AccesoDatosException` | CU-08 |
| `eliminarTipoHabitacion(nombreHotel : String, tipo : TipoHabitacion) : Hotel` | Elimina ese tipo de habitación del hotel. Devuelve el hotel actualizado. | `OperacionNoValidaException` (hotel o tipo inexistente, o el tipo tiene reservas; S14), `AccesoDatosException` | CU-10 |

##### IRealizarReserva (proporcionada por ProcesoReserva, con estado)

Las operaciones se invocan en este orden: `consultarDisponibilidad` → `seleccionarHabitaciones` → `confirmarReserva`.

| Operación | Descripción | Excepciones | CU |
|---|---|---|---|
| `consultarDisponibilidad(nombreHotel : String, fechaEntrada : Date, fechaSalida : Date) : DisponibilidadHabitacion [*]` | Comprueba las fechas (S6). Calcula las habitaciones libres de cada tipo del hotel en esas fechas (S1) y devuelve los tipos con al menos una libre (tipo, libres, precio por noche). Guarda el hotel y las fechas en el estado del componente. Vacía si no hay disponibilidad. | `OperacionNoValidaException` (fechas no válidas o hotel inexistente), `AccesoDatosException` | CU-03 (pasos 3-4) |
| `seleccionarHabitaciones(seleccion : ReservaTipoHabitacion [1..*]) : Real` | Recibe el número de habitaciones que se quieren de cada tipo. Vuelve a calcular las libres y comprueba que hay suficientes. Si las hay, guarda la selección y la hora (bloqueo, S2) y devuelve el importe total (S3). | `HabitacionNoDisponibleException` (indica el tipo), `OperacionNoValidaException` (sin consulta previa o selección vacía), `AccesoDatosException` | CU-03 (pasos 5-8) |
| `confirmarReserva(cliente : DatosCliente, pago : DatosPago) : Integer` | Si no han pasado 10 minutos desde la selección, vuelve a comprobar la disponibilidad, crea y guarda la reserva con su importe y devuelve su identificador único (S7). Después vacía el estado. | `BloqueoCaducadoException`, `HabitacionNoDisponibleException`, `OperacionNoValidaException` (sin selección previa), `AccesoDatosException` | CU-03 (pasos 9-10) |

##### IGestionReservas (proporcionada por GestionReservas)

| Operación | Descripción | Excepciones | CU |
|---|---|---|---|
| `consultarReserva(idReserva : Integer, dni : String) : Reserva [0..1]` | Devuelve la reserva con ese id si es del cliente con ese DNI. Sin valor si no existe. | `ReservaNoAccesibleException` (no es de ese DNI), `AccesoDatosException` | CU-04 |
| `cancelarReserva(idReserva : Integer, dni : String) : Reserva [0..1]` | Comprueba lo mismo que `consultarReserva` y el límite de 2 días (S17). Elimina la reserva y la devuelve. Sin valor si no existe. | `ReservaNoAccesibleException`, `LimiteCancelacionException`, `AccesoDatosException` | CU-05 |

##### IConsultaReservasHotel (proporcionada por GestionReservas)

| Operación | Descripción | Excepciones | CU |
|---|---|---|---|
| `reservasHotel(nombreHotel : String) : Reserva [*] {ordered}` | Devuelve las reservas del hotel ordenadas por fecha de entrada ascendente (S18). Vacía si no tiene reservas. | `AccesoDatosException` | CU-07 |

#### 3.3.2 Capa DAO

Las operaciones DAO solo guardan y recuperan datos. Todas pueden lanzar `AccesoDatosException` si falla la persistencia.

##### IHotelesDAO (proporcionada por HotelesDAO)

| Operación | Descripción |
|---|---|
| `creaHotel(hotel : Hotel) : Hotel` | Guarda un hotel nuevo, con sus tipos de habitación. Devuelve el hotel guardado (con su id). |
| `modificaHotel(hotel : Hotel) : Hotel` | Guarda los cambios del hotel, incluidos los tipos de habitación que se han añadido, modificado o eliminado. Devuelve el hotel actualizado. |
| `eliminaHotel(hotel : Hotel) : Hotel` | Elimina el hotel. Devuelve el hotel eliminado. |
| `hotelPorId(id : Integer) : Hotel [0..1]` | Busca un hotel por su id. |
| `hotelPorNombre(nombre : String) : Hotel [0..1]` | Busca un hotel por su nombre exacto. |
| `hotelesPorLocalidad(localidad : String) : Hotel [*]` | Hoteles de una localidad. |
| `hoteles() : Hotel [*]` | Todos los hoteles. |

##### IReservasDAO (proporcionada por ReservasDAO)

| Operación | Descripción |
|---|---|
| `creaReserva(reserva : Reserva) : Reserva` | Guarda una reserva nueva, con sus tipos de habitación, datos del cliente y datos de pago. Devuelve la reserva guardada con su id único. |
| `modificaReserva(reserva : Reserva) : Reserva` | Guarda los cambios de una reserva. Devuelve la reserva actualizada. |
| `eliminaReserva(reserva : Reserva) : Reserva` | Elimina la reserva. Devuelve la reserva eliminada. |
| `reservaPorId(id : Integer) : Reserva [0..1]` | Busca una reserva por su id. |
| `reservasPorHotel(hotel : Hotel) : Reserva [*]` | Todas las reservas de un hotel, sin filtrar por fechas. |
| `reservas() : Reserva [*]` | Todas las reservas. |

`modificaReserva`, `eliminaHotel`, `hotelPorId`, `hoteles` y `reservas` no los usa ningún caso de uso de la 3.1. Se incluyen para que el CRUD esté completo, como pidió la profesora, y para que los componentes DAO sean reutilizables.

---

### 3.4 Tipos usados por las interfaces

Aparecen en la Figura 2.

- **Clases del dominio** (Figura 1 de la especificación): `Hotel`, `Habitacion`, `Reserva`, `ReservaTipoHabitacion`, `DatosCliente`, `DatosPago`, `Categoria`, `TipoHabitacion` y `TipoTarjeta`. El diseño detallado les añade lo que falta: tipos de atributos, multiplicidades, navegabilidad e identificadores. Por ejemplo, el `id` de `Hotel` que usa `hotelPorId`.
- **`DisponibilidadHabitacion`** (tipo de datos nuevo): `habitacion : Habitacion` (tipo y precio por noche) y `libres : Integer` (libres en las fechas consultadas). Hace falta porque "libres" depende de las fechas y no se puede guardar en `Habitacion` (S1).
- **Excepciones:**

| Excepción | Cuándo se lanza |
|---|---|
| `AccesoDatosException` | Fallo al acceder a los datos (S20). |
| `OperacionNoValidaException` (`motivo : String`) | Datos o estado no válidos: S6, S14, S15 y S16, o un orden incorrecto en el proceso de reserva. |
| `HabitacionNoDisponibleException` (`tipo : TipoHabitacion`) | No hay suficientes habitaciones libres del tipo indicado. |
| `BloqueoCaducadoException` | Han pasado más de 10 minutos entre la selección y la confirmación (S2). |
| `ReservaNoAccesibleException` | La reserva existe pero no es del DNI indicado. |
| `LimiteCancelacionException` | Faltan menos de 2 días para la fecha de entrada (S17). |

---

### 3.5 Correspondencia con el despliegue (Figura 5)

La especificación fija los artefactos de despliegue. Los componentes se reparten así:

| Artefacto | Contenido |
|---|---|
| `UCHotelesWeb.war` | `VistaUsuario`, `VistaGerente` |
| `UCHotelesBusiness.jar` | `GestionHoteles`, `ProcesoReserva`, `GestionReservas` |
| `UCHotelesDAO.jar` | `HotelesDAO`, `ReservasDAO` |
| `UCHotelesCommon.jar` | Todas las interfaces (de negocio y DAO), las clases del dominio, `DisponibilidadHabitacion` y las excepciones |
| `UCHoteles.ear` | Los cuatro anteriores |

---

### 3.6 Trazabilidad: casos de uso → componentes y operaciones

| CU | Presentación | Operación de negocio | Operaciones DAO | Errores (mensaje de la especificación ← cómo se detecta) |
|---|---|---|---|---|
| **CU-01** Buscar hotel por nombre | VistaUsuario | `IConsultaHoteles.hotelPorNombre` | `IHotelesDAO.hotelPorNombre` | "Hotel no encontrado" ← sin valor · "Error en acceso a datos" ← `AccesoDatosException` |
| **CU-02** Buscar hotel por localidad | VistaUsuario | `IConsultaHoteles.hotelesPorLocalidad` | `IHotelesDAO.hotelesPorLocalidad` | "No existen hoteles para esa localidad" ← lista vacía · "Error en acceso a datos" ← `AccesoDatosException` |
| **CU-03** Reservar | VistaUsuario | CU-01/CU-02, y después `IRealizarReserva.consultarDisponibilidad` → `seleccionarHabitaciones` → `confirmarReserva` | `IHotelesDAO.hotelPorNombre`, `IReservasDAO.reservasPorHotel` (cálculo de libres en las tres operaciones), `IReservasDAO.creaReserva` | 4a "No hay disponibilidad, pruebe otras fechas" ← lista vacía · 7a "Habitación de tipo XXXX no disponible" ← `HabitacionNoDisponibleException(tipo)` · 4b/7b/10b "Error en acceso a datos" ← `AccesoDatosException` · caducidad ← `BloqueoCaducadoException` (S2) |
| **CU-04** Consultar reserva | VistaUsuario | `IGestionReservas.consultarReserva` | `IReservasDAO.reservaPorId` | "No existe reserva" ← sin valor · "Reserva no accesible" ← `ReservaNoAccesibleException` · "Error en acceso a datos" ← `AccesoDatosException` |
| **CU-05** Cancelar reserva | VistaUsuario | CU-04, y después `IGestionReservas.cancelarReserva` | `IReservasDAO.reservaPorId`, `IReservasDAO.eliminaReserva` | "Límite de cancelación de reserva sobrepasado" ← `LimiteCancelacionException` · "Error en acceso a datos" ← `AccesoDatosException` |
| **CU-06** Consultar hotel | VistaGerente | `IConsultaHoteles.hotelPorNombre` | `IHotelesDAO.hotelPorNombre` | "Hotel no encontrado" ← sin valor · "Error en acceso a datos" ← `AccesoDatosException` |
| **CU-07** Consultar reservas por hotel | VistaGerente | CU-06, y después `IConsultaReservasHotel.reservasHotel` | `IHotelesDAO.hotelPorNombre`, `IReservasDAO.reservasPorHotel` | "No hay reservas" ← lista vacía · "Error en acceso a datos" ← `AccesoDatosException` |
| **CU-08** Modificar habitaciones disponibles | VistaGerente | CU-06, y después `IGestionHoteles.modificarHabitaciones` | `IHotelesDAO.hotelPorNombre`, `IHotelesDAO.modificaHotel` | 7a "Operación no válida" (S11) ← `OperacionNoValidaException` · 6b "Error en acceso a datos" ← `AccesoDatosException` |
| **CU-09** Añadir tipo de habitación en hotel | VistaGerente | CU-06, y después `IGestionHoteles.anhadirTipoHabitacion` | `IHotelesDAO.hotelPorNombre`, `IHotelesDAO.modificaHotel` | 7a "Error en acceso a datos" ← `AccesoDatosException` · tipo repetido o datos no válidos ← `OperacionNoValidaException` (S16) |
| **CU-10** Eliminar tipo de habitación en hotel | VistaGerente | CU-06, y después `IGestionHoteles.eliminarTipoHabitacion` | `IHotelesDAO.hotelPorNombre`, `IReservasDAO.reservasPorHotel` (S14), `IHotelesDAO.modificaHotel` | 5a "Operación no válida" (S11) ← `OperacionNoValidaException` · fallo de datos ← `AccesoDatosException` |

Los 10 casos de uso tienen soporte. Cada operación de negocio la usa al menos un caso de uso. Todas las operaciones DAO que usa el negocio están en las interfaces DAO.

---

### 3.7 Modelo y diagramas

- **Modelo StarUML:** `docs/modelo/UCHoteles-diseno.mdj`. Se abre con StarUML (*File > Open*). Contiene los paquetes *Arquitectura* (con un subpaquete por capa: *Presentación*, *Negocio* y *Acceso a datos*), *Dominio* y *Excepciones* y los diagramas *1. Arquitectura - Componentes*, *2. Arquitectura - Interfaces* y *3. Diseño detallado*. Las operaciones incluyen sus excepciones (*raisedExceptions*).
- **Generación:** el modelo lo crea `docs/modelo/generar_mdj.py` a partir de esta especificación. Si se cambia el diseño, se modifica el script y se vuelve a ejecutar.
- **Imágenes:** se exportan con StarUML (`StarUML.exe image docs/modelo/UCHoteles-diseno.mdj -f png`) a `docs/diagramas/`.

---

## 4. Diseño detallado y comprobación de los casos de uso

Paso 3 del enunciado: el diagrama de clases **refina el modelo de dominio** de la especificación (Figura 1). Revisa multiplicidades y tipos, navegabilidad, tipos de agregación, clases y tipos de datos nuevos, e identificadores. Paso 4: se comprueba que la arquitectura y el diseño detallado juntos dan soporte a los 10 casos de uso.

El diseño es **independiente de la tecnología**. Los tipos son tipos UML (`String`, `Integer`, `Real`, `Boolean`) más `Date` para las fechas. Los nombres coinciden con los de `3.1-arquitectura.md`, y las referencias S1–S20 remiten a `3.1-supuestos.md`.

Diagrama *3. Diseño detallado* del modelo StarUML `docs/modelo/UCHoteles-diseno.mdj` (Figura 3). Las excepciones están en la Figura 2 de la arquitectura.

![Figura 3. Diseño detallado: diagrama de clases](diagramas/3.1-diseno-detallado.png)

---

### 4.1 Clases

Todos los atributos son privados, como en el modelo de dominio. Las clases persistentes tienen un identificador `id : Integer {id}`, que el sistema genera al guardarlas.

#### Hotel

| Atributo / operación | Tipo | Notas |
|---|---|---|
| `id` | `Integer {id}` | **Nuevo.** Lo usa `IHotelesDAO.hotelPorId`. |
| `nombre` | `String {unique}` | Identifica el hotel en las búsquedas (S12). |
| `direccion` | `String` | |
| `localidad` | `String` | |
| `categoria` | `Categoria` | En el dominio era una asociación con la enumeración. Pasa a ser un atributo. |
| `habitacionDeTipo(tipo : TipoHabitacion) : Habitacion [0..1]` | — | **Nueva.** Devuelve el tipo de habitación del hotel que corresponde a ese `tipo`. La usan CU-03 y CU-08 a CU-10. |

#### Habitacion (tipo de habitación de un hotel)

| Atributo | Tipo | Notas |
|---|---|---|
| `id` | `Integer {id}` | **Nuevo.** |
| `tipo` | `TipoHabitacion` | Navegable hacia la enumeración. Pasa a ser un atributo. Es único dentro de su hotel (S16). |
| `precioPorNoche` | `Real` | Mayor que 0 (S15). |
| `disponibles` | `Integer` | Total de habitaciones de ese tipo, sin tener en cuenta fechas. Mayor o igual que 0 (S15). |

#### Reserva

| Atributo / operación | Tipo | Notas |
|---|---|---|
| `id` | `Integer {id}` | Identificador único que se muestra al usuario (S7). |
| `fechaEntrada` | `Date` | |
| `fechaSalida` | `Date` | Posterior a `fechaEntrada` (S6). |
| `/importe` | `Real` | **Derivado**: Σ (`numHabitaciones` × `precioPorNoche`) de cada `ReservaTipoHabitacion` × `numNoches()` (S3). |
| `numNoches() : Integer` | — | **Nueva.** Días entre `fechaEntrada` y `fechaSalida`. |

#### ReservaTipoHabitacion

En el dominio era una **clase asociación**. Pasa a ser una **clase normal**, parte de la `Reserva` (composición) y con una asociación hacia la `Habitacion` que reserva. Así se puede navegar desde la reserva sin depender de cómo se implemente una clase asociación.

| Atributo | Tipo | Notas |
|---|---|---|
| `id` | `Integer {id}` | **Nuevo.** |
| `numHabitaciones` | `Integer` | Mayor o igual que 1. |
| `precioPorNoche` | `Real` | **Nuevo.** Guarda el precio por noche en el momento de reservar (S3). Así el importe de una reserva no cambia si después el gerente modifica el precio (CU-08). |

#### DatosCliente

| Atributo | Tipo |
|---|---|
| `id` | `Integer {id}` (nuevo) |
| `dni` | `String` |
| `nombre` | `String` |
| `primerApellido` | `String` |
| `segundoApellido` | `String` |
| `email` | `String` |

#### DatosPago

| Atributo | Tipo | Notas |
|---|---|---|
| `id` | `Integer {id}` | Nuevo. |
| `tipo` | `TipoTarjeta` | Navegable hacia la enumeración. Pasa a ser un atributo. |
| `numTarjeta` | `String` | Es texto porque puede tener ceros a la izquierda y no se opera con él. |
| `cvc` | `String` | Mismo motivo que `numTarjeta`. |
| `mesCaducidad` | `Integer` | 1 a 12. |
| `anhoCaducidad` | `Integer` | |

#### Enumeraciones

| Enumeración | Literales | Cambio respecto al dominio |
|---|---|---|
| `Categoria` | `ONE_STAR`, `TWO_STARS`, `THREE_STARS`, `FOUR_STARS`, `FIVE_STARS` | **Se renombran** `1_STAR`…`5_STARS`. Un literal que empieza por un dígito no es un identificador válido en la mayoría de lenguajes, así que no se podría implementar tal cual. El significado no cambia. |
| `TipoHabitacion` | `INDIVIDUAL`, `DOBLE`, `JUNIOR_SUITE`, `SUITE` | Ninguno. «Triple» no se incluye (S9). |
| `TipoTarjeta` | `MASTERCARD`, `VISA`, `AMERICAN_EXPRESS` | Ninguno. |

#### Tipo de datos nuevo: DisponibilidadHabitacion

| Atributo | Tipo | Notas |
|---|---|---|
| `habitacion` | `Habitacion` | Aporta el tipo y el precio por noche. |
| `libres` | `Integer` | Habitaciones libres en las fechas consultadas (S1). |

Es un `dataType`: no se guarda en la base de datos, solo lo devuelve `IRealizarReserva.consultarDisponibilidad`.

---

### 4.2 Relaciones

| Relación | Tipo | Multiplicidad | Navegabilidad | Justificación |
|---|---|---|---|---|
| Hotel — Habitacion (`habitaciones`) | **Composición** | 1 — 1..* | Hotel → Habitacion | Un tipo de habitación no existe sin su hotel. Se guarda con el hotel (`IHotelesDAO.modificaHotel`). Restricción `{tipo único por hotel}`. |
| Reserva — ReservaTipoHabitacion (`tiposHabitacion`) | **Composición** | 1 — 1..* | Reserva → ReservaTipoHabitacion | Las líneas de una reserva desaparecen con ella (CU-05). |
| Reserva — DatosCliente (`cliente`) | **Composición** | 1 — 1 | Reserva → DatosCliente | Los datos se introducen en cada reserva (CU-03, paso 9). |
| Reserva — DatosPago (`datosPago`) | **Composición** | 1 — 1 | Reserva → DatosPago | Igual que `cliente`. |
| Reserva — Hotel (`hotel`) | Asociación | * — 1 | **Reserva → Hotel** | En el dominio era el rol `reservas` del Hotel. Se invierte: las reservas de un hotel se obtienen con la consulta `IReservasDAO.reservasPorHotel`. Así cargar un hotel no obliga a cargar todas sus reservas. |
| ReservaTipoHabitacion — Habitacion (`habitacion`) | Asociación | * — 1 | **ReservaTipoHabitacion → Habitacion** | Indica qué tipo se reserva. Sirve para calcular las libres (S1) y para comprobar S14. El rol `reservasPorTipo 1..*` del dominio (cada reserva incluye al menos un tipo de habitación) se conserva como las `1..*` líneas de cada reserva. |

Las multiplicidades que el dominio no indicaba se fijan a 1 (S5): Reserva → Hotel, Reserva → DatosCliente, Reserva → DatosPago, y las enumeraciones, que ahora son atributos.

---

### 4.3 Estado del componente ProcesoReserva

No forma parte del modelo de dominio. Se documenta porque es lo que hace posible el bloqueo de 10 minutos (S2).

| Dato del estado | Tipo | Lo fija |
|---|---|---|
| `hotel` | `Hotel` | `consultarDisponibilidad` |
| `fechaEntrada`, `fechaSalida` | `Date` | `consultarDisponibilidad` |
| `seleccion` | `ReservaTipoHabitacion [*]` | `seleccionarHabitaciones` |
| `instanteSeleccion` | `Date` (fecha y hora) | `seleccionarHabitaciones`. `confirmarReserva` lo compara con el momento actual: si han pasado más de 10 minutos, lanza `BloqueoCaducadoException`. |

---

### 4.4 Comprobación: arquitectura + diseño detallado → casos de uso (paso 4)

La columna «Datos del modelo» indica de dónde sale cada dato que el caso de uso muestra o usa.

| CU | Operaciones (arquitectura) | Datos del modelo | ¿Cubierto? |
|---|---|---|---|
| CU-01 Buscar hotel por nombre | `IConsultaHoteles.hotelPorNombre` → `IHotelesDAO.hotelPorNombre` | `Hotel.nombre` (único), `categoria`, `direccion` | Sí |
| CU-02 Buscar hotel por localidad | `IConsultaHoteles.hotelesPorLocalidad` → `IHotelesDAO.hotelesPorLocalidad` | `Hotel.localidad`, `nombre`, `categoria`, `direccion` | Sí |
| CU-03 Reservar | `consultarDisponibilidad` → `seleccionarHabitaciones` → `confirmarReserva`. DAO: `hotelPorNombre`, `reservasPorHotel`, `creaReserva` | Libres (S1): `Hotel.habitaciones` (`tipo`, `disponibles`) menos Σ `ReservaTipoHabitacion.numHabitaciones` de las `Reserva` del hotel que se solapan (`fechaEntrada`, `fechaSalida`) y apuntan a esa `habitacion`. Lo devuelve `DisponibilidadHabitacion`. Selección: `ReservaTipoHabitacion` (`habitacion`, `numHabitaciones`, `precioPorNoche`). Importe: `Reserva./importe`. Cliente: `DatosCliente`, `DatosPago`. Identificador: `Reserva.id`. Bloqueo: estado de `ProcesoReserva` (apartado «Estado del componente ProcesoReserva»). | Sí |
| CU-04 Consultar reserva | `IGestionReservas.consultarReserva` → `IReservasDAO.reservaPorId` | `Reserva.id`; `Reserva.cliente.dni`, para distinguir "No existe reserva" de "Reserva no accesible"; resto de datos de la reserva | Sí |
| CU-05 Cancelar reserva | `cancelarReserva` → `reservaPorId`, `eliminaReserva` | `Reserva.fechaEntrada` (límite de 2 días, S17). La composición borra las líneas, el cliente y el pago | Sí |
| CU-06 Consultar hotel | `IConsultaHoteles.hotelPorNombre` | Datos básicos de `Hotel` | Sí |
| CU-07 Consultar reservas por hotel | `IConsultaReservasHotel.reservasHotel` → `hotelPorNombre`, `reservasPorHotel` | `Reserva.hotel` (consulta), orden por `Reserva.fechaEntrada` (S18) | Sí |
| CU-08 Modificar habitaciones disponibles | `IGestionHoteles.modificarHabitaciones` → `hotelPorNombre`, `modificaHotel` | `Habitacion.precioPorNoche`, `disponibles`. Se localiza con `Hotel.habitacionDeTipo`. Restricciones de S15. Las reservas ya hechas conservan su `ReservaTipoHabitacion.precioPorNoche`. | Sí |
| CU-09 Añadir tipo de habitación en hotel | `IGestionHoteles.anhadirTipoHabitacion` → `hotelPorNombre`, `modificaHotel` | Nueva `Habitacion` en `Hotel.habitaciones`. `{tipo único por hotel}` (S16) | Sí |
| CU-10 Eliminar tipo de habitación en hotel | `IGestionHoteles.eliminarTipoHabitacion` → `hotelPorNombre`, `reservasPorHotel`, `modificaHotel` | S14: si alguna `ReservaTipoHabitacion.habitacion` de las reservas del hotel apunta a ese tipo, no se elimina. Si no, se quita de `Hotel.habitaciones` (composición) | Sí |

Los 10 casos de uso están cubiertos. Cada dato que muestran o piden tiene su atributo o asociación en el modelo, y cada operación tiene un componente que la proporciona.

---

### 4.5 Cambios respecto al modelo de dominio (resumen)

1. `id : Integer {id}` en todas las clases persistentes. `nombre` de `Hotel` es `{unique}`.
2. Tipos en todos los atributos.
3. `categoria`, `tipo` (Habitacion) y `tipo` (DatosPago) pasan de asociaciones con enumeraciones a atributos.
4. La clase asociación `ReservaTipoHabitacion` pasa a ser una clase normal, con `precioPorNoche` como precio aplicado.
5. Composición en Hotel–Habitacion y en Reserva–{ReservaTipoHabitacion, DatosCliente, DatosPago}.
6. Navegabilidad Reserva → Hotel (se invierte el rol `reservas`) y ReservaTipoHabitacion → Habitacion.
7. Operaciones nuevas `Hotel.habitacionDeTipo` y `Reserva.numNoches`. Fórmula de `/importe`.
8. Tipo de datos nuevo `DisponibilidadHabitacion`.
9. Literales de `Categoria` renombrados (`ONE_STAR`…`FIVE_STARS`).

---

## 5. Plan de pruebas

Paso 5 del enunciado de la 3.1. El plan incluye:

1. las **pruebas de aceptación** del caso de uso **Reservar** (CU-03);
2. las **pruebas unitarias de un método de un componente DAO** que interviene en Reservar: `ReservasDAO.reservasPorHotel`;
3. las **pruebas unitarias de un método de un componente de negocio** que interviene en Reservar y **no es CRUD**: `ProcesoReserva.seleccionarHabitaciones`.

Los nombres de componentes, interfaces, operaciones, excepciones y clases son los de `3.1-arquitectura.md` y `3.1-diseno-detallado.md`. Las referencias S1–S20 son los supuestos de `3.1-supuestos.md`.

---

### 5.1 Niveles y técnicas de prueba

- **Pruebas de aceptación.** Se definen a partir de los casos de uso (escenarios del flujo normal y de cada flujo alternativo). Se ejecutan a mano sobre la aplicación desplegada, partiendo del estado inicial de la base de datos (Anexo 1).
- **Pruebas de integración.** El orden es jerárquico, de abajo arriba:
  1. componentes de negocio con los DAO reales. Se reutilizan los casos de las pruebas unitarias de negocio: `UPR.x` pasa a llamarse `IPR.x`;
  2. las tres capas completas, con los escenarios de aceptación automatizados.

  Este plan parcial no las detalla.
- **Pruebas unitarias.** Prueba de métodos con técnicas de caja negra: **partición en clases de equivalencia** y **análisis de valores límite (AVL)**. Los métodos de negocio se prueban aislados de la capa DAO, que se sustituye por dobles (mocks) con los datos del Anexo 1. Los métodos DAO se prueban contra una base de datos de pruebas cargada con el Anexo 1.

**Fechas.** Las reservas tienen que ser futuras (S6), así que todas las fechas se dan respecto a **D = hoy + 30 días**. Por ejemplo, `D+3` es D más 3 días.

---

### 5.2 Pruebas de aceptación: CU-03 Reservar

#### 5.2.1 Escenarios

A partir del caso de uso Reservar y de sus flujos alternativos se identifican estos escenarios:

A1. CU: Reservar
- a. Reserva válida de varios tipos de habitación, buscando el hotel por nombre (flujo normal).
- b. Reserva válida buscando el hotel por localidad, en fechas que empiezan el mismo día en que termina otra reserva (límite del solapamiento, S1).
- c. No hay disponibilidad en esas fechas (4a).
- d. Se piden más habitaciones de las libres de un tipo (7a).
- e. Las habitaciones dejan de estar libres entre la selección y la confirmación porque otro cliente las reserva antes (7a, comprobación final de S2).
- f. Han pasado más de 10 minutos entre la selección y la confirmación (bloqueo caducado, S2).
- g. Fechas no válidas (S6).
- h. Fallo de acceso a datos al consultar la disponibilidad (4b).
- i. Fallo de acceso a datos al reservar (7b).
- j. Fallo de acceso a datos al confirmar (10b).

Los flujos alternativos de las búsquedas incluidas ("Hotel no encontrado" y "No existen hoteles para esa localidad") pertenecen a CU-01 y CU-02, no a Reservar.

#### 5.2.2 Casos de prueba

Cada caso parte del **estado inicial del Anexo 1**: se restaura la base de datos antes de cada caso. Los datos del cliente válidos son siempre los mismos, `C1`:

`C1` = {DNI 44444444D, Laura, Ruiz, Gómez, laura@correo.es}; pago {VISA, 4111111111111111, cvc 123, 12/2030}

| Id | Entrada (acciones del usuario) | Resultado esperado |
|---|---|---|
| A1.a | Buscar por nombre "Hotel Sardinero". Fechas D → D+3. *Consultar disponibilidad*. 1 DOBLE y 1 INDIVIDUAL. *Reservar*. Datos `C1`. *Enviar*. | Disponibilidad: INDIVIDUAL 2 libres, 60 €/noche; DOBLE 1 libre, 90 €/noche. SUITE no aparece porque tiene 0 libres. Importe total **450 €** = (90 + 60) × 3 noches. Se muestra el identificador de la nueva reserva, distinto de los existentes: 5 si los identificadores son consecutivos (S7). Queda guardada esa reserva: Hotel Sardinero, D → D+3, DOBLE×1 a 90 € e INDIVIDUAL×1 a 60 €, cliente y pago de `C1`. |
| A1.b | Buscar por localidad "Santander". Se elige "Hotel Bahía". Fechas D+2 → D+4. 3 DOBLE. *Reservar*. Datos `C1`. *Enviar*. | Lista de hoteles de Santander: Hotel Sardinero y Hotel Bahía, con categoría y dirección. Disponibilidad: DOBLE 3 libres, 80 €/noche. La reserva 4 termina en D+2 y no se solapa. Importe **480 €** = 3 × 80 × 2. Se muestra el identificador de la nueva reserva. |
| A1.c | Buscar "Hotel Bahía". Fechas D → D+2. *Consultar disponibilidad*. | Mensaje **"No hay disponibilidad, pruebe otras fechas"**. La reserva 4 ocupa las 3 DOBLE. |
| A1.d | Buscar "Hotel Sardinero". Fechas D → D+3. 2 DOBLE. *Reservar*. | Mensaje **"Habitación de tipo DOBLE no disponible"**. Solo hay 1 libre. No se guarda nada. |
| A1.e | Dos navegadores, N1 y N2. En los dos: "Hotel Sardinero", D → D+3, 1 DOBLE, *Reservar*. Los dos ven el importe de 270 €. N1 introduce `C1` y *Enviar*. Después N2 introduce {55555555E, Mario, Sanz, Díaz, mario@correo.es; VISA 4000000000000002, 321, 01/2031} y *Enviar*. | N1: se muestra el identificador de la reserva. N2: mensaje **"Habitación de tipo DOBLE no disponible"** y no se guarda la reserva de N2. Solo queda 1 reserva nueva. |
| A1.f | "Hotel Sardinero", D → D+3, 1 INDIVIDUAL, *Reservar* (importe 180 €). Se esperan **más de 10 minutos**. Datos `C1`. *Enviar*. | Mensaje **"Tiempo de bloqueo agotado, vuelva a seleccionar las habitaciones"**. No se guarda la reserva. |
| A1.g | "Hotel Sardinero". Fechas D+3 → D+3: la salida no es posterior a la entrada. *Consultar disponibilidad*. | Mensaje de error de fechas no válidas (S6). No se muestra disponibilidad. |
| A1.h | "Hotel Sardinero", D → D+3. Se detiene el servidor MySQL y se pulsa *Consultar disponibilidad*. | Mensaje **"Error en acceso a datos"**. |
| A1.i | "Hotel Sardinero", D → D+3, *Consultar disponibilidad*, 1 DOBLE. Se detiene el servidor MySQL y se pulsa *Reservar*. | Mensaje **"Error en acceso a datos"**. |
| A1.j | Igual que A1.a hasta introducir `C1`. Se detiene el servidor MySQL y se pulsa *Enviar*. | Mensaje **"Error en acceso a datos"**. Al volver a arrancar MySQL, la reserva no existe. |

---

### 5.3 Pruebas unitarias de la capa DAO

#### ReservasDAO – método `reservasPorHotel(hotel : Hotel) : Reserva [*]`

Interviene en Reservar: `ProcesoReserva` lo usa para calcular las habitaciones libres en `consultarDisponibilidad`, `seleccionarHabitaciones` y `confirmarReserva`.

Clases de equivalencia de la entrada:

| Entrada | Clases válidas | Clases no válidas |
|---|---|---|
| `hotel` | (1) guardado y con varias reservas; (2) guardado y con exactamente 1 reserva (AVL); (3) guardado y sin reservas (AVL: 0) | (4) hotel no guardado (id inexistente) |
| Estado de la BD | (5) accesible | (6) no accesible |

Base de datos de pruebas: Anexo 1.

| Id | Entrada | Valor esperado |
|---|---|---|
| URD.1a | Hotel Sardinero (id 1). Clases 1 y 5. | Lista con las reservas **{1, 2, 3}**, sea cual sea su fecha. **No** incluye la 4, que es de otro hotel. Cada reserva lleva sus `ReservaTipoHabitacion` (habitación, número y precio). |
| URD.1b | Hotel Bahía (id 2). Clases 2 y 5. | Lista con la reserva **{4}**. |
| URD.1c | Hotel Picos (id 3). Clases 3 y 5. | Lista vacía. |
| URD.1d | Hotel con id 99, que no está guardado. Clases 4 y 5. | Lista vacía. |
| URD.1e | Hotel Sardinero (id 1), con la BD no accesible. Clase 6. | `AccesoDatosException` |

---

### 5.4 Pruebas unitarias de la capa de negocio

#### ProcesoReserva – método `seleccionarHabitaciones(seleccion : ReservaTipoHabitacion [1..*]) : Real`

Interviene en Reservar (pasos 5-8). **No es una operación CRUD**: comprueba la disponibilidad con el cálculo de S1, retiene la selección (bloqueo, S2) y calcula el importe (S3).

`IHotelesDAO` e `IReservasDAO` se sustituyen por mocks que devuelven los datos del Anexo 1. El componente tiene estado, así que en cada caso se indica la **consulta previa**:

- **P1** = `consultarDisponibilidad("Hotel Sardinero", D, D+3)`. 3 noches. Libres: INDIVIDUAL 2 (60 €), DOBLE 1 (90 €), SUITE 0 (200 €).
- **P2** = `consultarDisponibilidad("Hotel Bahía", D+2, D+3)`. 1 noche. Libres: DOBLE 3 (80 €).

En la entrada, `TIPO×n` es una `ReservaTipoHabitacion` con la `Habitacion` de ese tipo y `numHabitaciones = n`.

Clases de equivalencia:

| Entrada / condición | Clases válidas | Clases no válidas |
|---|---|---|
| Consulta previa | (1) hecha | (2) no hecha |
| Tamaño de `seleccion` | (3) 1 tipo; (4) varios tipos | (5) vacía |
| `numHabitaciones` de un tipo | (6) 1 ≤ n ≤ libres. AVL: n = 1 y n = libres | (7) n ≤ 0 (AVL: 0); (8) n > libres (AVL: libres + 1) |
| Tipo de habitación | (9) existe en el hotel | (10) no existe en el hotel; (11) existe pero tiene 0 libres |
| Noches | (12) ≥ 1. AVL: 1 noche | — (las fechas se validan en `consultarDisponibilidad`) |
| Acceso a datos | (13) correcto | (14) falla |

| Id | Consulta previa | Entrada | Valor esperado |
|---|---|---|---|
| UPR.1a | P1 | {DOBLE×1}. n = libres. | **270.0** (90 × 1 × 3). Se guarda la selección y su hora. |
| UPR.1b | P1 | {INDIVIDUAL×1}. n = 1. | **180.0** (60 × 1 × 3) |
| UPR.1c | P1 | {INDIVIDUAL×2, DOBLE×1}. Varios tipos. | **630.0** ((2 × 60 + 1 × 90) × 3) |
| UPR.1d | P2 | {DOBLE×3}. 1 noche, n = libres. La reserva 4 termina el día de entrada y no cuenta. | **240.0** (80 × 3 × 1) |
| UPR.1e | P1 | {INDIVIDUAL×3}. n = libres + 1. | `HabitacionNoDisponibleException` con tipo INDIVIDUAL. No se guarda la selección. |
| UPR.1f | P1 | {DOBLE×2}. n > libres. | `HabitacionNoDisponibleException` con tipo DOBLE. |
| UPR.1g | P1 | {INDIVIDUAL×1, SUITE×1}. SUITE tiene 0 libres. | `HabitacionNoDisponibleException` con tipo SUITE. No se guarda nada de la selección. |
| UPR.1h | P1 | {JUNIOR_SUITE×1}. El tipo no existe en el hotel. | `HabitacionNoDisponibleException` con tipo JUNIOR_SUITE. |
| UPR.1i | P1 | {DOBLE×0}. n = 0. | `OperacionNoValidaException` |
| UPR.1j | P1 | { } (selección vacía). | `OperacionNoValidaException` |
| UPR.1k | ninguna | {DOBLE×1}. | `OperacionNoValidaException` |
| UPR.1l | P1. Al seleccionar, el mock de `IReservasDAO.reservasPorHotel` lanza `AccesoDatosException`. | {DOBLE×1}. | `AccesoDatosException` |

Además de comprobar el valor devuelto, se verifica lo siguiente:

- en los casos válidos, `seleccionarHabitaciones` vuelve a consultar las reservas del hotel (`reservasPorHotel`). No se fía de los números de la consulta previa (S2).
- en los casos no válidos no se guarda ninguna selección: una llamada posterior a `confirmarReserva` lanza `OperacionNoValidaException`.
- `seleccionarHabitaciones` no llama a `creaReserva`: la reserva solo se guarda en `confirmarReserva` (S2).

---

### Anexo 1. Estado inicial de la base de datos

D = hoy + 30 días.

**Hoteles y tipos de habitación**

| Id | Hotel | Localidad | Dirección | Categoría | Tipos de habitación (tipo, precio por noche, disponibles) |
|---|---|---|---|---|---|
| 1 | Hotel Sardinero | Santander | Plaza de Italia 1 | FOUR_STARS | INDIVIDUAL 60 € 2 · DOBLE 90 € 5 · SUITE 200 € 1 |
| 2 | Hotel Bahía | Santander | Avenida Alfonso XIII 6 | THREE_STARS | DOBLE 80 € 3 |
| 3 | Hotel Picos | Potes | Calle del Sol 3 | TWO_STARS | DOBLE 70 € 2 |

**Reservas**

| Id | Hotel | Entrada | Salida | Tipos reservados (tipo × nº, precio aplicado) | Cliente (DNI, nombre) | Pago |
|---|---|---|---|---|---|---|
| 1 | Hotel Sardinero | D | D+3 | DOBLE × 3, 90 € | 11111111A, Ana García López | VISA |
| 2 | Hotel Sardinero | D+2 | D+5 | SUITE × 1, 200 € · DOBLE × 1, 90 € | 22222222B, Juan Pérez Martín | MASTERCARD |
| 3 | Hotel Sardinero | D+10 | D+12 | INDIVIDUAL × 2, 60 € | 33333333C, Eva López Ruiz | AMERICAN_EXPRESS |
| 4 | Hotel Bahía | D | D+2 | DOBLE × 3, 80 € | 11111111A, Ana García López | VISA |

**Habitaciones libres que se derivan (S1)**, usadas en los casos anteriores:

- Hotel Sardinero, D → D+3. Se solapan las reservas 1 y 2; la 3 no.
  - INDIVIDUAL: 2 − 0 = **2**
  - DOBLE: 5 − 3 − 1 = **1**
  - SUITE: 1 − 1 = **0**
- Hotel Bahía, D → D+2. Se solapa la reserva 4. DOBLE: 3 − 3 = **0**.
- Hotel Bahía, D+2 → D+3 o D+2 → D+4. La reserva 4 sale en D+2 y no se solapa. DOBLE: **3**.

---

## 6. Implementación de la capa de negocio (práctica 3.2)

La práctica 3.2 implementa la capa de negocio diseñada en la 3.1, codifica y ejecuta la prueba unitaria del método escogido en el plan de pruebas y despliega los componentes en GlassFish dentro de `UCHoteles.ear`. Este apartado recoge cómo se ha organizado el código y las decisiones que no fija el diseño de la 3.1.

---

### 6.1 Módulos Maven

El proyecto raíz `UCHoteles` tiene empaquetado `pom`, Java 21 y las dependencias comunes: Jakarta EE API 10.0.0 (`provided`), JUnit 5.14.4 y Mockito 5.23.0, que son las versiones de la «Guía de instalación de software para prácticas». Se sigue la estructura del ejemplo Calculadora.

| Módulo Maven | Empaquetado | Artefacto | Contenido |
|---|---|---|---|
| `UCHotelesCommon` | `jar` (librería) | `UCHotelesCommon.jar` | Clases del dominio, `DisponibilidadHabitacion`, las 6 excepciones y todas las interfaces (5 de negocio y 2 DAO), como pide el enunciado |
| `UCHotelesDAO` | `jar` (EJB) | `UCHotelesDAO.jar` | `HotelesDAO` y `ReservasDAO`, de momento como esqueletos (apartado «Componentes DAO esqueleto») |
| `UCHotelesBusiness` | `jar` (EJB) | `UCHotelesBusiness.jar` | `GestionHoteles`, `ProcesoReserva` y `GestionReservas`, todos en un único módulo, y su prueba unitaria |
| `UCHotelesEAR` | `ear` | `UCHoteles.ear` | Common en `lib/` (`jarModule`), DAO y Business como `ejbModule` |

`UCHotelesWeb.war` se crea en la práctica 3.4, que es la de la capa de presentación. Hasta entonces el `.ear` contiene los otros tres artefactos de la Figura 5.

Paquetes (`es.unican.ps.uchoteles`):

| Paquete | Módulo | Contenido |
|---|---|---|
| `entities` | Common | `Hotel`, `Habitacion`, `Reserva`, `ReservaTipoHabitacion`, `DatosCliente`, `DatosPago`, `DisponibilidadHabitacion` y las enumeraciones `Categoria`, `TipoHabitacion` y `TipoTarjeta` |
| `exceptions` | Common | `AccesoDatosException`, `OperacionNoValidaException`, `HabitacionNoDisponibleException`, `BloqueoCaducadoException`, `ReservaNoAccesibleException` y `LimiteCancelacionException` |
| `businessLayer` | Common | Interfaces de negocio |
| `daoLayer` | Common | Interfaces DAO |
| `businessLayer.impl` | Business | Componentes de negocio |
| `daoLayer` | DAO | Componentes DAO |

---

### 6.2 Decisiones de implementación

1. **Interfaces Local y Remote.** Cada interfaz del diseño es una interfaz Java sin anotaciones (por ejemplo, `IRealizarReserva`). De ella heredan `IRealizarReservaLocal` (`@Local`) e `IRealizarReservaRemote` (`@Remote`), como en el ejemplo de la profesora. Los componentes implementan las dos vistas. Entre componentes se usa la vista `Local`, porque están en la misma aplicación. La vista `Remote` permite usarlos desde fuera, por ejemplo desde la aplicación móvil de la especificación.
2. **Tipo de bean.** `ProcesoReserva` es `@Stateful`, porque guarda la consulta y la selección de cada cliente (S2). `GestionHoteles`, `GestionReservas` y los DAO son `@Stateless`. Las dependencias entre componentes se inyectan con `@EJB`.
3. **Dominio independiente de la plataforma.** Las clases del dominio son POJOs `Serializable`, con atributos privados, getters y setters. No llevan anotaciones de JPA: se añaden en la práctica 3.3, cuando se diseñe la base de datos. Se pueden pasar por la vista `Remote` porque son `Serializable`.
4. **Tipos.** `Integer` → `Integer` en los identificadores, porque no tienen valor hasta que se guardan. En los contadores (`disponibles`, `numHabitaciones`, `libres`, mes y año de caducidad) se usa `int`. `Real` → `double`. `Date` → `LocalDate`, y `LocalDateTime` para el instante del bloqueo. Una consulta `[0..1]` sin resultado devuelve `null`, y una `[*]` sin resultados devuelve una lista vacía.
5. **Excepciones.** Las 6 excepciones del diseño son comprobadas (`extends Exception`) y se declaran en las interfaces. Así son excepciones de aplicación para el contenedor EJB: llegan al cliente tal cual y no destruyen la instancia de `ProcesoReserva`. Una `RuntimeException` haría ambas cosas. Cada una lleva el mensaje de la especificación: por ejemplo, `HabitacionNoDisponibleException(DOBLE)` tiene el mensaje «Habitación de tipo DOBLE no disponible».
6. **Inyección y pruebas.** Cada componente de negocio tiene un constructor sin parámetros, que usa el contenedor, y otro que recibe los DAO. La prueba unitaria usa el segundo para pasar los mocks, como en el ejemplo de mocks de clase (`GestionPisosTest`).

---

### 6.3 Componentes DAO esqueleto

Los componentes de negocio necesitan los DAO (`@EJB IHotelesDAOLocal`, `@EJB IReservasDAOLocal`). Si en la aplicación no hay ningún bean que implemente esas interfaces, GlassFish no puede resolver la inyección y **rechaza el despliegue** del `.ear`. La capa DAO real (JPA y MySQL) es el contenido de la práctica 3.3.

Para poder desplegar ya la capa de negocio, como pide el paso 3 del enunciado de la 3.2, se crea el módulo `UCHotelesDAO` con `HotelesDAO` y `ReservasDAO` como **esqueletos**:

- son beans `@Stateless` que implementan las interfaces `IHotelesDAOLocal`/`Remote` e `IReservasDAOLocal`/`Remote` completas;
- cada operación lanza `UnsupportedOperationException("Se implementa en la práctica 3.3")`;
- no contienen lógica, ni entidades JPA, ni `persistence.xml`.

Es lo mismo que hace el ejemplo de la profesora (`veIni-solucion-parcial`, clase `PeliculasDAO`). En la práctica 3.3 se sustituye el cuerpo de cada operación por su implementación con JPA, sin cambiar las interfaces ni la capa de negocio.

Consecuencia: en la 3.2 los componentes de negocio están desplegados, pero sus operaciones no se pueden ejecutar de principio a fin en el servidor, porque todavía no hay datos. La lógica de negocio se comprueba con la prueba unitaria, en la que los DAO son mocks (apartado «Prueba unitaria de la capa de negocio»).

---

### 6.4 Componentes de negocio

| Componente | Tipo | Interfaces | Lógica que implementa |
|---|---|---|---|
| `GestionHoteles` | `@Stateless` | `IConsultaHoteles`, `IGestionHoteles` | Búsquedas por nombre y localidad. Añadir tipo: el hotel existe, el tipo no está repetido (S16), precio > 0 y disponibles ≥ 0 (S15). Modificar: se validan todos los tipos antes de cambiar ninguno (S15). Eliminar: el tipo no puede tener reservas (S14). |
| `ProcesoReserva` | `@Stateful` | `IRealizarReserva` | `consultarDisponibilidad`: valida las fechas (S6), calcula las libres por tipo (S1) y guarda hotel y fechas. `seleccionarHabitaciones`: vuelve a calcular las libres, guarda la selección con el precio por noche vigente y la hora, y devuelve el importe (S2, S3). `confirmarReserva`: comprueba los 10 minutos (S2), vuelve a comprobar la disponibilidad, guarda la reserva y devuelve su id (S7). |
| `GestionReservas` | `@Stateless` | `IGestionReservas`, `IConsultaReservasHotel` | Consultar: comprueba el DNI. Cancelar: hoy ≤ entrada − 2 días (S17). Reservas de un hotel ordenadas por fecha de entrada (S18). |

Cálculo de libres (S1): para cada tipo del hotel, `disponibles` menos las habitaciones de ese tipo de las reservas que se solapan (`entrada1 < salida2` y `entrada2 < salida1`). Las reservas se obtienen con `IReservasDAO.reservasPorHotel`, que no filtra. Si una selección incluye un mismo tipo varias veces, se suman sus cantidades.

---

### 6.5 Prueba unitaria de la capa de negocio

Método escogido en el plan de pruebas: `ProcesoReserva.seleccionarHabitaciones`. Clase de prueba `ProcesoReservaTest` (JUnit 5 y Mockito), en `UCHotelesBusiness/src/test/java`. `IHotelesDAOLocal` e `IReservasDAOLocal` son mocks que devuelven los datos del Anexo 1 del plan, con D = hoy + 30 días.

| Caso del plan | Método de prueba | Resultado esperado | ¿Pasa? |
|---|---|---|---|
| UPR.1a | `testUPR1a_unTipoNIgualALibres` | 270.0 | Sí |
| UPR.1b | `testUPR1b_unTipoNIgualA1` | 180.0 | Sí |
| UPR.1c | `testUPR1c_variosTipos` | 630.0 | Sí |
| UPR.1d | `testUPR1d_unaNocheYReservaQueTerminaElDiaDeEntrada` | 240.0 | Sí |
| UPR.1e | `testUPR1e_nIgualALibresMasUno` | `HabitacionNoDisponibleException` (INDIVIDUAL) | Sí |
| UPR.1f | `testUPR1f_nMayorQueLibres` | `HabitacionNoDisponibleException` (DOBLE) | Sí |
| UPR.1g | `testUPR1g_tipoConCeroLibres` | `HabitacionNoDisponibleException` (SUITE) | Sí |
| UPR.1h | `testUPR1h_tipoQueNoExisteEnElHotel` | `HabitacionNoDisponibleException` (JUNIOR_SUITE) | Sí |
| UPR.1i | `testUPR1i_nIgualA0` | `OperacionNoValidaException` | Sí |
| UPR.1j | `testUPR1j_seleccionVacia` | `OperacionNoValidaException` | Sí |
| UPR.1k | `testUPR1k_sinConsultaPrevia` | `OperacionNoValidaException` | Sí |
| UPR.1l | `testUPR1l_falloDeAccesoADatos` | `AccesoDatosException` | Sí |

Las tres comprobaciones adicionales del plan también se codifican:

- en los casos válidos, `reservasPorHotel` se llama dos veces: en la consulta previa y otra vez al seleccionar;
- en los casos no válidos, una llamada posterior a `confirmarReserva` lanza `OperacionNoValidaException`, porque no se ha guardado ninguna selección;
- `creaReserva` no se llama al seleccionar. En UPR.1a se confirma después y se comprueba que se guarda la selección: DOBLE × 1 a 90 €.

Ejecución con `mvn clean install`: **12 pruebas, 0 fallos, 0 errores**.

---

### 6.6 Despliegue e integración continua

- **Despliegue.** `UCHoteles.ear` se despliega en GlassFish 7.1.1 con `asadmin deploy UCHoteles.ear` o con el `maven-glassfish-plugin` del módulo EAR (puerto HTTP 8081). GlassFish registra los 5 beans: `HotelesDAO`, `ReservasDAO`, `GestionHoteles`, `ProcesoReserva` y `GestionReservas`. Por ejemplo, `java:global/UCHoteles/UCHotelesBusiness/ProcesoReserva!es.unican.ps.uchoteles.businessLayer.IRealizarReservaRemote`.
- **GitHub Actions.** `.github/workflows/build.yml`, basado en el del seminario. Se lanza en cada `push` a cualquier rama y en cada *pull request* a `main`, y ejecuta `mvn -B clean package`, que compila y pasa las pruebas. Se usa la distribución `temurin` de Java 21 en lugar de `adopt`: AdoptOpenJDK pasó a Eclipse Temurin y las versiones nuevas de `setup-java` ya no admiten `adopt`.

---

## 7. Capa de persistencia con JPA (práctica 3.3)

La práctica 3.3 diseña la base de datos y el mapeado objeto-relacional, implementa los componentes DAO con JPA, codifica la prueba unitaria del método DAO escogido en el plan de pruebas y la prueba de integración del método de negocio, y despliega juntas la capa de negocio y la de persistencia en `UCHoteles.ear`. Los componentes DAO esqueleto de la 3.2 se sustituyen por su implementación real, sin cambiar las interfaces ni la capa de negocio.

---

### 7.1 Diseño de la base de datos

Base de datos MySQL `uchoteles`. Hay una tabla por cada clase persistente del diseño detallado. `DisponibilidadHabitacion` es un `dataType` y no se guarda.

| Tabla | Clase | Columnas | Claves |
|---|---|---|---|
| `Hoteles` | `Hotel` | `ID`, `nombre`, `direcc`, `localid`, `categ` | PK `ID`. `nombre` único (S12) |
| `Habitaciones` | `Habitacion` | `ID`, `tipo`, `precio`, `dispon`, `Hotel_FK` | PK `ID`. FK `Hotel_FK` → `Hoteles`. Única (`Hotel_FK`, `tipo`): un tipo no se repite en un hotel (S16) |
| `Reservas` | `Reserva` | `ID`, `fEntrada`, `fSalida`, `Hotel_FK`, `DatosCliente_FK`, `DatosPago_FK` | PK `ID`. FK `Hotel_FK` → `Hoteles`, `DatosCliente_FK` → `DatosClientes`, `DatosPago_FK` → `DatosPagos` |
| `ReservasTipoHabitacion` | `ReservaTipoHabitacion` | `ID`, `numHab`, `precio`, `Reserva_FK`, `Habitacion_FK` | PK `ID`. FK `Reserva_FK` → `Reservas`, `Habitacion_FK` → `Habitaciones` |
| `DatosClientes` | `DatosCliente` | `ID`, `dni`, `nombre`, `apellid1`, `apellid2`, `email` | PK `ID` |
| `DatosPagos` | `DatosPago` | `ID`, `tipo`, `numTarj`, `cvc`, `mesCad`, `anhoCad` | PK `ID` |

Correspondencia entre atributos y columnas cuando el nombre cambia: `direccion` → `direcc`, `localidad` → `localid`, `categoria` → `categ`, `precioPorNoche` → `precio`, `disponibles` → `dispon`, `fechaEntrada` → `fEntrada`, `fechaSalida` → `fSalida`, `numHabitaciones` → `numHab`, `primerApellido` → `apellid1`, `segundoApellido` → `apellid2`, `numTarjeta` → `numTarj`, `mesCaducidad` → `mesCad`, `anhoCaducidad` → `anhoCad`.

Tipos: los identificadores son `INT AUTO_INCREMENT`, las fechas `DATE`, los precios `DOUBLE`, los contadores `INT` y los textos `VARCHAR(255)`. Las enumeraciones (`Categoria`, `TipoHabitacion`, `TipoTarjeta`) se guardan como texto con el nombre del literal, para que la base de datos se pueda leer y no dependa del orden de los literales.

#### 7.1.1 Reglas del enunciado

| Regla | Cómo se cumple |
|---|---|
| i. Nombres de tablas en plural | `Hoteles`, `Habitaciones`, `Reservas`, `ReservasTipoHabitacion`, `DatosClientes`, `DatosPagos` |
| ii. Asociaciones múltiples con claves foráneas | Todas. Las dos composiciones `1 — *` (Hotel → Habitacion y Reserva → ReservaTipoHabitacion) son `@OneToMany` con `@JoinColumn`: la clave foránea va en la tabla del lado «muchos» y no se crea tabla intermedia. El resto son `* — 1` o `1 — 1` y también son claves foráneas |
| iii. Claves foráneas `<NombreClase_FK>` | `Hotel_FK`, `Reserva_FK`, `Habitacion_FK`, `DatosCliente_FK`, `DatosPago_FK` |
| iv. Columnas de 8 caracteres como máximo | Todas las columnas que no son claves foráneas. Ver la decisión 1 del apartado «Decisiones» |

#### 7.1.2 Decisiones del diseño de la base de datos

1. **Claves foráneas de más de 8 caracteres.** Las reglas iii y iv chocan en cuatro columnas: con el patrón `<NombreClase_FK>`, `Reserva_FK` (10), `Habitacion_FK` (13), `DatosCliente_FK` (15) y `DatosPago_FK` (12) pasan de 8 caracteres. Se da prioridad a la regla iii, que es la específica de las claves foráneas, y se conserva el nombre completo de la clase, como en el ejemplo de la profesora (`Pelicula_FK`). La regla iv se cumple en todas las demás columnas.
2. **Identificadores consecutivos.** `@GeneratedValue(strategy = GenerationType.IDENTITY)`: MySQL asigna 1, 2, 3… en cada tabla, como pide S7 (el identificador de reserva que se muestra al usuario). Con la estrategia por defecto, EclipseLink crearía una tabla `SEQUENCE` en singular, con una columna `SEQ_COUNT` de 9 caracteres, que incumpliría las reglas i y iv.
3. **Sin borrado en cascada en la base de datos.** Las composiciones se borran desde JPA (`cascade = ALL` y `orphanRemoval = true`), no con `ON DELETE CASCADE`, para que la lógica no dependa del gestor de base de datos.

---

### 7.2 Mapeado objeto-relacional

Las anotaciones de JPA se ponen en los atributos de las clases del dominio de `UCHotelesCommon`, que siguen siendo `Serializable` y no cambian sus métodos.

| Clase | Anotaciones |
|---|---|
| `Hotel` | `@Entity`, `@Table(name = "Hoteles")`, `@NamedQueries` (`Hotel.porNombre`, `Hotel.porLocalidad`, `Hotel.todos`). `nombre`: `@Column(unique = true, nullable = false)`. `categoria`: `@Enumerated(STRING)`. `habitaciones`: `@OneToMany(cascade = ALL, orphanRemoval = true, fetch = EAGER)` + `@JoinColumn(name = "Hotel_FK")` |
| `Habitacion` | `@Entity`, `@Table(name = "Habitaciones", uniqueConstraints = {Hotel_FK, tipo})`. `tipo`: `@Enumerated(STRING)` |
| `Reserva` | `@Entity`, `@Table(name = "Reservas")`, `@NamedQueries` (`Reserva.porHotel`, `Reserva.todas`). `hotel`: `@ManyToOne(optional = false)` + `@JoinColumn(name = "Hotel_FK")`. `tiposHabitacion`: `@OneToMany(cascade = ALL, orphanRemoval = true, fetch = EAGER)` + `@JoinColumn(name = "Reserva_FK")`. `cliente` y `datosPago`: `@OneToOne(cascade = ALL, orphanRemoval = true)` + `@JoinColumn` |
| `ReservaTipoHabitacion` | `@Entity`, `@Table(name = "ReservasTipoHabitacion")`. `habitacion`: `@ManyToOne(optional = false)` + `@JoinColumn(name = "Habitacion_FK")` |
| `DatosCliente`, `DatosPago` | `@Entity`, `@Table`. `DatosPago.tipo`: `@Enumerated(STRING)` |

Todas: `@Id` y `@GeneratedValue(strategy = IDENTITY)` en `id`, y `@Column(name = …)` donde el nombre de la columna cambia.

Cómo se respeta el diseño detallado:

- **Composiciones** (Hotel–Habitacion, Reserva–{ReservaTipoHabitacion, DatosCliente, DatosPago}): `cascade = ALL` y `orphanRemoval = true`. Las partes se guardan, se modifican y se borran con el todo. Por ejemplo, quitar una `Habitacion` de `Hotel.habitaciones` y llamar a `modificaHotel` la borra de la base de datos (CU-10).
- **Navegabilidad**: solo en el sentido del diseño (Hotel → Habitacion, Reserva → Hotel, ReservaTipoHabitacion → Habitacion). Las relaciones `@OneToMany` son unidireccionales con `@JoinColumn`, así que no hace falta añadir a las clases atributos que el diseño no tiene.
- **Carga**: las composiciones se cargan junto con el todo (`EAGER`; las `@ManyToOne` y `@OneToOne` lo son por defecto). Las entidades salen de la capa DAO hacia la de negocio y, por la vista `Remote` o desde la web, hacia fuera del contexto de persistencia, donde una colección perezosa ya no se podría leer. Los datos de un hotel o de una reserva son pocos. Las reservas de un hotel no se cargan con el hotel, porque la asociación va de Reserva a Hotel.
- **Métodos del dominio**: `getImporte()`, `numNoches()` y `habitacionDeTipo()` no tienen atributo. Como las anotaciones van en los atributos, JPA no los trata como columnas.

---

### 7.3 Fuente de datos, persistence.xml y generación de la base de datos

Se siguen los pasos de la «Guía de instalación y uso de software de prácticas» (transparencias 11, 14, 15 y 16).

1. **Software.** MySQL Community Server 8.0.30 y MySQL Connector/J 8.0.30 (`mysql-connector-java-8.0.30.jar`, copiado en `glassfish/lib` y en `glassfish/domains/domain1/lib`). EclipseLink lo incluye GlassFish 7.1.1.
2. **Fuente de datos en GlassFish.** JDBC Connection Pool `UCHotelesPool`: `javax.sql.DataSource`, `com.mysql.cj.jdbc.MysqlDataSource`, propiedades `serverName=localhost`, `port=3306`, `databaseName=uchoteles`, `user`, `password`, `useSSL=false` y `allowPublicKeyRetrieval=true`. *Ping* correcto. JDBC Resource `jdbc/uchoteles` asociado a ese pool. Se puede crear desde la consola de administración o con estos comandos:
   - `asadmin create-jdbc-connection-pool --restype javax.sql.DataSource --datasourceclassname com.mysql.cj.jdbc.MysqlDataSource --property "serverName=localhost:port=3306:databaseName=uchoteles:user=root:password=root:useSSL=false:allowPublicKeyRetrieval=true" UCHotelesPool`
   - `asadmin ping-connection-pool UCHotelesPool`
   - `asadmin create-jdbc-resource --connectionpoolid UCHotelesPool jdbc/uchoteles`
3. **persistence.xml** en `UCHotelesCommon/src/main/resources/META-INF`, porque es el módulo en el que están las clases entidad (paso 1.d del enunciado). Unidad de persistencia `UCHotelesPU`, JTA, proveedor EclipseLink, `jta-data-source` `jdbc/uchoteles` y `eclipselink.ddl-generation` = `create-or-extend-tables`. Como `UCHotelesCommon.jar` va en `lib/` del `.ear`, la unidad de persistencia es visible desde `UCHotelesDAO`, que inyecta el `EntityManager` con `@PersistenceContext(unitName = "UCHotelesPU")`. Es la misma organización que el ejemplo `veIni`.
4. **Generación de la base de datos** (caso 3a de la guía: la base de datos no existe). Se crea vacía con `CREATE DATABASE uchoteles` y las tablas se generan solas al desplegar `UCHoteles.ear` por primera vez. Se ha comprobado con `DESCRIBE` que las seis tablas tienen las columnas y claves del apartado «Diseño de la base de datos», incluida la restricción única (`Hotel_FK`, `tipo`).

La guía recomienda cambiar `ddl-generation` a `none` cuando la base de datos ya está creada. Se deja en `create-or-extend-tables` porque, si la aplicación se despliega en otro equipo con la base de datos vacía (por ejemplo, para la corrección), crea las tablas. En un equipo donde ya existen no las modifica: solo escribe avisos en el registro de GlassFish.

---

### 7.4 Componentes DAO

El enunciado pide que los DAO sean lo más reutilizables e independientes de la aplicación y de la plataforma que se pueda. Por eso las operaciones comunes están en una clase genérica:

| Clase | Qué hace |
|---|---|
| `DAOGenerico<T>` (abstracta) | CRUD de cualquier entidad: `crea`, `modifica`, `elimina`, `porId`, y las consultas con nombre `lista` (todos los resultados) y `unico` (el primero o `null`). Solo usa la API estándar de JPA (`EntityManager`, `TypedQuery`), así que no depende de UCHoteles ni del proveedor. Traduce cualquier fallo de persistencia a `AccesoDatosException` (S20). |
| `HotelesDAO` (`@Stateless`) | `IHotelesDAOLocal` e `IHotelesDAORemote`. Cada operación de la interfaz es una llamada a `DAOGenerico`. Las búsquedas usan las consultas `Hotel.porNombre`, `Hotel.porLocalidad` (ordenada por nombre) y `Hotel.todos`. |
| `ReservasDAO` (`@Stateless`) | `IReservasDAOLocal` e `IReservasDAORemote`. `reservasPorHotel` usa `Reserva.porHotel`, que filtra por el identificador del hotel y ordena por identificador de reserva. Un hotel `null` o sin identificador (no guardado) da una lista vacía. |

Decisiones de implementación:

1. **Consultas con nombre en las entidades** (`@NamedQuery`) en lugar de cadenas JPQL en los DAO. GlassFish las comprueba al desplegar, y un error en una consulta impide el despliegue en vez de aparecer al usarla.
2. **`crea` y `modifica` usan `merge`.** La capa de negocio pasa entidades que ya no están en el contexto de persistencia: por ejemplo, `ProcesoReserva` guarda el hotel en una llamada y crea la reserva en otra. `merge` resuelve esas referencias (el hotel de la reserva, la habitación de cada línea) con las filas que ya existen, en lugar de intentar insertarlas otra vez. Se devuelve la entidad guardada, que ya tiene su identificador, y la capa de negocio usa ese valor (`confirmarReserva` devuelve `guardada.getId()`).
3. **`flush` en las operaciones que escriben.** Así los errores de la base de datos (por ejemplo, un nombre de hotel repetido) se producen dentro del DAO y llegan como `AccesoDatosException`, en lugar de aparecer al confirmar la transacción, cuando la operación ya ha devuelto.
4. **`elimina` busca la entidad por su identificador** y la borra. Si no existe, devuelve `null`. Las partes de la composición se borran con ella.
5. **Fallos de persistencia → `AccesoDatosException`.** Se captura cualquier `RuntimeException` del `EntityManager`: JPA lanza `PersistenceException`, pero EclipseLink también puede lanzar sus propias excepciones (`DatabaseException`), que no heredan de ella. Es lo que dice S20: «Error en acceso a datos» ante cualquier fallo de la capa de persistencia.
6. **Transacciones.** Los DAO no abren transacciones: usan las del contenedor (`REQUIRED` por defecto). Si un componente de negocio llama a varios DAO, todo va en la transacción de su método.
7. **Constructor para las pruebas.** Como los componentes de negocio en la 3.2, cada DAO tiene un constructor sin parámetros, que usa el contenedor, y otro que recibe el `EntityManager`, que usa la prueba unitaria.

---

### 7.5 Prueba unitaria de la capa DAO

Método escogido en el plan de pruebas: `ReservasDAO.reservasPorHotel`. Clase `ReservasDAOTest` (JUnit 5), en `UCHotelesDAO/src/test/java`.

El plan dice que los métodos DAO se prueban contra una base de datos de pruebas cargada con el Anexo 1. Para que la prueba sea unitaria, el DAO se prueba solo, sin servidor ni capa de negocio:

- base de datos de pruebas `uchoteles_test`, distinta de la de la aplicación;
- unidad de persistencia de pruebas `UCHotelesTestPU` (`src/test/resources/META-INF/persistence.xml`), `RESOURCE_LOCAL`, con EclipseLink 4.0.9 (la versión que lleva GlassFish 7.1.1) y Connector/J 8.0.30 como dependencias de prueba. Genera las tablas desde las entidades con `drop-and-create-tables`, así que la prueba también comprueba el mapeado;
- antes de cada caso se crean de nuevo las tablas y se carga el Anexo 1 (D = hoy + 30 días). Los hoteles reciben los identificadores 1, 2 y 3, y las reservas 1 a 4, como en el plan;
- el `EntityManager` se pasa al DAO por el constructor;
- URD.1e (base de datos no accesible): el `EntityManager` es un mock de Mockito que lanza `PersistenceException` en cualquier consulta, que es lo que pasa cuando no hay conexión. El plan lo prevé: las pruebas unitarias usan objetos mock para los recursos del entorno, como el `EntityManager`.

| Caso del plan | Método de prueba | Resultado esperado | ¿Pasa? |
|---|---|---|---|
| URD.1a | `testURD1a_hotelConVariasReservas` | Reservas {1, 2, 3}, sin la 4, cada una con sus líneas (tipo, número y precio) | Sí |
| URD.1b | `testURD1b_hotelConUnaReserva` | Reserva {4} | Sí |
| URD.1c | `testURD1c_hotelSinReservas` | Lista vacía | Sí |
| URD.1d | `testURD1d_hotelNoGuardado` | Lista vacía (hotel con id 99) | Sí |
| URD.1e | `testURD1e_baseDeDatosNoAccesible` | `AccesoDatosException` | Sí |

Ejecución con `mvn clean install`: **5 pruebas, 0 fallos, 0 errores**.

---

### 7.6 Prueba de integración entre la capa de negocio y la capa DAO

Paso 3 del enunciado: prueba de integración de `ProcesoReserva.seleccionarHabitaciones`, el mismo método que se probó de forma unitaria en la 3.2. Según el plan (nivel de integración 1), se reutilizan los casos UPR, que pasan a llamarse IPR, con los DAO reales en lugar de mocks.

Módulo nuevo `UCHotelesIntegracion` (empaquetado `jar`), como indica el tema 4.6 y el ejemplo Calculadora:

- dependencias de los módulos con los beans (`UCHotelesCommon`, `UCHotelesDAO`, `UCHotelesBusiness`) y de `glassfish-embedded-all` 7.1.1;
- `maven-failsafe-plugin` con el `argLine` de la guía. Las clases de prueba terminan en `IT` y se ejecutan en la fase `integration-test` (`mvn verify` o `mvn install`);
- `ProcesoReservaIT` crea el contenedor embebido `EJBContainer` con la propiedad `org.glassfish.ejb.embedded.glassfish.installation.root` = `GLASSFISH_HOME`, como el ejemplo `PeliculasDAOIT` del tema. Así el contenedor usa la fuente de datos `jdbc/uchoteles` configurada en GlassFish. Los componentes se obtienen por JNDI con su vista `Remote`;
- antes de cada caso se borra la base de datos y se carga el Anexo 1 a través de los propios DAO (`creaHotel`, `creaReserva`, `eliminaReserva`, `eliminaHotel`), y se busca una instancia nueva de `ProcesoReserva`, que es `@Stateful`.

| Caso | Método de prueba | Resultado esperado | ¿Pasa? |
|---|---|---|---|
| IPR.1a | `testIPR1a_unTipoNIgualALibres` | 270.0. Además, al confirmar se guarda la reserva en MySQL: Hotel Sardinero, D → D+3, DOBLE × 1 a 90 €, cliente 44444444D, importe 270 € | Sí |
| IPR.1b | `testIPR1b_unTipoNIgualA1` | 180.0, sin guardar nada | Sí |
| IPR.1c | `testIPR1c_variosTipos` | 630.0 | Sí |
| IPR.1d | `testIPR1d_unaNocheYReservaQueTerminaElDiaDeEntrada` | 240.0 | Sí |
| IPR.1e | `testIPR1e_nIgualALibresMasUno` | `HabitacionNoDisponibleException` (INDIVIDUAL) | Sí |
| IPR.1f | `testIPR1f_nMayorQueLibres` | `HabitacionNoDisponibleException` (DOBLE) | Sí |
| IPR.1g | `testIPR1g_tipoConCeroLibres` | `HabitacionNoDisponibleException` (SUITE) | Sí |
| IPR.1h | `testIPR1h_tipoQueNoExisteEnElHotel` | `HabitacionNoDisponibleException` (JUNIOR_SUITE) | Sí |
| IPR.1i | `testIPR1i_nIgualA0` | `OperacionNoValidaException` | Sí |
| IPR.1j | `testIPR1j_seleccionVacia` | `OperacionNoValidaException` | Sí |
| IPR.1k | `testIPR1k_sinConsultaPrevia` | `OperacionNoValidaException` | Sí |

En los casos no válidos se comprueba también que no queda selección (`confirmarReserva` lanza `OperacionNoValidaException`) y que en la base de datos siguen las 4 reservas del Anexo 1.

**IPR.1l no se automatiza.** UPR.1l simula un fallo del DAO con un mock. En la integración los DAO son reales y el fallo exigiría parar MySQL en mitad de la prueba, después de cargar los datos, lo que no se puede hacer desde la clase de prueba. Ese camino queda cubierto por URD.1e (el DAO convierte el fallo en `AccesoDatosException`) y UPR.1l (`seleccionarHabitaciones` la propaga), y se comprobará de extremo a extremo con las pruebas de aceptación A1.h–A1.j sobre la aplicación desplegada.

Ejecución: **11 pruebas, 0 fallos, 0 errores**.

Requisitos para ejecutarla: MySQL arrancado, la variable de entorno `GLASSFISH_HOME` apuntando a `glassfish7/glassfish` y **el dominio de GlassFish parado**. El contenedor embebido usa la configuración de la instalación y abre los mismos puertos (por ejemplo, el 3700 de IIOP para las vistas `Remote`); con el dominio arrancado no puede desplegar los beans. Para compilar sin ejecutarla: `mvn clean install -DskipITs`.

---

### 7.7 Despliegue conjunto e integración continua

- **Despliegue.** `UCHoteles.ear` contiene `lib/UCHotelesCommon.jar` (con las entidades y `persistence.xml`), `UCHotelesDAO.jar` y `UCHotelesBusiness.jar`. Se despliega con `asadmin deploy --force=true UCHoteles.ear`. GlassFish crea las tablas, registra los 5 beans y los DAO reciben el `EntityManager` de `UCHotelesPU`. `UCHotelesIntegracion` no se empaqueta: solo contiene pruebas.
- **Estado de la base de datos.** Tras ejecutar la prueba de integración, la base de datos `uchoteles` queda con el Anexo 1 (fechas respecto al día de la ejecución), que es el estado inicial de las pruebas de aceptación.
- **GitHub Actions.** El workflow ejecuta `mvn -B clean package`, que pasa las pruebas unitarias (también la de la capa DAO) pero no las de integración, que necesitan GlassFish instalado. Para la prueba de la capa DAO se añade al workflow un contenedor de servicio `mysql:8.0.30` con la base de datos `uchoteles_test`, con las mismas credenciales que en local.

---

### 7.8 Entorno

- MySQL 8.0.30 está instalado a partir del archivo ZIP oficial (`mysql-8.0.30-winx64.zip`, sin instalador) en `C:\Users\Usuario\mysql`, con `my.ini` y la carpeta `data` ahí mismo. Se arranca con `mysqld --defaults-file=C:\Users\Usuario\mysql\my.ini`. La guía recomienda instalarlo como servicio de Windows que arranque con el equipo, lo que necesita permisos de administrador; se puede registrar después con `mysqld --install MySQL80 --defaults-file=C:\Users\Usuario\mysql\my.ini` desde una consola de administrador.
- Bases de datos: `uchoteles` (aplicación y prueba de integración) y `uchoteles_test` (prueba unitaria de la capa DAO). Usuario `root`, contraseña `root`, como el ejemplo de la guía. Son credenciales de un MySQL local de prácticas.

---

## 8. Capa de presentación web (práctica 3.4)

La práctica 3.4 desarrolla la parte de la interfaz web que corresponde a realizar una reserva (CU-03, que incluye CU-01 y CU-02), la despliega con el resto de la aplicación y la comprueba con las pruebas de aceptación del plan. El enunciado dice que basta con esa funcionalidad, así que las vistas de consultar y cancelar reservas y las del gerente no se implementan. La práctica 3.5 añade una vista del gerente sin funcionalidad, para el control de accesos.

---

### 8.1 Diseño de la interfaz

Se parte de la propuesta de interfaz de la especificación, con los cambios de los supuestos S8 y S9: la lista de hoteles muestra nombre, categoría y dirección; no existe el tipo «Triple»; y se piden todos los datos de `DatosCliente` y `DatosPago`. El botón *Gestionar Reservas* de la propuesta no se incluye, porque lleva a una parte que no se implementa.

#### 8.1.1 Vistas (Facelets)

| Vista | Qué muestra | Qué introduce el usuario | Pasos de CU-03 |
|---|---|---|---|
| `index.xhtml` | Central de Reservas | Nombre del hotel o localidad | 1 (CU-01 y CU-02) |
| `hoteles.xhtml` | Hoteles encontrados: nombre, categoría y dirección | Fechas de entrada y salida, y el hotel | 1, 2 y 3 |
| `disponibilidad.xhtml` | Hotel, fechas y tipos con habitaciones libres: tipo, libres y precio por noche | Número de habitaciones de cada tipo | 4, 5 y 6 |
| `datosReserva.xhtml` | Importe total | Datos del cliente y de la tarjeta | 8 y 9 |
| `confirmacion.xhtml` | Identificador de la reserva | — | 10 |

Las cinco usan la plantilla `WEB-INF/templates/layout.xhtml`, que pone el título, los mensajes de error generales (`h:messages`) y el pie.

![Figura 4. Lista de hoteles](capturas/3.4-hoteles.png)

![Figura 5. Disponibilidad de habitaciones](capturas/3.4-disponibilidad.png)

![Figura 6. Datos de la reserva](capturas/3.4-datosReserva.png)

#### 8.1.2 Conversión y validación

Los mensajes de cada campo se muestran a su lado con `h:message`.

| Campo | Conversión | Validación |
|---|---|---|
| Fechas de entrada y salida | `f:convertDateTime` a `LocalDate`. El campo es `type="date"`, así que el navegador muestra un calendario | Obligatorias |
| Número de habitaciones | Automática a `int` | Obligatorio y no negativo (`f:validateLongRange`) |
| Nombre, primer apellido | — | Obligatorios. El segundo apellido es opcional |
| DNI | — | Obligatorio, 8 cifras y una letra mayúscula (`f:validateRegex`) |
| Email | — | Obligatorio, con formato de dirección de correo (`f:validateRegex`) |
| Tipo de tarjeta | Automática al enumerado `TipoTarjeta` | Obligatorio, se elige de una lista |
| Número de tarjeta y CVC | — | Obligatorios, de 13 a 19 cifras y de 3 o 4 cifras (`f:validateRegex`) |
| Mes y año de caducidad | Automática a `Integer` | Obligatorios. Mes de 1 a 12 y año no anterior al actual (`f:validateLongRange`) |
| Precios e importe (salida) | `f:convertNumber`, dos decimales y € | — |

Solo se comprueba el formato. Las reglas de negocio (fechas válidas, habitaciones suficientes, bloqueo) las comprueba `ProcesoReserva` y la vista muestra el mensaje de la excepción. No se comprueba la letra del DNI ni la tarjeta contra ningún sistema externo (S8).

#### 8.1.3 Navegación

![Figura 7. Navegación entre las vistas](capturas/3.4-navegacion.png)

| Desde | Acción | Si va bien | Si hay error |
|---|---|---|---|
| `index` | *Buscar* | `hoteles` | `index`: "Hotel no encontrado", "No existen hoteles para esa localidad" o "Error en acceso a datos" |
| `hoteles` | *Consultar disponibilidad* | `disponibilidad` | `hoteles`: "No hay disponibilidad, pruebe otras fechas", "Operación no válida: fechas no válidas" o "Error en acceso a datos" |
| `hoteles` | *Inicio* | `index` | — |
| `disponibilidad` | *Reservar* | `datosReserva` | `disponibilidad`: "Habitación de tipo XXXX no disponible", "Operación no válida: no se ha seleccionado ninguna habitación" o "Error en acceso a datos" |
| `disponibilidad` | *Volver* | `hoteles` | — |
| `datosReserva` | *Enviar* | `confirmacion` | `disponibilidad`, con las habitaciones libres actualizadas: "Habitación de tipo XXXX no disponible" o "Tiempo de bloqueo agotado, vuelva a seleccionar las habitaciones". `datosReserva`: "Error en acceso a datos" |
| `datosReserva` | *Volver* | `disponibilidad` | — |
| `confirmacion` | *Cerrar* | `index`, con una sesión nueva | — |

Cuando una acción va bien se navega con redirección (`?faces-redirect=true`). Así la dirección del navegador es la de la página que se ve y, al recargar la confirmación, no se vuelve a enviar la reserva. Cuando hay un error no se redirige, para que el mensaje no se pierda.

Si se escribe a mano la dirección de una vista sin haber pasado por las anteriores, `f:viewAction` lleva a `index`. También se vuelve a `index` si ha caducado la sesión (`ViewExpiredException` en `web.xml`).

#### 8.1.4 Backing Beans

Hay un Backing Bean, `ReservaBean`, que realiza la parte de reservar del componente `VistaUsuario` de la arquitectura.

| Aspecto | Diseño |
|---|---|
| Alcance | `@SessionScoped`. La reserva ocupa varias páginas y `ProcesoReserva` guarda el estado de cada cliente: hace falta una instancia del bean de negocio por sesión |
| Dependencias con la capa de negocio (`@EJB`) | `IConsultaHotelesLocal` (`GestionHoteles`) e `IRealizarReservaLocal` (`ProcesoReserva`) |
| Atributos de entrada | `nombre`, `localidad`, `fechaEntrada`, `fechaSalida`, `cliente`, `pago`, `mesCaducidad`, `anhoCaducidad` |
| Atributos de salida | `hoteles`, `hotel`, `importe`, `idReserva` |
| Atributo de entrada y salida | `lineas`: lista de `LineaSeleccion`, una por fila de la tabla de disponibilidad |

| Operación | Operación de negocio |
|---|---|
| `doBuscar()` | `hotelPorNombre` si se ha escrito un nombre; si no, `hotelesPorLocalidad` |
| `doConsultarDisponibilidad(hotel)` | `consultarDisponibilidad` |
| `doReservar()` | `seleccionarHabitaciones`, con los tipos en los que se ha pedido al menos una habitación |
| `doEnviar()` | `confirmarReserva`. Si la selección ya no vale, `consultarDisponibilidad` otra vez |
| `doCerrar()` | Ninguna. Cierra la sesión |

`LineaSeleccion` no es un Backing Bean. Es una clase auxiliar que une una `DisponibilidadHabitacion` con el número de habitaciones que escribe el usuario.

Decisiones:

1. **Sin lógica de negocio en la capa web.** El bean no calcula importes ni comprueba disponibilidad. Los mensajes salen de las excepciones de negocio. Solo los resultados vacíos, que no son excepciones, se traducen en el bean al mensaje de la especificación.
2. **Vista `Local`.** La capa web se despliega en el mismo `.ear` que la de negocio.
3. **Datos personales.** Al confirmar, los datos del cliente y de la tarjeta se quitan de la sesión.
4. **Sesión de 30 minutos**, más larga que los 10 de bloqueo (S2). Así, quien tarda más de 10 minutos ve el mensaje de bloqueo agotado y no una sesión caducada.

---

### 8.2 Módulo Maven y despliegue

- **`UCHotelesWeb`** (empaquetado `war`) contiene toda la capa web: los Facelets, `ReservaBean`, `LineaSeleccion` y `web.xml`. Genera `UCHotelesWeb.war`.
- **`UCHotelesEAR`** lo incluye como `webModule`, con la raíz `/UCHoteles`. `UCHoteles.ear` contiene ya los cuatro artefactos de la Figura 5 de la especificación.
- La dependencia de `UCHotelesCommon` es `provided`, porque ya está en `lib/` del `.ear`. Si fuera también en `WEB-INF/lib`, las entidades y `persistence.xml` estarían repetidos.
- `web.xml` declara el `Faces Servlet`, la página inicial, la duración de la sesión y la codificación UTF-8 de los formularios, necesaria para buscar "Hotel Bahía".

Despliegue: `asadmin deploy --force=true UCHotelesEAR/target/UCHoteles.ear`. La aplicación queda en `http://localhost:8081/UCHoteles/`.

**Cambio en la fuente de datos.** Al probar A1.h se vio que, después de parar y arrancar MySQL, la aplicación seguía dando "Error en acceso a datos", porque el pool conservaba las conexiones antiguas. Se ha activado la validación de conexiones, que las comprueba antes de usarlas:

- `asadmin set resources.jdbc-connection-pool.UCHotelesPool.connection-validation-method=auto-commit`
- `asadmin set resources.jdbc-connection-pool.UCHotelesPool.is-connection-validation-required=true`

---

### 8.3 Pruebas de aceptación

Se han ejecutado los diez casos de Reservar del plan de pruebas (apartado «Pruebas de aceptación: CU-03 Reservar») sobre la aplicación desplegada en GlassFish, con MySQL y Google Chrome. Los datos de prueba son los del Anexo 1 y se cargan con `UCHotelesAceptacion/src/test/resources/anexo1.sql`.

| Caso | Resultado obtenido | ¿Pasa? | En `ReservarIT` |
|---|---|---|---|
| A1.a | INDIVIDUAL 2 libres a 60 € y DOBLE 1 libre a 90 €, sin SUITE. Importe 450 €. Reserva 5 guardada con sus datos | Sí | Sí |
| A1.b | Dos hoteles en Santander. DOBLE 3 libres a 80 €. Importe 480 €. Reserva 5 | Sí | Sí |
| A1.c | "No hay disponibilidad, pruebe otras fechas" | Sí | Sí |
| A1.d | "Habitación de tipo DOBLE no disponible". No se guarda nada | Sí | Sí |
| A1.e | El primer cliente obtiene la reserva 5. El segundo ve "Habitación de tipo DOBLE no disponible" y su reserva no se guarda | Sí | Sí |
| A1.f | Importe 180 €. Tras 10 minutos y 11 segundos de espera: "Tiempo de bloqueo agotado, vuelva a seleccionar las habitaciones". No se guarda la reserva y se puede volver a seleccionar | Sí | No |
| A1.g | "Operación no válida: fechas no válidas". No se muestra disponibilidad | Sí | Sí |
| A1.h | "Error en acceso a datos" con MySQL parado | Sí | No |
| A1.i | "Error en acceso a datos" con MySQL parado | Sí | No |
| A1.j | "Error en acceso a datos" con MySQL parado. Al arrancarlo, la reserva no existe | Sí | No |

Los cuatro casos que no están en `ReservarIT` se ejecutaron con Chrome manejado por un script aparte, esperando de verdad los 10 minutos o parando MySQL. En A1.h, A1.i y A1.j se comprobó además que, al volver a arrancar MySQL, se puede repetir la acción y seguir con la reserva.

![Figura 8. Caso A1.d: no hay habitaciones suficientes](capturas/3.4-errorTipo.png)

![Figura 9. Caso A1.f: bloqueo agotado](capturas/3.4-bloqueo.png)

---

### 8.4 Automatización con Selenium

El enunciado pide automatizar al menos una prueba de aceptación. Se automatizan seis: A1.a a A1.e y A1.g. Las otras cuatro exigen esperar 10 minutos o parar el servidor MySQL.

Están en la clase `ReservarIT` (JUnit 5 y Selenium 4.55.0) del módulo `UCHotelesAceptacion`:

- antes de cada caso se carga el Anexo 1 con `anexo1.sql`, como pide el plan;
- cada caso maneja Google Chrome como lo haría el usuario y comprueba lo que se ve en la página. A1.e abre dos navegadores;
- donde el plan dice qué queda guardado, se comprueba también en la base de datos.

Es un módulo aparte de `UCHotelesIntegracion` porque necesita la aplicación desplegada y el dominio de GlassFish **arrancado**, mientras que el contenedor embebido lo necesita **parado**. Por eso no se ejecuta en un `mvn install` normal, sino solo si se pide:

- `mvn verify -pl UCHotelesAceptacion -DskipAceptacion=false`
- con `-Dheadless=true` no se abre la ventana del navegador.

Resultado: **6 pruebas, 0 fallos, 0 errores**.

Selenium Manager, incluido en Selenium, descarga el ChromeDriver que corresponde a la versión de Chrome instalada. `anexo1.sql` borra todo lo que haya en la base de datos `uchoteles`. Como cambia los datos sin pasar por JPA, si GlassFish lleva arrancado desde otro día hay que volver a desplegar la aplicación antes de las pruebas, para vaciar la caché de EclipseLink.

GitHub Actions compila estas pruebas, pero no las ejecuta, porque allí no hay GlassFish.

---

## 9. Seguridad (práctica 3.5)

La práctica 3.5 restringe el acceso a las páginas y a los métodos de los componentes de negocio según el rol del usuario. La seguridad es declarativa: la aplica el contenedor a partir de las anotaciones de los beans y de `web.xml`, sin código propio.

---

### 9.1 Política de control de accesos

La especificación dice que cualquier usuario puede realizar y gestionar reservas, y que los gerentes gestionan los hoteles. De ahí salen los roles:

| Actor | Rol | Acceso |
|---|---|---|
| Usuario | Ninguno. No se identifica | Buscar hoteles, reservar, y consultar y cancelar una reserva (CU-01 a CU-05) |
| Gerente Hotel | `GERENTE` | Lo anterior y además las reservas de un hotel y la gestión de sus tipos de habitación (CU-07 a CU-10) |

CU-06 (Consultar hotel) usa la misma operación pública que CU-01, `hotelPorNombre`. Su vista sí queda en la zona de gerentes.

Quien reserva no necesita una cuenta: la especificación no pide registrarse, y para consultar o cancelar una reserva hay que dar su identificador y el DNI. Cualquier gerente puede gestionar cualquier hotel (S13).

---

### 9.2 Usuarios en GlassFish

Se dan de alta en el realm `file` de GlassFish, el que se usa por defecto:

| Usuario | Grupo | Para qué |
|---|---|---|
| `gerente1`, `gerente2` | `GERENTE` | Gerentes |
| `cliente1` | `USUARIO` | Usuario identificado que no es gerente. Sirve para comprobar que se le deniega el acceso |

Son usuarios de prueba y la contraseña de cada uno es su propio nombre. Se crean desde la consola de administración (*Configurations > server-config > Security > Realms > file > Manage Users*) o con `asadmin create-file-user --groups GERENTE --authrealmname file gerente1`.

El rol se llama igual que el grupo, así que no hace falta un descriptor `glassfish-web.xml` ni `glassfish-ejb-jar.xml` que los relacione. Para eso GlassFish tiene que tener activada la opción *Default Principal To Role Mapping* (*server-config > Security*), que en este servidor lo está. Se comprueba con `asadmin get configs.config.server-config.security-service.activate-default-principal-to-role-mapping`.

---

### 9.3 Capa de negocio

Los beans se anotan con `@PermitAll` en la clase, y las operaciones del gerente con `@RolesAllowed("GERENTE")`, que tiene prioridad sobre la anotación de la clase:

| Componente | Operaciones públicas (`@PermitAll`) | Solo `GERENTE` (`@RolesAllowed`) |
|---|---|---|
| `GestionHoteles` | `hotelPorNombre`, `hotelesPorLocalidad` | `anhadirTipoHabitacion`, `modificarHabitaciones`, `eliminarTipoHabitacion` |
| `GestionReservas` | `consultarReserva`, `cancelarReserva` | `reservasHotel` |
| `ProcesoReserva` | Todas | — |

`@PermitAll` es el valor por defecto. Se escribe para que se vea que el acceso público es intencionado. Si alguien sin el rol llama a una operación del gerente, el contenedor lanza `EJBAccessException` y el método no se ejecuta. Las interfaces y la lógica de negocio no cambian.

---

### 9.4 Capa de presentación web

La configuración está en `web.xml`:

- **`security-constraint`** sobre `/gerente/*`: solo entra el rol `GERENTE` y siempre por HTTPS (`CONFIDENTIAL`), porque se envía una contraseña. GlassFish redirige del puerto 8081 al 8181.
- **`login-config`** de tipo `FORM` con el realm `file`, la página `login.xhtml` y la página de error `error.xhtml`.
- **`security-role`** con el rol `GERENTE`.

El resto de páginas no tiene restricción, así que se puede reservar sin identificarse.

| Vista nueva | Qué muestra |
|---|---|
| `gerente/gerente.xhtml` | La vista del gerente, con un mensaje y el nombre del usuario, como permite el enunciado. No tiene funcionalidad |
| `login.xhtml` | Formulario de usuario y contraseña (`j_security_check`) |
| `error.xhtml` | "Usuario o contraseña incorrectos" y un enlace para volver a intentarlo |

En `index.xhtml` se añade el enlace *Acceso gerentes*. El certificado de GlassFish es autofirmado, así que el navegador muestra un aviso la primera vez.

![Figura 10. Página de acceso de los gerentes](capturas/3.5-login.png)

![Figura 11. Vista del gerente](capturas/3.5-gerente.png)

---

### 9.5 Comprobación del control de accesos

**Capa web.** Clase `SeguridadIT` de `UCHotelesAceptacion`, con Selenium sobre la aplicación desplegada:

| Caso | Acción | Resultado obtenido | ¿Pasa? |
|---|---|---|---|
| S1.a | Abrir la vista del gerente sin identificarse | Página de acceso, por HTTPS | Sí |
| S1.b | Entrar como `gerente1` | Vista del gerente | Sí |
| S1.c | Entrar como `gerente1` con otra contraseña | "Usuario o contraseña incorrectos" | Sí |
| S1.d | Entrar como `cliente1` | Error 403, acceso prohibido | Sí |
| S1.e | Abrir la página de inicio | Se muestra sin pedir usuario | Sí |

![Figura 12. Caso S1.d: usuario sin el rol GERENTE](capturas/3.5-prohibido.png)

**Capa de negocio.** Clase `SeguridadIT` de `UCHotelesIntegracion`, con el contenedor embebido. Da de alta sus propios usuarios en ese contenedor y llama a los beans por su vista `Remote`, sin pasar por la web:

| Caso | Usuario | Operaciones públicas | Operaciones del gerente | ¿Pasa? |
|---|---|---|---|---|
| S2.a | Sin identificar | Permitidas | `EJBAccessException` | Sí |
| S2.b | `cliente1` | Permitidas | `EJBAccessException` | Sí |
| S2.c | `gerente1` | Permitidas | Permitidas | Sí |

Las operaciones públicas que se comprueban son las cuatro de `GestionHoteles` y `GestionReservas`. Las de `ProcesoReserva` las cubren `ProcesoReservaIT` y `ReservarIT`, que reservan sin identificarse.

Resultado: **8 pruebas, 0 fallos, 0 errores**. También se han repetido las pruebas de las prácticas anteriores (unitarias, `ProcesoReservaIT` y `ReservarIT`) y siguen pasando.

Se ejecutan con los mismos comandos y requisitos que las demás pruebas de su módulo. Como ahora hay dos clases con contenedor embebido en `UCHotelesIntegracion`, cada una se ejecuta en su propia máquina virtual (`reuseForks` a `false`).
