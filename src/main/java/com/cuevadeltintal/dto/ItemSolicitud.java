package com.cuevadeltintal.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * Un producto dentro de una compra o una venta.
 *
 * @param idProducto     codigo del producto
 * @param cantidad       unidades (1 a 9999)
 * @param precioUnitario precio pagado al proveedor; obligatorio solo en compras.
 *                       En las ventas se usa el precio de venta del producto.
 */
public record ItemSolicitud(
        @NotNull(message = "El producto es obligatorio")
        Integer idProducto,

        @NotNull(message = "La cantidad es obligatoria")
        @Min(value = 1, message = "La cantidad debe ser mayor que cero")
        @Max(value = 9999, message = "La cantidad no puede superar 9999 unidades")
        Integer cantidad,

        @DecimalMin(value = "0.01", message = "El precio unitario debe ser mayor que cero")
        BigDecimal precioUnitario) {
}
