
CREATE DATABASE IF NOT EXISTS activafit_db
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE activafit_db;

CREATE TABLE IF NOT EXISTS socio (
    id_socio INT AUTO_INCREMENT PRIMARY KEY,
    codigo_socio VARCHAR(30) NOT NULL UNIQUE,
    nombre VARCHAR(100) NOT NULL,
    telefono VARCHAR(20),
    correo VARCHAR(150)
);

CREATE TABLE IF NOT EXISTS membresia (
    id_membresia INT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(30) NOT NULL UNIQUE,
    fecha_inicio DATE NOT NULL,
    fecha_termino DATE NOT NULL,
    estado VARCHAR(20) NOT NULL,
    tipo VARCHAR(20) NOT NULL,
    franja_horaria VARCHAR(20),
    dias_semana INT,
    sesiones_entrenador INT,
    clases_grupales TINYINT(1),
    id_socio INT NOT NULL,

    CONSTRAINT fk_membresia_socio
        FOREIGN KEY (id_socio)
        REFERENCES socio(id_socio)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
);