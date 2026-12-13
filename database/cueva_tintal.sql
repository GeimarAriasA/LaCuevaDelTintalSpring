-- =====================================================================
-- Sistema de Informacion Bar y Servicios de Licor "La Cueva del Tintal"
-- Script de creacion de la base de datos (MySQL 8)
-- Basado en el modelo logico GA4-220501095-AA1-EV02
-- =====================================================================

CREATE DATABASE IF NOT EXISTS cueva_tintal
    CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE cueva_tintal;

CREATE TABLE IF NOT EXISTS rol (
    id_rol      INT AUTO_INCREMENT PRIMARY KEY,
    nombre      VARCHAR(50)  NOT NULL UNIQUE,
    descripcion VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS permiso (
    id_permiso  INT AUTO_INCREMENT PRIMARY KEY,
    nombre      VARCHAR(100) NOT NULL UNIQUE,
    descripcion VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS rol_permiso (
    id_rol     INT NOT NULL,
    id_permiso INT NOT NULL,
    PRIMARY KEY (id_rol, id_permiso),
    FOREIGN KEY (id_rol)     REFERENCES rol(id_rol),
    FOREIGN KEY (id_permiso) REFERENCES permiso(id_permiso)
);

CREATE TABLE IF NOT EXISTS usuario (
    id_usuario INT AUTO_INCREMENT PRIMARY KEY,
    id_rol     INT          NOT NULL,
    nombre     VARCHAR(100) NOT NULL,
    correo     VARCHAR(100) NOT NULL UNIQUE,
    contrasena VARCHAR(255) NOT NULL,
    estado     BOOLEAN      NOT NULL DEFAULT TRUE,
    FOREIGN KEY (id_rol) REFERENCES rol(id_rol)
);

CREATE TABLE IF NOT EXISTS categoria (
    id_categoria INT AUTO_INCREMENT PRIMARY KEY,
    nombre       VARCHAR(100) NOT NULL UNIQUE,
    descripcion  VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS producto (
    id_producto  INT AUTO_INCREMENT PRIMARY KEY,
    id_categoria INT            NOT NULL,
    nombre       VARCHAR(100)   NOT NULL,
    descripcion  VARCHAR(255),
    precio_venta DECIMAL(10,2)  NOT NULL CHECK (precio_venta >= 0),
    estado       BOOLEAN        NOT NULL DEFAULT TRUE,
    FOREIGN KEY (id_categoria) REFERENCES categoria(id_categoria)
);

CREATE TABLE IF NOT EXISTS inventario (
    id_inventario       INT AUTO_INCREMENT PRIMARY KEY,
    id_producto         INT      NOT NULL UNIQUE,
    cantidad_disponible INT      NOT NULL DEFAULT 0 CHECK (cantidad_disponible >= 0),
    stock_minimo        INT      NOT NULL DEFAULT 0 CHECK (stock_minimo >= 0),
    fecha_actualizacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (id_producto) REFERENCES producto(id_producto) ON DELETE CASCADE
);

-- Historial de entradas y salidas de inventario (HU-006)
CREATE TABLE IF NOT EXISTS movimiento_inventario (
    id_movimiento       INT AUTO_INCREMENT PRIMARY KEY,
    id_producto         INT          NOT NULL,
    tipo                VARCHAR(10)  NOT NULL CHECK (tipo IN ('ENTRADA', 'SALIDA')),
    cantidad            INT          NOT NULL CHECK (cantidad > 0),
    cantidad_resultante INT          NOT NULL CHECK (cantidad_resultante >= 0),
    observacion         VARCHAR(255),
    fecha               DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_producto) REFERENCES producto(id_producto) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS proveedor (
    id_proveedor INT AUTO_INCREMENT PRIMARY KEY,
    nombre       VARCHAR(100) NOT NULL,
    telefono     VARCHAR(20),
    correo       VARCHAR(100),
    direccion    VARCHAR(150)
);

CREATE TABLE IF NOT EXISTS compra (
    id_compra    INT AUTO_INCREMENT PRIMARY KEY,
    id_proveedor INT           NOT NULL,
    id_usuario   INT           NOT NULL,
    fecha_compra DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    total        DECIMAL(10,2) NOT NULL DEFAULT 0,
    FOREIGN KEY (id_proveedor) REFERENCES proveedor(id_proveedor),
    FOREIGN KEY (id_usuario)   REFERENCES usuario(id_usuario)
);

CREATE TABLE IF NOT EXISTS detalle_compra (
    id_detalle_compra INT AUTO_INCREMENT PRIMARY KEY,
    id_compra         INT           NOT NULL,
    id_producto       INT           NOT NULL,
    cantidad          INT           NOT NULL,
    precio_unitario   DECIMAL(10,2) NOT NULL,
    subtotal          DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (id_compra)   REFERENCES compra(id_compra),
    FOREIGN KEY (id_producto) REFERENCES producto(id_producto)
);

CREATE TABLE IF NOT EXISTS cliente (
    id_cliente INT AUTO_INCREMENT PRIMARY KEY,
    nombre     VARCHAR(100) NOT NULL,
    telefono   VARCHAR(20),
    correo     VARCHAR(100)
);

CREATE TABLE IF NOT EXISTS venta (
    id_venta    INT AUTO_INCREMENT PRIMARY KEY,
    id_cliente  INT           NULL,
    id_usuario  INT           NOT NULL,
    fecha_venta DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    total       DECIMAL(10,2) NOT NULL DEFAULT 0,
    FOREIGN KEY (id_cliente) REFERENCES cliente(id_cliente),
    FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario)
);

CREATE TABLE IF NOT EXISTS detalle_venta (
    id_detalle_venta INT AUTO_INCREMENT PRIMARY KEY,
    id_venta         INT           NOT NULL,
    id_producto      INT           NOT NULL,
    cantidad         INT           NOT NULL,
    precio_unitario  DECIMAL(10,2) NOT NULL,
    subtotal         DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (id_venta)    REFERENCES venta(id_venta),
    FOREIGN KEY (id_producto) REFERENCES producto(id_producto)
);

-- Datos iniciales
INSERT IGNORE INTO rol (id_rol, nombre, descripcion) VALUES
    (1, 'Administrador', 'Acceso completo al sistema'),
    (2, 'Cajero', 'Registra ventas y consulta inventario'),
    (3, 'Mesero', 'Registra pedidos');

INSERT IGNORE INTO categoria (id_categoria, nombre, descripcion) VALUES
    (1, 'Cervezas', 'Bebidas fermentadas'),
    (2, 'Licores', 'Bebidas destiladas'),
    (3, 'Gaseosas', 'Bebidas no alcoholicas');

INSERT IGNORE INTO producto (id_producto, id_categoria, nombre, descripcion, precio_venta, estado) VALUES
    (1, 1, 'Cerveza Aguila 330 ml', 'Cerveza nacional en botella', 4500.00, TRUE),
    (2, 2, 'Aguardiente Antioqueno 750 ml', 'Aguardiente sin azucar', 65000.00, TRUE),
    (3, 3, 'Coca-Cola 400 ml', 'Gaseosa sabor original', 3500.00, TRUE);

INSERT IGNORE INTO inventario (id_producto, cantidad_disponible, stock_minimo) VALUES
    (1, 120, 24),
    (2, 15, 5),
    (3, 48, 12);
