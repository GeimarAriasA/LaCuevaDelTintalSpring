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
