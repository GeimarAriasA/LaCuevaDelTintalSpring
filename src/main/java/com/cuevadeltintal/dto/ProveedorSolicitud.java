package com.cuevadeltintal.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Datos que recibe la API para registrar o actualizar un proveedor (HU-014).
 */
public record ProveedorSolicitud(
        @NotBlank(message = "El nombre o razon social es obligatorio")
        @Size(max = 100, message = "El nombre no puede superar 100 caracteres")
        String nombre,

        @NotBlank(message = "La identificacion (NIT o cedula) es obligatoria")
        @Size(min = 5, max = 20, message = "La identificacion debe tener entre 5 y 20 caracteres")
        @Pattern(regexp = "^[0-9-]*$", message = "La identificacion solo admite numeros y guion")
        String identificacion,

        @Size(max = 20, message = "El telefono no puede superar 20 caracteres")
        @Pattern(regexp = "^[0-9 +()-]*$", message = "El telefono solo admite numeros, espacios, +, ( ) y guion")
        String telefono,

        @Email(message = "El correo no tiene un formato valido")
        @Size(max = 100, message = "El correo no puede superar 100 caracteres")
        String correo,

        @Size(max = 150, message = "La direccion no puede superar 150 caracteres")
        String direccion) {
}
