package com.cuevadeltintal.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Datos que recibe la API para registrar o actualizar un cliente (HU-013).
 */
public record ClienteSolicitud(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre no puede superar 100 caracteres")
        @Pattern(regexp = "^[A-Za-zÁÉÍÓÚáéíóúÑñ .'-]*$", message = "El nombre solo admite letras y espacios")
        String nombre,

        @NotBlank(message = "La identificacion es obligatoria")
        @Pattern(regexp = "^[0-9]{5,15}$", message = "La identificacion debe tener entre 5 y 15 numeros")
        String identificacion,

        @Size(max = 20, message = "El telefono no puede superar 20 caracteres")
        @Pattern(regexp = "^[0-9 +()-]*$", message = "El telefono solo admite numeros, espacios, +, ( ) y guion")
        String telefono,

        @Email(message = "El correo no tiene un formato valido")
        @Size(max = 100, message = "El correo no puede superar 100 caracteres")
        String correo) {
}
