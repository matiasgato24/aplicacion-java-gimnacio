# aplicacion-java-gimnacio

instrucciones SQL (hay un db.sql)

-- ==========================================
-- BASE DE DATOS ACTIVAFIT
-- ==========================================

CREATE DATABASE IF NOT EXISTS activafit_db
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE activafit_db;

-- ==========================================
-- TABLA SOCIO
-- ==========================================

CREATE TABLE IF NOT EXISTS socio (
    id_socio INT AUTO_INCREMENT PRIMARY KEY,
    codigo_socio VARCHAR(30) NOT NULL UNIQUE,
    nombre VARCHAR(100) NOT NULL,
    telefono VARCHAR(20),
    correo VARCHAR(150)
);

-- ==========================================
-- TABLA MEMBRESIA
-- ==========================================

CREATE TABLE IF NOT EXISTS membresia (
    id_membresia INT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(30) NOT NULL UNIQUE,
    fecha_inicio DATE NOT NULL,
    fecha_termino DATE NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'Pendiente',
    tipo VARCHAR(20) NOT NULL,

    franja_horaria VARCHAR(20),
    dias_semana INT,

    sesiones_entrenador INT,
    clases_grupales BOOLEAN,

    id_socio INT NOT NULL,

    CONSTRAINT fk_membresia_socio
        FOREIGN KEY (id_socio)
        REFERENCES socio(id_socio)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
);

-- ==========================================
-- DATOS DE PRUEBA: SOCIOS
-- ==========================================

INSERT INTO socio
(codigo_socio, nombre, telefono, correo)
VALUES
('SOC001', 'Carlos Ramirez', '912345678', 'carlos@gmail.com'),
('SOC002', 'Maria Gonzalez', '987654321', 'maria@gmail.com'),
('SOC003', 'Pedro Soto', '956789123', 'pedro@gmail.com');

-- ==========================================
-- DATOS DE PRUEBA: MEMBRESIAS
-- ==========================================

INSERT INTO membresia
(codigo, fecha_inicio, fecha_termino, estado,
 tipo, franja_horaria, dias_semana,
 sesiones_entrenador, clases_grupales, id_socio)
VALUES
('MEM001', '2026-12-01', '2026-12-31', 'Activa',
 'DIARIA', 'Mañana', 3, NULL, NULL, 1),

('MEM002', '2026-12-05', '2027-01-04', 'Pendiente',
 'MENSUAL', NULL, NULL, 2, TRUE, 2),

('MEM003', '2026-12-10', '2027-01-09', 'Activa',
 'DIARIA', 'Tarde', 2, NULL, NULL, 3),

('MEM004', '2026-12-01', '2026-12-31', 'Suspendida',
 'MENSUAL', NULL, NULL, 4, FALSE, 1);

