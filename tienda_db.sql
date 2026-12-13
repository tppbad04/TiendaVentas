/* ============================================================
   TiendaDB - Sistema de ventas para una tienda (SQL Server)
   Script re-ejecutable: no borra datos existentes.
   Usuarios iniciales:  admin / admin123   |   vendedor / vendedor123
   ============================================================ */

IF DB_ID('TiendaDB') IS NULL
    CREATE DATABASE TiendaDB;
GO

USE TiendaDB;
GO

/* ---------------------- TABLAS ---------------------- */

IF OBJECT_ID('dbo.Cliente', 'U') IS NULL
CREATE TABLE dbo.Cliente (
    id       INT IDENTITY(1,1) PRIMARY KEY,
    nombre   VARCHAR(100) NOT NULL,
    dni      CHAR(8)      NOT NULL UNIQUE,
    telefono VARCHAR(15)  NULL
);
GO

IF OBJECT_ID('dbo.Empleado', 'U') IS NULL
CREATE TABLE dbo.Empleado (
    id       INT IDENTITY(1,1) PRIMARY KEY,
    nombre   VARCHAR(100) NOT NULL,
    dni      CHAR(8)      NULL,
    telefono VARCHAR(15)  NULL,
    usuario  VARCHAR(30)  NOT NULL UNIQUE,
    clave    VARCHAR(64)  NOT NULL,
    rol      VARCHAR(20)  NOT NULL CHECK (rol IN ('ADMIN', 'VENDEDOR'))
);
GO

/* Compatibilidad con la primera versión de la tabla Empleado */
IF COL_LENGTH('dbo.Empleado', 'dni') IS NULL
    ALTER TABLE dbo.Empleado ADD dni CHAR(8) NULL;
GO
IF COL_LENGTH('dbo.Empleado', 'telefono') IS NULL
    ALTER TABLE dbo.Empleado ADD telefono VARCHAR(15) NULL;
GO

IF OBJECT_ID('dbo.Producto', 'U') IS NULL
CREATE TABLE dbo.Producto (
    id                INT IDENTITY(1,1) PRIMARY KEY,
    nombre            VARCHAR(100) NOT NULL,
    precio            DECIMAL(10,2) NOT NULL CHECK (precio > 0),
    stock             INT NOT NULL CHECK (stock >= 0),
    tipo              VARCHAR(20) NOT NULL CHECK (tipo IN ('PERECIBLE', 'NO_PERECIBLE')),
    fecha_vencimiento DATE NULL
);
GO

IF OBJECT_ID('dbo.Venta', 'U') IS NULL
CREATE TABLE dbo.Venta (
    id          INT IDENTITY(1,1) PRIMARY KEY,
    fecha       DATETIME NOT NULL DEFAULT GETDATE(),
    id_cliente  INT NOT NULL REFERENCES dbo.Cliente(id),
    id_empleado INT NOT NULL REFERENCES dbo.Empleado(id),
    metodo_pago VARCHAR(20) NOT NULL CHECK (metodo_pago IN ('EFECTIVO', 'TARJETA', 'YAPE')),
    total       DECIMAL(10,2) NOT NULL
);
GO

IF OBJECT_ID('dbo.DetalleVenta', 'U') IS NULL
CREATE TABLE dbo.DetalleVenta (
    id          INT IDENTITY(1,1) PRIMARY KEY,
    id_venta    INT NOT NULL REFERENCES dbo.Venta(id),
    id_producto INT NOT NULL REFERENCES dbo.Producto(id),
    cantidad    INT NOT NULL CHECK (cantidad > 0),
    subtotal    DECIMAL(10,2) NOT NULL
);
GO

/* ---------------------- PROCEDIMIENTOS ALMACENADOS ---------------------- */

CREATE OR ALTER PROCEDURE sp_insertar_producto
    @nombre VARCHAR(100),
    @precio DECIMAL(10,2),
    @stock INT,
    @tipo VARCHAR(20),
    @fecha_vencimiento DATE
AS
INSERT INTO Producto (nombre, precio, stock, tipo, fecha_vencimiento)
VALUES (@nombre, @precio, @stock, @tipo, @fecha_vencimiento);
GO

CREATE OR ALTER PROCEDURE sp_listar_productos
AS
SELECT id, nombre, precio, stock, tipo, fecha_vencimiento
FROM Producto
ORDER BY nombre;
GO

CREATE OR ALTER PROCEDURE sp_productos_stock_bajo
    @umbral INT
AS
SELECT id, nombre, precio, stock, tipo, fecha_vencimiento
FROM Producto
WHERE stock <= @umbral
ORDER BY stock, nombre;
GO

CREATE OR ALTER PROCEDURE sp_ventas_por_dia
    @dias INT
AS
SELECT CAST(fecha AS DATE) AS dia,
       COUNT(*) AS cantidad,
       SUM(total) AS total
FROM Venta
WHERE fecha >= DATEADD(DAY, -@dias, CAST(GETDATE() AS DATE))
GROUP BY CAST(fecha AS DATE)
ORDER BY dia DESC;
GO

CREATE OR ALTER PROCEDURE sp_productos_mas_vendidos
    @top INT
AS
SELECT TOP (@top) p.nombre,
       SUM(d.cantidad) AS unidades,
       SUM(d.subtotal) AS monto
FROM DetalleVenta d
INNER JOIN Producto p ON p.id = d.id_producto
GROUP BY p.id, p.nombre
ORDER BY unidades DESC;
GO

/* ---------------------- DATOS INICIALES ---------------------- */

IF NOT EXISTS (SELECT 1 FROM Cliente WHERE dni = '00000000')
    INSERT INTO Cliente (nombre, dni, telefono)
    VALUES ('Cliente general', '00000000', NULL);

IF NOT EXISTS (SELECT 1 FROM Empleado WHERE usuario = 'admin')
    INSERT INTO Empleado (nombre, dni, telefono, usuario, clave, rol)
    VALUES ('Administrador', '11111111', NULL, 'admin',
            '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'ADMIN');

IF NOT EXISTS (SELECT 1 FROM Empleado WHERE usuario = 'vendedor')
    INSERT INTO Empleado (nombre, dni, telefono, usuario, clave, rol)
    VALUES ('Vendedor de prueba', '22222222', NULL, 'vendedor',
            '56976bf24998ca63e35fe4f1e2469b5751d1856003e8d16fef0aafef496ed044', 'VENDEDOR');

IF NOT EXISTS (SELECT 1 FROM Producto)
    INSERT INTO Producto (nombre, precio, stock, tipo, fecha_vencimiento) VALUES
    ('Arroz 5kg',        24.50, 30, 'NO_PERECIBLE', NULL),
    ('Aceite 1L',         9.90, 25, 'NO_PERECIBLE', NULL),
    ('Azucar 1kg',        4.20, 40, 'NO_PERECIBLE', NULL),
    ('Leche 1L',          5.20, 40, 'PERECIBLE', DATEADD(DAY, 2,  CAST(GETDATE() AS DATE))),
    ('Yogurt 1L',         7.50, 20, 'PERECIBLE', DATEADD(DAY, 10, CAST(GETDATE() AS DATE))),
    ('Pan de molde',      8.90,  4, 'PERECIBLE', DATEADD(DAY, 6,  CAST(GETDATE() AS DATE)));
GO
SELECT * FROM Producto
SELECT * FROM Empleado
SELECT * FROM Cliente