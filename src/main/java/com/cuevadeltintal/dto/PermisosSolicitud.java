package com.cuevadeltintal.dto;

import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * Lista de permisos que se asignan a un rol (HU-018). Reemplaza los permisos actuales.
 */
public record PermisosSolicitud(
        @NotNull(message = "La lista de permisos es obligatoria")
        List<Integer> permisos) {
}
