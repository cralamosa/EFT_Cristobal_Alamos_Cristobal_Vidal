-- ============================================================================
-- EFT DSY1102 - Caso de Referencia: Taller Mecanico MotorSur
-- Script DDL (3FN), restricciones, vista de calculo y datos de prueba
-- ============================================================================

SET NAMES utf8mb4;

DROP DATABASE IF EXISTS motorsur_eft;
CREATE DATABASE motorsur_eft
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE motorsur_eft;

CREATE TABLE estado_servicio (
    id_estado      TINYINT UNSIGNED NOT NULL,
    nombre_estado  VARCHAR(30)      NOT NULL,
    orden_flujo    TINYINT UNSIGNED NOT NULL,
    CONSTRAINT pk_estado_servicio PRIMARY KEY (id_estado),
    CONSTRAINT uq_estado_nombre UNIQUE (nombre_estado),
    CONSTRAINT uq_estado_orden UNIQUE (orden_flujo)
);

INSERT INTO estado_servicio (id_estado, nombre_estado, orden_flujo) VALUES
    (1, 'Recibido',       1),
    (2, 'En reparación',  2),
    (3, 'Listo',          3),
    (4, 'Entregado',      4);

CREATE TABLE propietario (
    id_propietario  INT UNSIGNED NOT NULL AUTO_INCREMENT,
    rut             VARCHAR(12)  NOT NULL,
    nombre_completo VARCHAR(120) NOT NULL,
    telefono        CHAR(9)      NOT NULL,
    CONSTRAINT pk_propietario PRIMARY KEY (id_propietario),
    CONSTRAINT uq_propietario_rut UNIQUE (rut),
    CONSTRAINT chk_propietario_telefono CHECK (telefono REGEXP '^[0-9]{9}$'),
    CONSTRAINT chk_propietario_nombre CHECK (CHAR_LENGTH(TRIM(nombre_completo)) >= 2)
);

CREATE TABLE vehiculo (
    patente          VARCHAR(10)       NOT NULL,
    id_propietario   INT UNSIGNED      NOT NULL,
    id_estado        TINYINT UNSIGNED  NOT NULL DEFAULT 1,
    tipo_vehiculo    VARCHAR(15)       NOT NULL,
    marca            VARCHAR(60)       NOT NULL,
    modelo           VARCHAR(60)       NOT NULL,
    anio_fabricacion SMALLINT UNSIGNED NOT NULL,
    kilometraje      INT UNSIGNED      NOT NULL DEFAULT 0,
    fecha_ingreso    DATETIME          NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_vehiculo PRIMARY KEY (patente),
    CONSTRAINT fk_vehiculo_propietario FOREIGN KEY (id_propietario)
        REFERENCES propietario (id_propietario)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_vehiculo_estado FOREIGN KEY (id_estado)
        REFERENCES estado_servicio (id_estado)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT chk_vehiculo_tipo CHECK (tipo_vehiculo IN ('AUTO', 'MOTOCICLETA', 'CAMION')),
    CONSTRAINT chk_vehiculo_anio CHECK (anio_fabricacion BETWEEN 1980 AND 2026),
    CONSTRAINT chk_vehiculo_marca CHECK (CHAR_LENGTH(TRIM(marca)) > 0),
    CONSTRAINT chk_vehiculo_modelo CHECK (CHAR_LENGTH(TRIM(modelo)) > 0)
);

CREATE TABLE auto (
    patente          VARCHAR(10)      NOT NULL,
    cantidad_puertas TINYINT UNSIGNED NOT NULL,
    combustible      VARCHAR(15)      NOT NULL,
    CONSTRAINT pk_auto PRIMARY KEY (patente),
    CONSTRAINT fk_auto_vehiculo FOREIGN KEY (patente)
        REFERENCES vehiculo (patente)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT chk_auto_puertas CHECK (cantidad_puertas BETWEEN 2 AND 5),
    CONSTRAINT chk_auto_combustible CHECK (combustible IN ('Bencina', 'Diésel', 'Eléctrico'))
);

CREATE TABLE motocicleta (
    patente    VARCHAR(10)       NOT NULL,
    cilindrada SMALLINT UNSIGNED NOT NULL,
    tipo_uso   VARCHAR(15)       NOT NULL,
    CONSTRAINT pk_motocicleta PRIMARY KEY (patente),
    CONSTRAINT fk_motocicleta_vehiculo FOREIGN KEY (patente)
        REFERENCES vehiculo (patente)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT chk_moto_cilindrada CHECK (cilindrada BETWEEN 50 AND 2000),
    CONSTRAINT chk_moto_uso CHECK (tipo_uso IN ('Urbana', 'Deportiva', 'Todoterreno'))
);

CREATE TABLE camion (
    patente             VARCHAR(10)      NOT NULL,
    capacidad_carga_ton DECIMAL(5,2)     NOT NULL,
    cantidad_ejes       TINYINT UNSIGNED NOT NULL,
    CONSTRAINT pk_camion PRIMARY KEY (patente),
    CONSTRAINT fk_camion_vehiculo FOREIGN KEY (patente)
        REFERENCES vehiculo (patente)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT chk_camion_carga CHECK (capacidad_carga_ton > 0 AND capacidad_carga_ton <= 45.00),
    CONSTRAINT chk_camion_ejes CHECK (cantidad_ejes BETWEEN 2 AND 9)
);

CREATE INDEX idx_vehiculo_propietario ON vehiculo (id_propietario);
CREATE INDEX idx_vehiculo_estado ON vehiculo (id_estado);
CREATE INDEX idx_vehiculo_tipo ON vehiculo (tipo_vehiculo);

CREATE OR REPLACE VIEW vw_vehiculos_mantencion AS
SELECT
    v.patente,
    v.tipo_vehiculo,
    v.marca,
    v.modelo,
    v.anio_fabricacion,
    v.kilometraje,
    e.nombre_estado AS estado,
    p.id_propietario,
    p.rut AS rut_propietario,
    p.nombre_completo AS nombre_propietario,
    p.telefono AS telefono_propietario,
    a.cantidad_puertas,
    a.combustible,
    m.cilindrada,
    m.tipo_uso,
    c.capacidad_carga_ton,
    c.cantidad_ejes,
    CASE v.tipo_vehiculo
        WHEN 'AUTO' THEN
            45000
            + CASE a.combustible
                WHEN 'Diésel'    THEN 12000
                WHEN 'Eléctrico' THEN -10000
                ELSE 0
              END
        WHEN 'MOTOCICLETA' THEN
            28000
            + CASE WHEN m.cilindrada > 250 THEN 7000 ELSE 0 END
        WHEN 'CAMION' THEN
            80000 + (c.cantidad_ejes * 15000)
        ELSE 0
    END AS costo_estimado
FROM vehiculo v
INNER JOIN propietario p ON v.id_propietario = p.id_propietario
INNER JOIN estado_servicio e ON v.id_estado = e.id_estado
LEFT JOIN auto a ON v.patente = a.patente
LEFT JOIN motocicleta m ON v.patente = m.patente
LEFT JOIN camion c ON v.patente = c.patente;

INSERT INTO propietario (rut, nombre_completo, telefono) VALUES
    ('15.234.890-K', 'Camila Rojas Soto', '984512301'),
    ('17.890.432-5', 'Diego Fuentes Pérez', '976234819');

INSERT INTO vehiculo (patente, id_propietario, id_estado, tipo_vehiculo, marca, modelo, anio_fabricacion, kilometraje) VALUES
    ('ABCD12', 1, 1, 'AUTO',        'Toyota', 'Yaris',     2019, 64500),
    ('EFGH34', 1, 2, 'AUTO',        'Kia',    'Sorento',   2021, 48200),
    ('JKL56',  2, 1, 'MOTOCICLETA', 'Yamaha', 'MT-07',     2022, 12300),
    ('PQRS78', 2, 3, 'CAMION',      'Volvo',  'FH16',      2018, 215000);

INSERT INTO auto (patente, cantidad_puertas, combustible) VALUES
    ('ABCD12', 4, 'Bencina'),
    ('EFGH34', 5, 'Diésel');

INSERT INTO motocicleta (patente, cilindrada, tipo_uso) VALUES
    ('JKL56', 689, 'Deportiva');

INSERT INTO camion (patente, capacidad_carga_ton, cantidad_ejes) VALUES
    ('PQRS78', 32.50, 4);
