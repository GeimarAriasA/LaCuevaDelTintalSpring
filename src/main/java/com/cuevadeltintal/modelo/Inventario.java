package com.cuevadeltintal.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/**
 * Entidad JPA que representa las existencias de un producto.
 *
 * <p>Se mapea a la tabla {@code inventario}, que tiene una relacion 1:1 con
 * {@code producto} mediante la columna unica {@code id_producto}.</p>
 */
@Entity
@Table(name = "inventario")
public class Inventario {

    /** Identificador autoincremental del registro de inventario. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_inventario")
    private Integer idInventario;

    /** Producto al que pertenece este inventario (lado propietario de la relacion). */
    @OneToOne(optional = false)
    @JoinColumn(name = "id_producto", nullable = false, unique = true)
    private Producto producto;

    /** Unidades disponibles en bodega. */
    @Column(name = "cantidad_disponible", nullable = false)
    private int cantidadDisponible;

    /** Cantidad minima antes de generar alerta de reabastecimiento. */
    @Column(name = "stock_minimo", nullable = false)
    private int stockMinimo;

    /** Fecha de la ultima modificacion; la asigna MySQL automaticamente. */
    @Column(name = "fecha_actualizacion", insertable = false, updatable = false)
    private LocalDateTime fechaActualizacion;

    /** Constructor vacio requerido por JPA. */
    public Inventario() {
    }

    /**
     * Crea un inventario con sus cantidades.
     *
     * @param cantidadDisponible unidades disponibles
     * @param stockMinimo        stock minimo permitido
     */
    public Inventario(int cantidadDisponible, int stockMinimo) {
        this.cantidadDisponible = cantidadDisponible;
        this.stockMinimo = stockMinimo;
    }

    /**
     * Regla de negocio de la historia de usuario de inventario: alertar cuando
     * las existencias llegan al stock minimo.
     *
     * @return {@code true} si la cantidad disponible es menor o igual al stock minimo
     */
    public boolean tieneStockBajo() {
        return cantidadDisponible <= stockMinimo;
    }

    public Integer getIdInventario() {
        return idInventario;
    }

    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        this.producto = producto;
    }

    public int getCantidadDisponible() {
        return cantidadDisponible;
    }

    public void setCantidadDisponible(int cantidadDisponible) {
        this.cantidadDisponible = cantidadDisponible;
    }

    public int getStockMinimo() {
        return stockMinimo;
    }

    public void setStockMinimo(int stockMinimo) {
        this.stockMinimo = stockMinimo;
    }

    public LocalDateTime getFechaActualizacion() {
        return fechaActualizacion;
    }
}
