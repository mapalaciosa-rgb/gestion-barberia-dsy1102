CREATE DATABASE IF NOT EXISTS barberia_db
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE barberia_db;

CREATE TABLE IF NOT EXISTS barbero (
                                       id_barbero INT AUTO_INCREMENT PRIMARY KEY,
                                       nombre VARCHAR(100) NOT NULL,
    especialidad VARCHAR(100) NOT NULL,
    telefono VARCHAR(20) NOT NULL
    );

CREATE TABLE IF NOT EXISTS atencion (
                                        id_atencion INT AUTO_INCREMENT PRIMARY KEY,
                                        nombre_cliente VARCHAR(100) NOT NULL,
    tipo_servicio VARCHAR(50) NOT NULL,
    fecha DATE NOT NULL,
    hora VARCHAR(10) NOT NULL,
    precio_base DOUBLE NOT NULL,
    extra BOOLEAN NOT NULL DEFAULT FALSE,
    id_barbero INT NOT NULL,
    CONSTRAINT fk_atencion_barbero
    FOREIGN KEY (id_barbero) REFERENCES barbero(id_barbero)
    ON UPDATE CASCADE
    ON DELETE RESTRICT
    );

INSERT INTO barbero (nombre, especialidad, telefono) VALUES
                                                         ('Manuel Palacios', 'Corte Clásico y Fade', '+56987654321'),
                                                         ('Tomas Carrasco', 'Perfilado de Barba', '+56911223344');

INSERT INTO atencion (nombre_cliente, tipo_servicio, fecha, hora, precio_base, extra, id_barbero) VALUES
                                                                                                      ('Diego Muñoz', 'Corte de Cabello', CURDATE(), '11:00', 12000, TRUE, 1),
                                                                                                      ('Felipe Araya', 'Barba', CURDATE(), '12:30', 9000, TRUE, 2);