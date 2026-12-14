package com.cuevadeltintal.servicio;

import com.cuevadeltintal.excepcion.DatosInvalidosException;
import com.cuevadeltintal.modelo.DetalleVenta;
import com.cuevadeltintal.modelo.Producto;
import com.cuevadeltintal.modelo.Venta;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Genera los reportes de ventas e inventario (HU-015 y HU-016).
 */
@Service
public class ReporteService {

    private final VentaService ventaService;
    private final ProductoService productoService;

    public ReporteService(VentaService ventaService, ProductoService productoService) {
        this.ventaService = ventaService;
        this.productoService = productoService;
    }

    /** Fila del reporte de ventas: unidades e ingresos de un producto. */
    public record ProductoVendido(Integer idProducto, String producto, int unidades, BigDecimal ingresos) {
    }

    /** Reporte de ventas de un periodo (HU-015). */
    public record ReporteVentas(LocalDate desde, LocalDate hasta, int cantidadVentas,
            BigDecimal totalIngresos, List<ProductoVendido> productos) {
    }

    /** Fila del reporte de inventario. */
    public record ExistenciaProducto(Integer idProducto, String producto, String categoria,
            int cantidadDisponible, int stockMinimo, boolean stockBajo, boolean activo) {
    }

    /** Reporte de inventario actual (HU-016). */
    public record ReporteInventario(int totalProductos, int totalUnidades, int productosConStockBajo,
            BigDecimal valorInventario, List<ExistenciaProducto> productos) {
    }

    /**
     * Calcula cantidad de ventas, total de ingresos y unidades por producto en un periodo.
     *
     * @param desde fecha inicial (obligatoria)
     * @param hasta fecha final (obligatoria, incluida)
     * @return reporte ordenado de mayor a menor ingreso
     */
    @Transactional(readOnly = true)
    public ReporteVentas reporteVentas(LocalDate desde, LocalDate hasta) {
        if (desde == null || hasta == null) {
            throw new DatosInvalidosException("Debe indicar la fecha inicial y la fecha final");
        }
        List<Venta> ventas = ventaService.listar(desde, hasta);
        BigDecimal total = BigDecimal.ZERO;
        Map<Integer, ProductoVendido> porProducto = new LinkedHashMap<>();
        for (Venta venta : ventas) {
            total = total.add(venta.getTotal());
            for (DetalleVenta detalle : venta.getDetalles()) {
                Producto producto = detalle.getProducto();
                porProducto.merge(producto.getIdProducto(),
                        new ProductoVendido(producto.getIdProducto(), producto.getNombre(),
                                detalle.getCantidad(), detalle.getSubtotal()),
                        (a, b) -> new ProductoVendido(a.idProducto(), a.producto(),
                                a.unidades() + b.unidades(), a.ingresos().add(b.ingresos())));
            }
        }
        List<ProductoVendido> productos = porProducto.values().stream()
                .sorted(Comparator.comparing(ProductoVendido::ingresos).reversed())
                .toList();
        return new ReporteVentas(desde, hasta, ventas.size(), total, productos);
    }

    /**
     * Resume las existencias actuales e identifica los productos con stock bajo.
     *
     * @return reporte de inventario
     */
    @Transactional(readOnly = true)
    public ReporteInventario reporteInventario() {
        List<Producto> productos = productoService.listarProductos(null);
        int unidades = 0;
        int bajos = 0;
        BigDecimal valor = BigDecimal.ZERO;
        List<ExistenciaProducto> filas = new ArrayList<>();
        for (Producto producto : productos) {
            int disponible = producto.getInventario().getCantidadDisponible();
            unidades += disponible;
            if (producto.tieneStockBajo()) {
                bajos++;
            }
            valor = valor.add(producto.getPrecioVenta().multiply(BigDecimal.valueOf(disponible)));
            filas.add(new ExistenciaProducto(producto.getIdProducto(), producto.getNombre(),
                    producto.getCategoria().getNombre(), disponible,
                    producto.getInventario().getStockMinimo(), producto.tieneStockBajo(), producto.isEstado()));
        }
        return new ReporteInventario(productos.size(), unidades, bajos, valor, filas);
    }
}
