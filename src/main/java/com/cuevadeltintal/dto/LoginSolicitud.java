package com.cuevadeltintal.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Credenciales para iniciar sesion (HU-017, criterio 4).
 */
public record LoginSolicitud(
        @NotBlank(message = "El correo es obligatorio")
        String correo,

        @NotBlank(message = "La contrasena es obligatoria")
        String contrasena) {
}
