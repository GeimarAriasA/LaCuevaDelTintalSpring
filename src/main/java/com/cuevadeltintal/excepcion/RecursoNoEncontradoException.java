package com.cuevadeltintal.excepcion;

/**
 * Excepcion lanzada cuando se consulta un registro que no existe en la base de datos.
 */
public class RecursoNoEncontradoException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * @param mensaje descripcion del recurso no encontrado
     */
    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
