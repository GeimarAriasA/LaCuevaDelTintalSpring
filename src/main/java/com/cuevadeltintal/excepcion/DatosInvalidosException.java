package com.cuevadeltintal.excepcion;

/**
 * Excepcion lanzada cuando los datos recibidos no son validos y la validacion
 * depende de la operacion (por ejemplo, un rango de fechas invertido). La API la
 * convierte en HTTP 400.
 */
public class DatosInvalidosException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * @param mensaje descripcion del error que se mostrara al usuario
     */
    public DatosInvalidosException(String mensaje) {
        super(mensaje);
    }
}
