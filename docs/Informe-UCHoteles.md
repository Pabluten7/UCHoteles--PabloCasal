# UCHoteles: arquitectura, diseño detallado y plan de pruebas

## 1. Introducción

En este informe recojo los resultados de la práctica 3.1 de UCHoteles: la arquitectura y el diseño detallado definitivos, y el plan de pruebas del caso de uso Reservar. El diseño ya incluye las correcciones que me pidieron sobre la primera versión. También resumo cómo lo he llevado a Jakarta EE en las prácticas 3.2 a 3.5.

La aplicación se construye con Maven, usa MySQL y se despliega en GlassFish. En el README del repositorio explico cómo compilarla, desplegarla y pasar las pruebas.

## 2. Supuestos

La especificación deja algunos puntos abiertos, así que al empezar el diseño tuve que tomar estas decisiones. En el resto del informe me refiero a ellas por su número.

| Nº | Tema | Supuesto |
|------|-------------------|---------------------------------------------------------------------------|
| S1 | Habitaciones libres | `Habitacion.disponibles` es el total de habitaciones de ese tipo en el hotel. Libres en unas fechas = `disponibles` menos las habitaciones de ese tipo en las reservas que se solapan. El día de salida no cuenta como noche ocupada. |
| S2 | Bloqueo de 10 minutos | La selección se guarda en un componente con estado, uno por cliente, junto con la hora. La reserva solo se guarda en la base de datos al confirmar, y antes se vuelve a comprobar la disponibilidad. Si pasan más de 10 minutos hay que volver a seleccionar. **Limitación aceptada:** durante esos minutos otro cliente puede ocupar las habitaciones. En ese caso se avisa al confirmar. |
| S3 | Importe | Suma de precio por noche × número de habitaciones × noches de cada tipo, con el precio del momento de reservar. |
| S4 | Tipos de los atributos | En la arquitectura se usan tipos independientes de la tecnología. Se concretan en el diseño detallado. |
| S5 | Multiplicidades | Donde el modelo no indica multiplicidad se toma 1. |
| S6 | Fechas válidas | La entrada no es anterior a hoy y la salida es posterior a la entrada. |
| S7 | Identificador de la reserva | Es un número que genera el sistema al guardarla. |
| S8 | Datos del cliente | Se piden todos los del modelo de dominio. La tarjeta no se valida contra ningún sistema externo. |
| S9 | Interfaz propuesta | No se incluye el tipo «Triple» ni *Modificar Reserva*, que no están en el dominio ni en los casos de uso. La lista de hoteles muestra nombre, categoría y dirección. |
| S10 | Nombres de los casos de uso | Se usan los del texto de la especificación, no los del diagrama. |
| S11 | Errores sin texto | En CU-08 y CU-10 se muestra "Operación no válida" y el motivo. |
| S12 | Búsquedas | Son exactas. El nombre del hotel es único. |
| S13 | Gerentes | Cualquier gerente puede gestionar todos los hoteles. |
| S14 | Eliminar un tipo de habitación | No se puede si alguna reserva lo incluye. |
| S15 | Modificar habitaciones | El precio tiene que ser mayor que 0 y las disponibles no pueden ser negativas. |
| S16 | Añadir un tipo de habitación | No puede existir ya en el hotel y cumple lo mismo que S15. |
| S17 | Cancelar | Se permite si faltan 2 días o más para la entrada. |
| S18 | Reservas de un hotel | Se ordenan por fecha de entrada. |
| S19 | Modelo `.mdj` | Si no coincide con el PDF, valen las figuras del PDF. |
| S20 | Fallos de la base de datos | Cualquier fallo de persistencia muestra "Error en acceso a datos". |

## 3. Arquitectura

He organizado la aplicación en tres capas: presentación, negocio y acceso a datos. Cada capa solo usa la inmediatamente inferior, y siempre a través de sus interfaces, de modo que la presentación nunca accede a los DAO. En este nivel he evitado cualquier elemento de la tecnología.

![Figura 1. Diagrama de componentes](diagramas/3.1-componentes.png)

- **VistaUsuario** y **VistaGerente**: la interfaz de cada actor. No tienen lógica de negocio.
- **GestionHoteles**: búsqueda de hoteles y gestión de sus tipos de habitación.
- **ProcesoReserva**: el proceso de reservar. Es el único componente con estado, porque recuerda el hotel, las fechas, la selección y su hora (S2).
- **GestionReservas**: consulta y cancelación de una reserva, y reservas de un hotel.
- **HotelesDAO** y **ReservasDAO**: CRUD y consultas simples. He puesto un DAO por entidad raíz: las habitaciones se guardan con su hotel, y las líneas, el cliente y el pago con su reserva.

### 3.1 Interfaces

He separado las interfaces de negocio por responsabilidad y por actor, sin repetir operaciones.

![Figura 2. Interfaces de la capa de negocio](diagramas/3.1-interfaces-negocio.png){600}

![Figura 3. Interfaces de la capa DAO, tipo de datos y excepciones](diagramas/3.1-interfaces-dao.png){480}

Todas las operaciones pueden lanzar `AccesoDatosException`. Las de negocio lanzan además estas excepciones:

| Excepción | Cuándo | Operaciones |
|--------------------------------------|---------------------------------|-----------------------------|
| `OperacionNoValidaException` | Datos no válidos o pasos fuera de orden (S6, S14, S15, S16) | Las de `IGestionHoteles` y las de `IRealizarReserva` |
| `HabitacionNoDisponibleException` | No quedan suficientes habitaciones de un tipo | `seleccionarHabitaciones`, `confirmarReserva` |
| `BloqueoCaducadoException` | Han pasado más de 10 minutos (S2) | `confirmarReserva` |
| `ReservaNoAccesibleException` | La reserva no es de ese DNI | `consultarReserva`, `cancelarReserva` |
| `LimiteCancelacionException` | Faltan menos de 2 días para la entrada (S17) | `cancelarReserva` |

Cuando una búsqueda no encuentra nada no lanzo excepción: devuelvo vacío y es la vista la que muestra el mensaje de la especificación.

### 3.2 Soporte a los casos de uso

| Caso de uso | Operaciones de negocio | Operaciones DAO |
|------------------------------------|--------------------------------|--------------------------------|
| CU-01 Buscar hotel por nombre y CU-06 Consultar hotel | `hotelPorNombre` | `hotelPorNombre` |
| CU-02 Buscar hotel por localidad | `hotelesPorLocalidad` | `hotelesPorLocalidad` |
| CU-03 Reservar | `consultarDisponibilidad`, `seleccionarHabitaciones` y `confirmarReserva` | `hotelPorNombre`, `reservasPorHotel`, `creaReserva` |
| CU-04 Consultar reserva | `consultarReserva` | `reservaPorId` |
| CU-05 Cancelar reserva | `cancelarReserva` | `reservaPorId`, `eliminaReserva` |
| CU-07 Consultar reservas por hotel | `reservasHotel` | `hotelPorNombre`, `reservasPorHotel` |
| CU-08 Modificar habitaciones disponibles | `modificarHabitaciones` | `hotelPorNombre`, `modificaHotel` |
| CU-09 Añadir tipo de habitación | `anhadirTipoHabitacion` | `hotelPorNombre`, `modificaHotel` |
| CU-10 Eliminar tipo de habitación | `eliminarTipoHabitacion` | `hotelPorNombre`, `reservasPorHotel`, `modificaHotel` |

Los datos que necesita cada caso de uso están en el modelo del apartado siguiente.

## 4. Diseño detallado

### 4.1 Dominio

![Figura 4. Diagrama de clases del diseño detallado](diagramas/3.1-diseno-detallado.png)

Estos son los cambios que he hecho sobre el modelo de dominio de la especificación:

- He añadido un `id` a las clases persistentes y he dado tipo a los atributos. Las asociaciones con enumeraciones pasan a ser atributos.
- `ReservaTipoHabitacion` era una clase asociación y la he convertido en una clase normal, parte de la reserva. Guarda el precio por noche, para que el importe no cambie si después el gerente cambia los precios.
- El importe es derivado: se calcula con las líneas de la reserva y `numNoches()` (S3).
- La asociación entre hotel y reserva la he hecho navegable solo de `Reserva` a `Hotel`. Así, cargar un hotel no carga todas sus reservas: se piden con `reservasPorHotel`.
- Hotel–Habitacion y Reserva con sus líneas, cliente y pago son composiciones: las partes se guardan y se borran con el todo.
- He añadido `DisponibilidadHabitacion`, un tipo de datos nuevo, con una habitación y las que quedan libres. No se guarda, porque depende de las fechas.
- He llamado a los literales de `Categoria` `ONE_STAR`, `TWO_STARS`…, porque un identificador no puede empezar por un número.

### 4.2 Negocio y persistencia

`GestionHoteles` y `GestionReservas` son EJB `@Stateless`, y `ProcesoReserva` es `@Stateful`. Cada interfaz tiene una vista `Local`, que es la que usa la aplicación, y otra `Remote`. Los DAO son `@Stateless` y usan JPA. La Figura 5 muestra las clases de negocio y el *backing bean* de la web, y la Figura 6, las de la capa DAO.

![Figura 5. Clases de la capa de negocio y de la capa web](diagramas/3.1-impl-negocio-web.png)

![Figura 6. Clases de la capa DAO](diagramas/3.1-impl-dao.png){560}

El modelo de datos que genera JPA tiene estas tablas:

| Tabla | Columnas | Claves foráneas |
|-------------------------|-------------------------------------------|--------------------------------|
| `Hoteles` | `ID`, `nombre`, `direcc`, `localid`, `categ` | — |
| `Habitaciones` | `ID`, `tipo`, `precio`, `dispon` | `Hotel_FK` |
| `Reservas` | `ID`, `fEntrada`, `fSalida` | `Hotel_FK`, `DatosCliente_FK`, `DatosPago_FK` |
| `ReservasTipoHabitacion` | `ID`, `numHab`, `precio` | `Reserva_FK`, `Habitacion_FK` |
| `DatosClientes` | `ID`, `dni`, `nombre`, `apellid1`, `apellid2`, `email` | — |
| `DatosPagos` | `ID`, `tipo`, `numTarj`, `cvc`, `mesCad`, `anhoCad` | — |

He limitado las columnas a 8 caracteres, salvo cuatro claves foráneas, en las que he preferido respetar el patrón `<NombreClase_FK>`.

### 4.3 Web

He implementado la parte de Reservar, que es la que pide la práctica 3.4, con cinco vistas que comparten una plantilla.

![Figura 7. Navegación entre las vistas](capturas/3.4-navegacion.png){470}

Hice el backing bean `ReservaBean` de sesión porque la reserva ocupa varias páginas y cada cliente necesita su propio `ProcesoReserva`. La vista valida el formato de los campos y `ProcesoReserva` comprueba las reglas de negocio. Si algo falla, la página muestra el mensaje.

### 4.4 Secuencia de Reservar

En la Figura 8 se ve cómo colaboran las capas en el caso de uso Reservar. El cliente hace tres llamadas a `ProcesoReserva`, porque entre una y otra elige en la web. Vuelvo a calcular la disponibilidad al seleccionar y al confirmar, porque otro cliente ha podido reservar entre medias (S2).

![Figura 8. Diagrama de secuencia de Reservar](diagramas/3.1-secuencia-reservar.png)

### 4.5 Seguridad y usuarios

Reservar es público. El rol `GERENTE` protege dos cosas:

- **Negocio:** las tres operaciones de `IGestionHoteles` y `reservasHotel` llevan `@RolesAllowed("GERENTE")`. Las demás son `@PermitAll`.
- **Web:** `web.xml` protege `/gerente/*`, con formulario de acceso y HTTPS. La vista del gerente solo muestra un mensaje, como permite el enunciado.

Para probarlo creé estos usuarios en el realm `file` de GlassFish. La contraseña de cada uno es su propio nombre:

| Usuario | Grupo | Para qué |
|-------------------------|--------------------|-------------------------------------------------------|
| `gerente1`, `gerente2` | `GERENTE` | Entran en la zona de gerentes |
| `cliente1` | `USUARIO` | Comprobar que sin el rol se deniega el acceso |

### 4.6 Despliegue

Todo se despliega en `UCHoteles.ear`, que contiene `UCHotelesWeb.war`, `UCHotelesBusiness.jar`, `UCHotelesDAO.jar` y `UCHotelesCommon.jar` (dominio, interfaces y excepciones). GlassFish accede a MySQL con el recurso `jdbc/uchoteles`. La web está en `http://localhost:8081/UCHoteles/`, y la zona de gerentes, en el puerto 8181.

![Figura 9. Diagrama de despliegue](diagramas/3.1-despliegue.png){560}

## 5. Plan de pruebas

El plan cubre el caso de uso Reservar y todas las pruebas parten de los datos del Anexo. Doy las fechas respecto a **D = hoy + 30 días**, porque las reservas tienen que ser futuras.

### 5.1 Pruebas de aceptación: Reservar

`C1` son los datos válidos de un cliente: 44444444D, Laura Ruiz Gómez, laura@correo.es, VISA 4111111111111111, CVC 123, 12/2030.

| Id | Escenario y entrada | Resultado esperado |
|-------|------------------------------------------------|---------------------------------------------|
| A1.a | **Reserva válida de varios tipos.** Hotel Sardinero, buscado por nombre, D a D+3. 1 DOBLE y 1 INDIVIDUAL. Datos `C1`. | Libres: 2 INDIVIDUAL a 60 € y 1 DOBLE a 90 €. SUITE no aparece. Importe 450 €. Se muestra el identificador y la reserva queda guardada. |
| A1.b | **Reserva válida buscando por localidad**, que empieza el día que termina otra. Santander, Hotel Bahía, D+2 a D+4. 3 DOBLE. Datos `C1`. | Se listan los dos hoteles de Santander. Libres: 3 DOBLE a 80 €. Importe 480 €. Se muestra el identificador. |
| A1.c | **Sin disponibilidad (4a).** Hotel Bahía, D a D+2. | "No hay disponibilidad, pruebe otras fechas" |
| A1.d | **Más habitaciones de las libres (7a).** Hotel Sardinero, D a D+3. 2 DOBLE. | "Habitación de tipo DOBLE no disponible". No se guarda nada. |
| A1.e | **Otro cliente se adelanta (S2).** Dos navegadores seleccionan la última DOBLE del Hotel Sardinero, D a D+3. Confirma el primero y después el segundo. | El primero obtiene su identificador. El segundo ve "Habitación de tipo DOBLE no disponible". Solo hay una reserva nueva. |
| A1.f | **Bloqueo caducado (S2).** Hotel Sardinero, D a D+3, 1 INDIVIDUAL. Se envían los datos después de más de 10 minutos. | "Tiempo de bloqueo agotado, vuelva a seleccionar las habitaciones". No se guarda nada. |
| A1.g | **Fechas no válidas (S6).** Hotel Sardinero, D+3 a D+3. | "Operación no válida: fechas no válidas" |
| A1.h | **Fallo de datos al consultar (4b).** Se para MySQL antes de consultar la disponibilidad. | "Error en acceso a datos" |
| A1.i | **Fallo de datos al reservar (7b).** Se para MySQL antes de pulsar *Reservar*. | "Error en acceso a datos" |
| A1.j | **Fallo de datos al confirmar (10b).** Se para MySQL antes de pulsar *Enviar*. | "Error en acceso a datos". La reserva no existe al volver a arrancar MySQL. |

### 5.2 Prueba unitaria DAO: `ReservasDAO.reservasPorHotel`

Pruebo el DAO solo, contra una base de datos MySQL de pruebas. Para el caso sin acceso uso un `EntityManager` simulado que falla. Clases de equivalencia: hotel con varias reservas (1), con una (2, límite), sin reservas (3, límite) o no guardado (4), y base de datos accesible (5) o no (6).

| Id | Entrada | Valor esperado |
|-----------|-------------------------------------------------|----------------------------------------|
| URD.1a | Hotel Sardinero. Clases 1 y 5 | Reservas 1, 2 y 3, cada una con sus líneas. No incluye la 4 |
| URD.1b | Hotel Bahía. Clases 2 y 5 | Reserva 4 |
| URD.1c | Hotel Picos. Clases 3 y 5 | Lista vacía |
| URD.1d | Hotel no guardado (id 99). Clases 4 y 5 | Lista vacía |
| URD.1e | Hotel Sardinero, sin acceso a la base de datos. Clase 6 | `AccesoDatosException` |

### 5.3 Prueba unitaria de negocio: `ProcesoReserva.seleccionarHabitaciones`

La elegí porque no es una operación CRUD: comprueba la disponibilidad, guarda la selección y calcula el importe. Sustituyo los DAO por mocks con los datos del Anexo.

| Condición | Clases válidas | Clases no válidas |
|----------------------|---------------------------------|---------------------------------------------|
| Consulta previa | Hecha | No hecha |
| Selección | Un tipo; varios tipos | Vacía |
| Número de habitaciones | De 1 a libres (límites: 1 y libres) | 0 o menos (límite: 0); más que las libres (límite: libres + 1) |
| Tipo de habitación | Existe en el hotel | No existe; existe con 0 libres |
| Noches | 1 o más (límite: 1) | — |
| Acceso a datos | Correcto | Falla |

Consulta previa: **P1** es Hotel Sardinero de D a D+3 (libres: 2 INDIVIDUAL, 1 DOBLE y 0 SUITE), y **P2** es Hotel Bahía de D+2 a D+3 (libres: 3 DOBLE).

| Id | Previa | Selección | Valor esperado |
|----------|---------|--------------------------------------|-------------------------------------------|
| UPR.1a | P1 | 1 DOBLE (todas las libres) | 270.0 |
| UPR.1b | P1 | 1 INDIVIDUAL | 180.0 |
| UPR.1c | P1 | 2 INDIVIDUAL y 1 DOBLE | 630.0 |
| UPR.1d | P2 | 3 DOBLE, 1 noche | 240.0 |
| UPR.1e | P1 | 3 INDIVIDUAL (libres + 1) | `HabitacionNoDisponibleException` (INDIVIDUAL) |
| UPR.1f | P1 | 2 DOBLE | `HabitacionNoDisponibleException` (DOBLE) |
| UPR.1g | P1 | 1 INDIVIDUAL y 1 SUITE (0 libres) | `HabitacionNoDisponibleException` (SUITE) |
| UPR.1h | P1 | 1 JUNIOR_SUITE (no existe en el hotel) | `HabitacionNoDisponibleException` (JUNIOR_SUITE) |
| UPR.1i | P1 | 0 DOBLE | `OperacionNoValidaException` |
| UPR.1j | P1 | Vacía | `OperacionNoValidaException` |
| UPR.1k | — | 1 DOBLE | `OperacionNoValidaException` |
| UPR.1l | P1 | 1 DOBLE, y el DAO falla | `AccesoDatosException` |

Además compruebo que en los casos no válidos no queda ninguna selección guardada, y que `seleccionarHabitaciones` nunca guarda la reserva.

### 5.4 Prueba de integración y seguridad

En la integración entre negocio y DAO repito los casos UPR.1a a UPR.1k, con el nombre IPR, usando los DAO reales, MySQL y el contenedor embebido. IPR.1a comprueba además que al confirmar se guarda la reserva. UPR.1l no se repite porque exigiría parar MySQL a mitad de la prueba.

La seguridad la pruebo en la web (acceso sin identificarse, como gerente, con contraseña incorrecta y sin el rol) y en negocio (las operaciones del gerente solo funcionan con el rol).

### 5.5 Resultados

| Prueba | Clase | Resultado |
|------------------------------------------|-------------------------------------------|---------------|
| Unitaria DAO | `ReservasDAOTest` | 5 de 5 |
| Unitaria de negocio | `ProcesoReservaTest` | 12 de 12 |
| Integración negocio y DAO | `ProcesoReservaIT` | 11 de 11 |
| Aceptación con Selenium (A1.a a A1.e y A1.g) | `ReservarIT` | 6 de 6 |
| Seguridad en negocio | `SeguridadIT` (`UCHotelesIntegracion`) | 3 de 3 |
| Seguridad en la web | `SeguridadIT` (`UCHotelesAceptacion`) | 5 de 5 |

A1.f, A1.h, A1.i y A1.j no están en `ReservarIT`, porque hay que esperar 10 minutos o parar MySQL. Los ejecuté aparte, con Chrome manejado por un script, y los cuatro dan el resultado esperado. GitHub Actions compila el proyecto y pasa las pruebas unitarias en cada `push`.

## Anexo. Datos de prueba

Hoteles:

| Hotel | Localidad y categoría | Tipos de habitación (disponibles y precio por noche) |
|----------------------|-------------------------|-----------------------------------------------------|
| 1. Hotel Sardinero | Santander, 4 estrellas | 2 INDIVIDUAL a 60 €, 5 DOBLE a 90 €, 1 SUITE a 200 € |
| 2. Hotel Bahía | Santander, 3 estrellas | 3 DOBLE a 80 € |
| 3. Hotel Picos | Potes, 2 estrellas | 2 DOBLE a 70 € |

Reservas guardadas:

| Reserva | Hotel y fechas | Habitaciones | Cliente y tarjeta |
|----------|----------------------------|----------------------|----------------------------------------|
| 1 | Hotel Sardinero, D a D+3 | 3 DOBLE | 11111111A, Ana García López, VISA |
| 2 | Hotel Sardinero, D+2 a D+5 | 1 SUITE y 1 DOBLE | 22222222B, Juan Pérez Martín, MASTERCARD |
| 3 | Hotel Sardinero, D+10 a D+12 | 2 INDIVIDUAL | 33333333C, Eva López Ruiz, AMERICAN_EXPRESS |
| 4 | Hotel Bahía, D a D+2 | 3 DOBLE | 11111111A, Ana García López, VISA |
