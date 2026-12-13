package com.cuevadeltintal.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/**
 * Entidad JPA que representa una entrada o salida de unidades de un producto
 * (tabla {@code movimiento_inventario}). Conserva el historial de cambios del inventario.
 */
@Entity
@Table(name = "movimiento_inventario")
public class MovimientoInventario {

    /** Tipos de movimiento permitidos. */
    public enum TipoMovimiento {
        /** Ingreso de unidades, por ejemplo una compra o una devolucion. */
        ENTRADA,
        /** Retiro de unidades, por ejemplo una venta o un consumo interno. */
        SALIDA
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_movimiento")
    private Integer idMovimiento;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_producto", nullable = false)
    private Producto producto;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false, length = 10)
    private TipoMovimiento tipo;

    @Column(name = "cantidad", nullable = false)
    private int cantidad;

    /** Existencias del producto despues de aplicar el movimiento. */
    @Column(name = "cantidad_resultante", nullable = false)
    private int cantidadResultante;

    @Column(name = "observacion", length = 255)
    private String observacion;

    /** Fecha asignada por MySQL al insertar el registro. */
    @Column(name = "fecha", insertable = false, updatable = false)
    private LocalDateTime fecha;

    /** Constructor vacio requerido por JPA. */
    public MovimientoInventario() {
    }

    /**
     * Crea un movimiento con todos sus datos.
     *
     * @param producto           producto afectado
     * @param tipo               entrada o salida
     * @param cantidad           unidades que entran o salen
     * @param cantidadResultante existencias despues del movimiento
     * @param observacion        detalle opcional del movimiento
     */
    public MovimientoInventario(Producto producto, TipoMovimiento tipo, int cantidad,
            int cantidadResultante, String observacion) {
        this.producto = producto;
        this.tipo = tipo;
        this.cantidad = cantidad;
        this.cantidadResultante = cantidadResultante;
        this.observacion = observacion;
    }

    public Integer getIdMovimiento() {
        return idMovimiento;
    }

    public Producto getProducto() {
        return producto;
    }

    public TipoMovimiento getTipo() {
        return tipo;
    }

    public int getCantidad() {
        return cantidad;
    }

    public int getCantidadResultante() {
        return cantidadResultante;
    }

    public String getObservacion() {
        return observacion;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }
}
