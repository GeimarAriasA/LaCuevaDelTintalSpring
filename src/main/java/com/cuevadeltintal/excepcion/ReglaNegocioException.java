package com.cuevadeltintal.excepcion;

/**
 * Excepcion lanzada por la capa de servicios cuando una operacion incumple
 * una regla de negocio (nombre duplicado, categoria con productos, etc.).
 */
public class ReglaNegocioException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * @param mensaje descripcion del error que se mostrara al usuario
     */
    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
