package com.cuevadeltintal.modelo;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;

/**
 * Entidad JPA que representa un producto que se vende en el bar.
 *
 * <p>Se mapea a la tabla {@code producto}. Relaciones:</p>
 * <ul>
 *   <li>Muchos productos pertenecen a una {@link Categoria} (N:1).</li>
 *   <li>Cada producto tiene un unico registro de {@link Inventario} (1:1).</li>
 * </ul>
 */
@Entity
@Table(name = "producto")
public class Producto {

    /** Identificador autoincremental del producto. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_producto")
    private Integer idProducto;

    /** Categoria a la que pertenece el producto. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_categoria", nullable = false)
    private Categoria categoria;

    /** Nombre comercial del producto. */
    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    /** Descripcion opcional (presentacion, contenido, etc.). */
    @Column(name = "descripcion", length = 255)
    private String descripcion;

    /** Precio de venta al publico en pesos colombianos. */
    @Column(name = "precio_venta", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioVenta;

    /** Indica si el producto esta activo para la venta. */
    @Column(name = "estado", nullable = false)
    private boolean estado = true;

    /**
     * Inventario asociado. Se guarda y elimina junto con el producto
     * gracias a {@code CascadeType.ALL} y {@code orphanRemoval}.
     */
    @OneToOne(mappedBy = "producto", cascade = CascadeType.ALL, orphanRemoval = true)
    private Inventario inventario;

    /** Constructor vacio requerido por JPA. */
    public Producto() {
    }

    /**
     * Asocia el inventario al producto manteniendo ambos lados de la relacion.
     *
     * @param inventario inventario del producto
     */
    public void asignarInventario(Inventario inventario) {
        this.inventario = inventario;
        if (inventario != null) {
            inventario.setProducto(this);
        }
    }

    /**
     * Indica si la cantidad disponible es igual o menor al stock minimo.
     *
     * @return {@code true} si el producto necesita reabastecerse
     */
    public boolean tieneStockBajo() {
        return inventario != null && inventario.tieneStockBajo();
    }

    public Integer getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(Integer idProducto) {
        this.idProducto = idProducto;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public BigDecimal getPrecioVenta() {
        return precioVenta;
    }

    public void setPrecioVenta(BigDecimal precioVenta) {
        this.precioVenta = precioVenta;
    }

    public boolean isEstado() {
        return estado;
    }

    public void setEstado(boolean estado) {
        this.estado = estado;
    }

    public Inventario getInventario() {
        return inventario;
    }
}
