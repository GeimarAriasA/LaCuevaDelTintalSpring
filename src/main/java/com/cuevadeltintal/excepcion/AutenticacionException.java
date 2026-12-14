package com.cuevadeltintal.excepcion;

/**
 * Excepcion lanzada cuando el correo o la contrasena no son validos, o la cuenta
 * esta desactivada. La API la convierte en HTTP 401.
 */
public class AutenticacionException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * @param mensaje descripcion del error que se mostrara al usuario
     */
    public AutenticacionException(String mensaje) {
        super(mensaje);
    }
}
