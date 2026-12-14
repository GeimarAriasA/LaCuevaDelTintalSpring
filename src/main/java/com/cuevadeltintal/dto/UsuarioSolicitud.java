package com.cuevadeltintal.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Datos para crear o actualizar un usuario (HU-017).
 *
 * <p>La contrasena es obligatoria al crear; al actualizar se puede omitir para conservar la actual.</p>
 */
public record UsuarioSolicitud(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre no puede superar 100 caracteres")
        @Pattern(regexp = "^[A-Za-zÁÉÍÓÚáéíóúÑñ .'-]*$", message = "El nombre solo admite letras y espacios")
        String nombre,

        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no tiene un formato valido")
        @Size(max = 100, message = "El correo no puede superar 100 caracteres")
        String correo,

        @Size(min = 8, max = 64, message = "La contrasena debe tener entre 8 y 64 caracteres")
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*[0-9]).*$", message = "La contrasena debe tener al menos una letra y un numero")
        String contrasena,

        @NotNull(message = "El rol es obligatorio")
        Integer idRol) {
}
