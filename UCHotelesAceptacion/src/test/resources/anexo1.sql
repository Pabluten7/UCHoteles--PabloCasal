-- Estado inicial de las pruebas de aceptación (Anexo 1 del plan de pruebas).
-- D = hoy + 30 días. Borra todo lo que haya en la base de datos uchoteles.
-- A mano: mysql -u root -p --default-character-set=utf8mb4 uchoteles < anexo1.sql
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE ReservasTipoHabitacion;
TRUNCATE TABLE Reservas;
TRUNCATE TABLE DatosClientes;
TRUNCATE TABLE DatosPagos;
TRUNCATE TABLE Habitaciones;
TRUNCATE TABLE Hoteles;
SET FOREIGN_KEY_CHECKS = 1;

INSERT INTO Hoteles (ID, nombre, localid, direcc, categ) VALUES
	(1, 'Hotel Sardinero', 'Santander', 'Plaza de Italia 1', 'FOUR_STARS'),
	(2, 'Hotel Bahía', 'Santander', 'Avenida Alfonso XIII 6', 'THREE_STARS'),
	(3, 'Hotel Picos', 'Potes', 'Calle del Sol 3', 'TWO_STARS');

INSERT INTO Habitaciones (ID, tipo, precio, dispon, Hotel_FK) VALUES
	(1, 'INDIVIDUAL', 60, 2, 1),
	(2, 'DOBLE', 90, 5, 1),
	(3, 'SUITE', 200, 1, 1),
	(4, 'DOBLE', 80, 3, 2),
	(5, 'DOBLE', 70, 2, 3);

INSERT INTO DatosClientes (ID, dni, nombre, apellid1, apellid2, email) VALUES
	(1, '11111111A', 'Ana', 'García', 'López', 'ana@correo.es'),
	(2, '22222222B', 'Juan', 'Pérez', 'Martín', 'juan@correo.es'),
	(3, '33333333C', 'Eva', 'López', 'Ruiz', 'eva@correo.es'),
	(4, '11111111A', 'Ana', 'García', 'López', 'ana@correo.es');

INSERT INTO DatosPagos (ID, tipo, numTarj, cvc, mesCad, anhoCad) VALUES
	(1, 'VISA', '4111111111111111', '123', 12, 2030),
	(2, 'MASTERCARD', '4111111111111111', '123', 12, 2030),
	(3, 'AMERICAN_EXPRESS', '4111111111111111', '123', 12, 2030),
	(4, 'VISA', '4111111111111111', '123', 12, 2030);

INSERT INTO Reservas (ID, fEntrada, fSalida, Hotel_FK, DatosCliente_FK, DatosPago_FK) VALUES
	(1, CURDATE() + INTERVAL 30 DAY, CURDATE() + INTERVAL 33 DAY, 1, 1, 1),
	(2, CURDATE() + INTERVAL 32 DAY, CURDATE() + INTERVAL 35 DAY, 1, 2, 2),
	(3, CURDATE() + INTERVAL 40 DAY, CURDATE() + INTERVAL 42 DAY, 1, 3, 3),
	(4, CURDATE() + INTERVAL 30 DAY, CURDATE() + INTERVAL 32 DAY, 2, 4, 4);

INSERT INTO ReservasTipoHabitacion (ID, numHab, precio, Reserva_FK, Habitacion_FK) VALUES
	(1, 3, 90, 1, 2),
	(2, 1, 200, 2, 3),
	(3, 1, 90, 2, 2),
	(4, 2, 60, 3, 1),
	(5, 3, 80, 4, 4);
