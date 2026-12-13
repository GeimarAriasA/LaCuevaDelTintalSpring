package com.cuevadeltintal.dto;

import com.cuevadeltintal.modelo.MovimientoInventario.TipoMovimiento;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Objeto de transferencia con los datos del formulario de entradas y salidas de inventario.
 */
public class MovimientoFormulario {

    @NotNull(message = "Seleccione el tipo de movimiento")
    private TipoMovimiento tipo;

    @NotNull(message = "La cantidad es obligatoria")
    @Min(value = 1, message = "La cantidad debe ser mayor que cero")
    @Max(value = 99999, message = "La cantidad no puede superar 99999 unidades")
    private Integer cantidad;

    @Size(max = 255, message = "La observacion no puede superar 255 caracteres")
    @Pattern(regexp = ProductoFormulario.PATRON_TEXTO_LIBRE,
            message = "La observacion no admite los caracteres < > { } $ # @ *")
    private String observacion;

    public TipoMovimiento getTipo() {
        return tipo;
    }

    public void setTipo(TipoMovimiento tipo) {
        this.tipo = tipo;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }
}
