CREATE DATABASE IF NOT EXISTS dsy1102_eft;
USE dsy1102_eft;

DROP TABLE IF EXISTS mascotas;
DROP TABLE IF EXISTS propietarios;

CREATE TABLE propietarios (
    rut VARCHAR(15) PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    telefono VARCHAR(15) NOT NULL
);

CREATE TABLE mascotas (
    codigo VARCHAR(20) PRIMARY KEY,
    tipo VARCHAR(20) NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    edad INT NOT NULL CHECK (edad >= 0),
    estado VARCHAR(20) NOT NULL,
    rut_propietario VARCHAR(15) NOT NULL,
    raza_o_pelo VARCHAR(80) NOT NULL,
    es_grande_o_indoor BOOLEAN NOT NULL,
    CONSTRAINT fk_mascota_propietario FOREIGN KEY (rut_propietario) REFERENCES propietarios(rut)
);

INSERT INTO propietarios (rut, nombre, telefono) VALUES
('12.345.678-9', 'Camila Soto', '987654321'),
('15.987.654-3', 'Diego Morales', '912345678');

INSERT INTO mascotas (codigo, tipo, nombre, edad, estado, rut_propietario, raza_o_pelo, es_grande_o_indoor) VALUES
('MAS-001', 'PERRO', 'Max', 4, 'REGISTRADO', '12.345.678-9', 'Labrador', TRUE),
('MAS-002', 'GATO', 'Luna', 2, 'EN_ATENCION', '15.987.654-3', 'Corto', TRUE),
('MAS-003', 'PERRO', 'Toby', 6, 'LISTO', '12.345.678-9', 'Poodle', FALSE);
