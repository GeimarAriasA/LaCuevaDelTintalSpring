package com.cuevadeltintal.controlador;

import com.cuevadeltintal.dto.MovimientoFormulario;
import com.cuevadeltintal.dto.ProductoFormulario;
import com.cuevadeltintal.modelo.MovimientoInventario;
import com.cuevadeltintal.modelo.Producto;
import com.cuevadeltintal.servicio.MovimientoInventarioService;
import com.cuevadeltintal.servicio.ProductoService;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * API REST del modulo de productos (ruta {@code /api/productos}).
 *
 * <p>Devuelve y recibe JSON. La consume el frontend en React y reutiliza los mismos
 * servicios y validaciones de la aplicacion web, por lo que las reglas de negocio
 * se aplican igual en ambas interfaces.</p>
 */
@Tag(name = "Productos", description = "Registrar, consultar, actualizar, desactivar productos y movimientos de inventario (HU-001 a HU-006)")
@RestController
@RequestMapping("/api/productos")
public class ProductoRestController {

    private final ProductoService productoService;
    private final MovimientoInventarioService movimientoService;

    /**
     * @param productoService   servicio de productos
     * @param movimientoService servicio de entradas y salidas de inventario
     */
    public ProductoRestController(ProductoService productoService,
            MovimientoInventarioService movimientoService) {
        this.productoService = productoService;
        this.movimientoService = movimientoService;
    }

    /**
     * GET /api/productos: lista los productos, opcionalmente filtrados por nombre o categoria.
     *
     * @param buscar texto de busqueda opcional
     * @return lista de productos en formato JSON
     */
    @GetMapping
    public List<ProductoRespuesta> listarProductos(@RequestParam(required = false) String buscar) {
        return productoService.listarProductos(buscar).stream()
                .map(ProductoRespuesta::desdeEntidad)
                .toList();
    }

    /**
     * GET /api/productos/{id}: consulta un producto por su codigo (404 si no existe).
     *
     * @param idProducto codigo del producto
     * @return producto en JSON
     */
    @GetMapping("/{idProducto}")
    public ProductoRespuesta buscarProducto(@PathVariable Integer idProducto) {
        return ProductoRespuesta.desdeEntidad(productoService.buscarProducto(idProducto));
    }

    /**
     * POST /api/productos: registra un producto con su inventario inicial (HU-001).
     *
     * @param formulario datos validados del producto
     * @return producto creado (HTTP 201)
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductoRespuesta registrarProducto(@Valid @RequestBody ProductoFormulario formulario) {
        formulario.setIdProducto(null);
        return ProductoRespuesta.desdeEntidad(productoService.guardarProducto(formulario));
    }

    /**
     * PUT /api/productos/{id}: actualiza o desactiva un producto (HU-003 y HU-004).
     *
     * @param idProducto codigo del producto
     * @param formulario datos validados del producto
     * @return producto actualizado
     */
    @PutMapping("/{idProducto}")
    public ProductoRespuesta actualizarProducto(@PathVariable Integer idProducto,
            @Valid @RequestBody ProductoFormulario formulario) {
        formulario.setIdProducto(idProducto);
        return ProductoRespuesta.desdeEntidad(productoService.guardarProducto(formulario));
    }

    /**
     * DELETE /api/productos/{id}: elimina un producto y su inventario.
     *
     * @param idProducto codigo del producto
     */
    @DeleteMapping("/{idProducto}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarProducto(@PathVariable Integer idProducto) {
        productoService.eliminarProducto(idProducto);
    }

    /**
     * GET /api/productos/{id}/movimientos: historial de entradas y salidas (HU-006).
     *
     * @param idProducto codigo del producto
     * @return movimientos del mas reciente al mas antiguo
     */
    @GetMapping("/{idProducto}/movimientos")
    public List<MovimientoRespuesta> listarMovimientos(@PathVariable Integer idProducto) {
        productoService.buscarProducto(idProducto);
        return movimientoService.listarMovimientos(idProducto).stream()
                .map(MovimientoRespuesta::desdeEntidad)
                .toList();
    }

    /**
     * POST /api/productos/{id}/movimientos: registra una entrada o salida de inventario (HU-006).
     *
     * @param idProducto codigo del producto
     * @param formulario tipo, cantidad y observacion validados
     * @return producto con las existencias actualizadas (HTTP 201)
     */
    @PostMapping("/{idProducto}/movimientos")
    @ResponseStatus(HttpStatus.CREATED)
    public ProductoRespuesta registrarMovimiento(@PathVariable Integer idProducto,
            @Valid @RequestBody MovimientoFormulario formulario) {
        movimientoService.registrarMovimiento(idProducto, formulario);
        return ProductoRespuesta.desdeEntidad(productoService.buscarProducto(idProducto));
    }

    /**
     * Estructura JSON de un producto. Evita exponer directamente las entidades JPA.
     */
    public record ProductoRespuesta(Integer idProducto, String nombre, String descripcion,
            Integer idCategoria, String categoria, BigDecimal precioVenta,
            int cantidadDisponible, int stockMinimo, boolean stockBajo, boolean activo,
            LocalDateTime fechaActualizacion) {

        /**
         * Convierte una entidad en su representacion JSON.
         *
         * @param producto entidad a convertir
         * @return registro con los datos del producto
         */
        static ProductoRespuesta desdeEntidad(Producto producto) {
            var inventario = producto.getInventario();
            return new ProductoRespuesta(producto.getIdProducto(), producto.getNombre(),
                    producto.getDescripcion(), producto.getCategoria().getIdCategoria(),
                    producto.getCategoria().getNombre(), producto.getPrecioVenta(),
                    inventario != null ? inventario.getCantidadDisponible() : 0,
                    inventario != null ? inventario.getStockMinimo() : 0,
                    producto.tieneStockBajo(), producto.isEstado(),
                    inventario != null ? inventario.getFechaActualizacion() : null);
        }
    }

    /**
     * Estructura JSON de un movimiento de inventario.
     */
    public record MovimientoRespuesta(Integer idMovimiento, String tipo, int cantidad,
            int cantidadResultante, String observacion, LocalDateTime fecha) {

        static MovimientoRespuesta desdeEntidad(MovimientoInventario movimiento) {
            return new MovimientoRespuesta(movimiento.getIdMovimiento(), movimiento.getTipo().name(),
                    movimiento.getCantidad(), movimiento.getCantidadResultante(),
                    movimiento.getObservacion(), movimiento.getFecha());
        }
    }
}
