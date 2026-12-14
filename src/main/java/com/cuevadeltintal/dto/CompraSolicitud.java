package com.cuevadeltintal.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * Datos para registrar una compra a un proveedor (HU-008).
 */
public record CompraSolicitud(
        @NotNull(message = "El proveedor es obligatorio")
        Integer idProveedor,

        @NotNull(message = "El usuario que registra la compra es obligatorio")
        Integer idUsuario,

        @NotEmpty(message = "La compra debe tener al menos un producto")
        List<@Valid ItemSolicitud> productos) {
}
