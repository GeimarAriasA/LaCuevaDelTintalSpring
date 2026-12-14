package com.cuevadeltintal.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import com.cuevadeltintal.excepcion.DatosInvalidosException;
import com.cuevadeltintal.modelo.Categoria;
import com.cuevadeltintal.modelo.DetalleVenta;
import com.cuevadeltintal.modelo.Inventario;
import com.cuevadeltintal.modelo.Producto;
import com.cuevadeltintal.modelo.Venta;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Pruebas de los reportes de ventas (HU-015) e inventario (HU-016).
 */
@ExtendWith(MockitoExtension.class)
class ReporteServiceTest {

    private static final LocalDate HOY = LocalDate.of(2026, 12, 13);

    @Mock
    private VentaService ventaService;
    @Mock
    private ProductoService productoService;

    private ReporteService reporteService;

    @BeforeEach
    void prepararServicio() {
        reporteService = new ReporteService(ventaService, productoService);
    }

    private static Producto producto(int id, String nombre, String precio, int disponible, int minimo) {
        Producto producto = new Producto();
        producto.setIdProducto(id);
        producto.setNombre(nombre);
        producto.setPrecioVenta(new BigDecimal(precio));
        producto.setCategoria(new Categoria("Licores", null));
        producto.setEstado(true);
        producto.asignarInventario(new Inventario(disponible, minimo));
        return producto;
    }

    private static Venta venta(Producto producto, int cantidad) {
        Venta venta = new Venta();
        venta.agregarDetalle(new DetalleVenta(producto, cantidad));
        return venta;
    }

    @Test
    void reporteVentasSumaIngresosYAgrupaPorProducto() {
        Producto cerveza = producto(1, "Cerveza Aguila", "4000", 50, 10);
        Producto ron = producto(2, "Ron Medellin", "65000", 8, 2);
        when(ventaService.listar(HOY, HOY)).thenReturn(List.of(venta(cerveza, 3), venta(cerveza, 2), venta(ron, 1)));

        ReporteService.ReporteVentas reporte = reporteService.reporteVentas(HOY, HOY);

        assertEquals(3, reporte.cantidadVentas());
        assertEquals(new BigDecimal("85000"), reporte.totalIngresos());
        assertEquals("Ron Medellin", reporte.productos().get(0).producto());
        assertEquals(5, reporte.productos().get(1).unidades());
    }

    @Test
    void reporteVentasExigeAmbasFechas() {
        assertThrows(DatosInvalidosException.class, () -> reporteService.reporteVentas(null, HOY));
    }

    @Test
    void reporteInventarioCuentaUnidadesStockBajoYValor() {
        when(productoService.listarProductos(null)).thenReturn(List.of(
                producto(1, "Cerveza Aguila", "4000", 50, 10), producto(2, "Ron Medellin", "65000", 1, 2)));

        ReporteService.ReporteInventario reporte = reporteService.reporteInventario();

        assertEquals(2, reporte.totalProductos());
        assertEquals(51, reporte.totalUnidades());
        assertEquals(1, reporte.productosConStockBajo());
        assertEquals(new BigDecimal("265000"), reporte.valorInventario());
    }
}
