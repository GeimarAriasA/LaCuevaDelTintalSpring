package com.cuevadeltintal.servicio;

/**
 * Utilidades de texto compartidas por los servicios.
 */
final class Textos {

    private Textos() {
    }

    /**
     * Quita los espacios de los extremos y convierte el texto vacio en {@code null}.
     *
     * @param texto texto recibido (puede ser nulo)
     * @return texto limpio o {@code null}
     */
    static String limpiar(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        return texto.trim();
    }
}
