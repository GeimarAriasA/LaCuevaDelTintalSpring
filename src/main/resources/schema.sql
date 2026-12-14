-- Se ejecuta al iniciar la aplicacion (spring.sql.init.mode=always).
-- Crea la tabla del historial de entradas y salidas de inventario si aun no existe.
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

-- ===================================================================
-- AA5-EV03: ajustes para los servicios de clientes, proveedores y usuarios.
-- Todo es idempotente: se puede ejecutar en cada arranque sin duplicar datos.
-- ===================================================================

-- HU-013 y HU-014: columna identificacion (cedula o NIT) para evitar registros duplicados.
SET @existe = (SELECT COUNT(*) FROM information_schema.columns
               WHERE table_schema = DATABASE() AND table_name = 'cliente' AND column_name = 'identificacion');
SET @sentencia = IF(@existe = 0,
    'ALTER TABLE cliente ADD COLUMN identificacion VARCHAR(20) NULL UNIQUE AFTER nombre', 'SELECT 1');
PREPARE agregar_columna FROM @sentencia;
EXECUTE agregar_columna;
DEALLOCATE PREPARE agregar_columna;

SET @existe = (SELECT COUNT(*) FROM information_schema.columns
               WHERE table_schema = DATABASE() AND table_name = 'proveedor' AND column_name = 'identificacion');
SET @sentencia = IF(@existe = 0,
    'ALTER TABLE proveedor ADD COLUMN identificacion VARCHAR(20) NULL UNIQUE AFTER nombre', 'SELECT 1');
PREPARE agregar_columna FROM @sentencia;
EXECUTE agregar_columna;
DEALLOCATE PREPARE agregar_columna;

-- HU-018: permisos del sistema (uno por modulo).
INSERT IGNORE INTO permiso (id_permiso, nombre, descripcion) VALUES
    (1, 'PRODUCTOS',   'Registrar, actualizar y desactivar productos'),
    (2, 'INVENTARIO',  'Consultar inventario y registrar movimientos'),
    (3, 'COMPRAS',     'Registrar y consultar compras'),
    (4, 'VENTAS',      'Registrar y consultar ventas'),
    (5, 'CLIENTES',    'Registrar y consultar clientes'),
    (6, 'PROVEEDORES', 'Administrar proveedores'),
    (7, 'REPORTES',    'Generar reportes de ventas e inventario'),
    (8, 'USUARIOS',    'Administrar usuarios, roles y permisos');

-- Permisos iniciales por rol; solo se cargan si la tabla esta vacia para no
-- deshacer los cambios que el administrador haga despues.
INSERT INTO rol_permiso (id_rol, id_permiso)
SELECT r.id_rol, p.id_permiso
FROM rol r JOIN permiso p
WHERE ((r.nombre = 'Administrador')
    OR (r.nombre = 'Cajero' AND p.nombre IN ('INVENTARIO', 'VENTAS', 'CLIENTES'))
    OR (r.nombre = 'Mesero' AND p.nombre IN ('VENTAS', 'CLIENTES')))
  AND NOT EXISTS (SELECT 1 FROM (SELECT id_rol FROM rol_permiso) AS existentes);

-- HU-017: usuario administrador inicial (correo admin@cuevatintal.com, contrasena Admin2026).
-- La contrasena esta cifrada con BCrypt.
INSERT IGNORE INTO usuario (id_rol, nombre, correo, contrasena, estado)
SELECT 1, 'Administrador', 'admin@cuevatintal.com',
       '$2a$10$o8lB2laeeNPbawXTjjh7RO2W/kZDeBHCw1cnJNtnuB6kVh8qctQNK', 1
FROM rol WHERE id_rol = 1;
