package com.cuevadeltintal.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * Datos para registrar una venta (HU-010). El cliente es opcional.
 */
public record VentaSolicitud(
        Integer idCliente,

        @NotNull(message = "El vendedor es obligatorio")
        Integer idUsuario,

        @NotEmpty(message = "La venta debe tener al menos un producto")
        List<@Valid ItemSolicitud> productos) {
}
