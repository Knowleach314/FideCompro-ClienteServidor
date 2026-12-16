CREATE DATABASE IF NOT EXISTS fidecompro CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE fidecompro;

CREATE TABLE IF NOT EXISTS usuarios (
    id_usuario INT AUTO_INCREMENT PRIMARY KEY,
    nombre_completo VARCHAR(100) NOT NULL,
    nombre_usuario VARCHAR(50) NOT NULL UNIQUE,
    contrasena VARCHAR(100) NOT NULL,
    rol VARCHAR(30) NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS clientes (
    id_cliente INT AUTO_INCREMENT PRIMARY KEY,
    identificacion VARCHAR(30) NOT NULL UNIQUE,
    nombre VARCHAR(100) NOT NULL,
    telefono VARCHAR(25) NOT NULL,
    correo VARCHAR(100) NOT NULL,
    direccion VARCHAR(200) NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS tipos_producto (
    id_tipo INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(60) NOT NULL UNIQUE,
    descripcion VARCHAR(150) NOT NULL
);

CREATE TABLE IF NOT EXISTS productos (
    codigo VARCHAR(30) PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    descripcion VARCHAR(200) NOT NULL,
    id_tipo INT NOT NULL,
    categoria_fiscal VARCHAR(15) NOT NULL,
    precio DECIMAL(10, 2) NOT NULL,
    existencia INT NOT NULL,
    stock_minimo INT NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    FOREIGN KEY (id_tipo) REFERENCES tipos_producto(id_tipo)
);

CREATE TABLE IF NOT EXISTS facturas (
    numero_factura INT AUTO_INCREMENT PRIMARY KEY,
    fecha DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    id_cliente INT NOT NULL,
    id_usuario INT NOT NULL,
    subtotal DECIMAL(10, 2) NOT NULL,
    impuesto DECIMAL(10, 2) NOT NULL,
    total DECIMAL(10, 2) NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'CONFIRMADA',
    FOREIGN KEY (id_cliente) REFERENCES clientes(id_cliente),
    FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario)
);

CREATE TABLE IF NOT EXISTS detalle_factura (
    id_detalle INT AUTO_INCREMENT PRIMARY KEY,
    numero_factura INT NOT NULL,
    codigo_producto VARCHAR(30) NOT NULL,
    cantidad INT NOT NULL,
    precio_unitario DECIMAL(10, 2) NOT NULL,
    impuesto_linea DECIMAL(10, 2) NOT NULL,
    subtotal_linea DECIMAL(10, 2) NOT NULL,
    FOREIGN KEY (numero_factura) REFERENCES facturas(numero_factura),
    FOREIGN KEY (codigo_producto) REFERENCES productos(codigo)
);

INSERT INTO usuarios (nombre_completo, nombre_usuario, contrasena, rol, activo) VALUES
('Dereck Villalobos', 'admin', '1234', 'ADMINISTRADOR', TRUE),
('Carlos Méndez', 'vendedor', '1234', 'VENDEDOR', TRUE),
('Usuario Desactivado', 'inactivo', '1234', 'VENDEDOR', FALSE);

INSERT INTO tipos_producto (nombre, descripcion) VALUES
('Abarrotes', 'Productos alimenticios al por mayor'),
('Limpieza', 'Artículos de higiene y limpieza industrial'),
('Bebidas', 'Refrescos, jugos y agua embotellada'),
('Canasta Básica', 'Productos exentos de impuesto');

INSERT INTO clientes (identificacion, nombre, telefono, correo, direccion, activo) VALUES
('3-101-458920', 'Supermercado El Progreso S.A.', '2416-5010', 'compras@elprogreso.cr', 'Puriscal, San José', TRUE),
('1-1452-0891', 'María Fernanda Solís', '8845-1290', 'mfsolis@correo.cr', 'Santa Ana, San José', TRUE),
('3-102-998811', 'Abastecedor La Amistad', '2249-1122', 'info@laamistad.cr', 'Mora, San José', TRUE);

INSERT INTO productos (codigo, nombre, descripcion, id_tipo, categoria_fiscal, precio, existencia, stock_minimo, activo) VALUES
('PROD-001', 'Saco Arroz 99% 20kg', 'Saco de arroz blanco calidad exportación', 4, 'EXENTO', 14500.00, 40, 10, TRUE),
('PROD-002', 'Caja Aceite Vegetal 12x1L', 'Caja con 12 botellas de 1 litro', 1, 'GRAVADO', 16800.00, 8, 10, TRUE),
('PROD-003', 'Galón Desinfectante Pino 3.8L', 'Desinfectante concentrado multiusos', 2, 'GRAVADO', 3200.00, 25, 5, TRUE),
('PROD-004', 'Fardo Refresco Cola 24x600ml', 'Paquete mayorista de bebidas', 3, 'GRAVADO', 11200.00, 4, 6, TRUE);
