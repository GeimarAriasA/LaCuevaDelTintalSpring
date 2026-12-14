package com.cuevadeltintal.servicio;

import com.cuevadeltintal.excepcion.DatosInvalidosException;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Convierte un rango de fechas (dias completos) en limites de fecha y hora para las consultas.
 *
 * @param inicio primer instante incluido, o {@code null} si no hay limite
 * @param fin    primer instante excluido (dia siguiente a la fecha final), o {@code null}
 */
record RangoFechas(LocalDateTime inicio, LocalDateTime fin) {

    /**
     * @param desde fecha inicial opcional
     * @param hasta fecha final opcional (se incluye el dia completo)
     * @return rango para la consulta
     * @throws DatosInvalidosException si la fecha inicial es posterior a la final
     */
    static RangoFechas de(LocalDate desde, LocalDate hasta) {
        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            throw new DatosInvalidosException("La fecha inicial no puede ser posterior a la fecha final");
        }
        return new RangoFechas(desde == null ? null : desde.atStartOfDay(),
                hasta == null ? null : hasta.plusDays(1).atStartOfDay());
    }
}
