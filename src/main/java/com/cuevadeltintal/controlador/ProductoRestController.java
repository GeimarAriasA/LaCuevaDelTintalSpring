package com.cuevadeltintal.controlador;

import com.cuevadeltintal.excepcion.RecursoNoEncontradoException;
import com.cuevadeltintal.modelo.Producto;
import com.cuevadeltintal.servicio.ProductoService;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * API REST de solo consulta para productos (ruta {@code /api/productos}).
 *
 * <p>Devuelve JSON para que otros clientes, como la aplicacion movil del
 * prototipo, puedan consultar el inventario.</p>
 */
@RestController
@RequestMapping("/api/productos")
public class ProductoRestController {

    private final ProductoService productoService;

    /**
     * @param productoService servicio de productos
     */
    public ProductoRestController(ProductoService productoService) {
        this.productoService = productoService;
    }

    /**
     * GET /api/productos: lista los productos, opcionalmente filtrados por nombre.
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
     * GET /api/productos/{id}: consulta un producto por su codigo.
     *
     * @param idProducto codigo del producto
     * @return producto en JSON o 404 si no existe
     */
    @GetMapping("/{idProducto}")
    public ResponseEntity<ProductoRespuesta> buscarProducto(@PathVariable Integer idProducto) {
        try {
            return ResponseEntity.ok(ProductoRespuesta.desdeEntidad(productoService.buscarProducto(idProducto)));
        } catch (RecursoNoEncontradoException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Estructura JSON de un producto. Evita exponer directamente las entidades JPA.
     */
    public record ProductoRespuesta(Integer idProducto, String nombre, String categoria,
            BigDecimal precioVenta, int cantidadDisponible, int stockMinimo,
            boolean stockBajo, boolean activo) {

        /**
         * Convierte una entidad en su representacion JSON.
         *
         * @param producto entidad a convertir
         * @return registro con los datos del producto
         */
        static ProductoRespuesta desdeEntidad(Producto producto) {
            int cantidad = producto.getInventario() != null ? producto.getInventario().getCantidadDisponible() : 0;
            int minimo = producto.getInventario() != null ? producto.getInventario().getStockMinimo() : 0;
            return new ProductoRespuesta(producto.getIdProducto(), producto.getNombre(),
                    producto.getCategoria().getNombre(), producto.getPrecioVenta(),
                    cantidad, minimo, producto.tieneStockBajo(), producto.isEstado());
        }
    }
}
