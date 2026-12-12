DROP DATABASE IF EXISTS pcmarketfx;
CREATE DATABASE pcmarketfx;
USE pcmarketfx;

-- Proveedor
CREATE TABLE proveedor (
    id_proveedor CHAR(4) PRIMARY KEY,
    nombre_comercial VARCHAR(100) NOT NULL,
    correo VARCHAR(100) NOT NULL,
    telefono CHAR(9) NOT NULL,
    rut VARCHAR(12) NOT NULL,
    direccion VARCHAR(100) NOT NULL,
    descripcion VARCHAR(255) NOT NULL
);

-- Componentes
CREATE TABLE componente (
    codigo VARCHAR(8) PRIMARY KEY,
    id_proveedor CHAR(4) NOT NULL,
    estado ENUM('Disponible','Reservado','Vendido','Entregado') NOT NULL DEFAULT 'Disponible',
    marca VARCHAR(100) NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    precio_base INT NOT NULL CHECK (precio_base BETWEEN 1 AND 10000000),
    categoria ENUM('CPU', 'GPU','RAM', 'Almacenamiento', 'Placas madre', 'Fuente de poder', 'Refrigeración', 'Gabinetes') NOT NULL,
    descripcion VARCHAR(255) NOT NULL,
    condicion  ENUM('Nuevo','Usado','Reacondicionado') NOT NULL,
    fecha_publicacion DATE NOT NULL DEFAULT (CURRENT_DATE),
    dimensiones VARCHAR(100) NOT NULL,
    FOREIGN KEY (id_proveedor) REFERENCES proveedor(id_proveedor)
);

-- Familia A
CREATE TABLE componente_familia_a (
    codigo VARCHAR(8) PRIMARY KEY,
    tecnologia_conexion VARCHAR(100) NOT NULL,
    temperatura_maxima DECIMAL(5,2) NOT NULL CHECK (temperatura_maxima BETWEEN 0 AND 120),
    FOREIGN KEY (codigo) REFERENCES componente(codigo) ON DELETE CASCADE
);

-- Familia B
CREATE TABLE componente_familia_b (
    codigo VARCHAR(8) PRIMARY KEY,
    formato_fisico VARCHAR(100) NOT NULL,
    material_principal VARCHAR(100) NOT NULL,
    compatibilidad_montaje VARCHAR(100) NOT NULL,
    FOREIGN KEY (codigo) REFERENCES componente(codigo) ON DELETE CASCADE
);

-- Correlativo
CREATE TABLE correlativo (
    prefijo VARCHAR(4) PRIMARY KEY,
    ultimo_numero INT NOT NULL DEFAULT 0 CHECK (ultimo_numero BETWEEN 0 AND 9999)
);

INSERT INTO correlativo (prefijo, ultimo_numero) VALUES
    ('CPU', 0), ('GPU', 0), ('RAM', 0), ('ALM', 0),
    ('MB', 0),  ('PSU', 0), ('REF', 0), ('GAB', 0),
    ('PROV', 0);