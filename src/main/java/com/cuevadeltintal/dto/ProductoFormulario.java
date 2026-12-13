package com.cuevadeltintal.dto;

import com.cuevadeltintal.modelo.Inventario;
import com.cuevadeltintal.modelo.Producto;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/**
 * Objeto de transferencia de datos (DTO) que recibe la informacion del
 * formulario HTML de productos.
 *
 * <p>Une en un solo objeto los datos de las tablas {@code producto} e
 * {@code inventario} y declara las validaciones con Bean Validation, que
 * Spring ejecuta automaticamente con la anotacion {@code @Valid}.</p>
 */
public class ProductoFormulario {

    /** Codigo del producto; es nulo cuando se registra uno nuevo. */
    private Integer idProducto;

    @NotNull(message = "Seleccione una categoria")
    private Integer idCategoria;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100, message = "El nombre no puede superar 100 caracteres")
    private String nombre;

    @Size(max = 255, message = "La descripcion no puede superar 255 caracteres")
    private String descripcion;

    @NotNull(message = "El precio de venta es obligatorio")
    @DecimalMin(value = "0.0", message = "El precio no puede ser negativo")
    @Digits(integer = 8, fraction = 2, message = "El precio admite 8 enteros y 2 decimales")
    private BigDecimal precioVenta;

    @NotNull(message = "La cantidad disponible es obligatoria")
    @Min(value = 0, message = "La cantidad no puede ser negativa")
    private Integer cantidadDisponible;

    @NotNull(message = "El stock minimo es obligatorio")
    @Min(value = 0, message = "El stock minimo no puede ser negativo")
    private Integer stockMinimo;

    /** Estado del producto: activo por defecto. */
    private boolean estado = true;

    /**
     * Construye el formulario a partir de una entidad, para la opcion "Editar".
     *
     * @param producto entidad consultada en la base de datos
     * @return formulario con los datos del producto
     */
    public static ProductoFormulario desdeEntidad(Producto producto) {
        ProductoFormulario formulario = new ProductoFormulario();
        formulario.setIdProducto(producto.getIdProducto());
        formulario.setIdCategoria(producto.getCategoria().getIdCategoria());
        formulario.setNombre(producto.getNombre());
        formulario.setDescripcion(producto.getDescripcion());
        formulario.setPrecioVenta(producto.getPrecioVenta());
        formulario.setEstado(producto.isEstado());
        Inventario inventario = producto.getInventario();
        formulario.setCantidadDisponible(inventario != null ? inventario.getCantidadDisponible() : 0);
        formulario.setStockMinimo(inventario != null ? inventario.getStockMinimo() : 0);
        return formulario;
    }

    /**
     * Indica si el formulario corresponde a una edicion.
     *
     * @return {@code true} si el producto ya tiene codigo
     */
    public boolean esEdicion() {
        return idProducto != null;
    }

    public Integer getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(Integer idProducto) {
        this.idProducto = idProducto;
    }

    public Integer getIdCategoria() {
        return idCategoria;
    }

    public void setIdCategoria(Integer idCategoria) {
        this.idCategoria = idCategoria;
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

    public Integer getCantidadDisponible() {
        return cantidadDisponible;
    }

    public void setCantidadDisponible(Integer cantidadDisponible) {
        this.cantidadDisponible = cantidadDisponible;
    }

    public Integer getStockMinimo() {
        return stockMinimo;
    }

    public void setStockMinimo(Integer stockMinimo) {
        this.stockMinimo = stockMinimo;
    }

    public boolean isEstado() {
        return estado;
    }

    public void setEstado(boolean estado) {
        this.estado = estado;
    }
}
