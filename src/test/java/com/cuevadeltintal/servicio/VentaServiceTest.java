package com.cuevadeltintal.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cuevadeltintal.dto.ItemSolicitud;
import com.cuevadeltintal.dto.VentaSolicitud;
import com.cuevadeltintal.excepcion.ReglaNegocioException;
import com.cuevadeltintal.modelo.Inventario;
import com.cuevadeltintal.modelo.MovimientoInventario.TipoMovimiento;
import com.cuevadeltintal.modelo.Producto;
import com.cuevadeltintal.modelo.Usuario;
import com.cuevadeltintal.modelo.Venta;
import com.cuevadeltintal.repositorio.VentaRepository;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Pruebas del registro de ventas (HU-010).
 */
@ExtendWith(MockitoExtension.class)
class VentaServiceTest {

    @Mock
    private VentaRepository ventaRepository;
    @Mock
    private ClienteService clienteService;
    @Mock
    private UsuarioService usuarioService;
    @Mock
    private ProductoService productoService;
    @Mock
    private MovimientoInventarioService movimientoService;

    private VentaService ventaService;
    private Producto cerveza;

    /** Prepara una cerveza de $5.000 con 10 unidades y un vendedor activo. */
    @BeforeEach
    void prepararDatos() {
        ventaService = new VentaService(ventaRepository, clienteService, usuarioService, productoService,
                movimientoService);
        cerveza = new Producto();
        cerveza.setIdProducto(1);
        cerveza.setNombre("Cerveza Aguila");
        cerveza.setPrecioVenta(new BigDecimal("5000"));
        cerveza.asignarInventario(new Inventario(10, 3));
        when(usuarioService.buscarActivo(1)).thenReturn(new Usuario());
    }

    @Test
    void ventaCalculaTotalAgrupaProductoYDescuentaInventario() {
        when(productoService.buscarProducto(1)).thenReturn(cerveza);
        when(ventaRepository.save(any(Venta.class))).thenAnswer(i -> i.getArgument(0));

        Venta venta = ventaService.registrar(new VentaSolicitud(null, 1,
                List.of(new ItemSolicitud(1, 2, null), new ItemSolicitud(1, 1, null))));

        assertEquals(1, venta.getDetalles().size());
        assertEquals(new BigDecimal("15000"), venta.getTotal());
        verify(movimientoService).registrar(eq(cerveza), eq(TipoMovimiento.SALIDA), eq(3), anyString());
    }

    @Test
    void ventaSinExistenciasSuficientesSeRechaza() {
        when(productoService.buscarProducto(1)).thenReturn(cerveza);

        ReglaNegocioException error = assertThrows(ReglaNegocioException.class, () -> ventaService.registrar(
                new VentaSolicitud(null, 1, List.of(new ItemSolicitud(1, 11, null)))));

        assertEquals("No hay existencias suficientes de Cerveza Aguila: solo hay 10 unidades disponibles",
                error.getMessage());
        verify(ventaRepository, never()).save(any());
    }

    @Test
    void productoInactivoNoSePuedeVender() {
        cerveza.setEstado(false);
        when(productoService.buscarProducto(1)).thenReturn(cerveza);

        assertThrows(ReglaNegocioException.class, () -> ventaService.registrar(
                new VentaSolicitud(null, 1, List.of(new ItemSolicitud(1, 1, null)))));
        verify(movimientoService, never()).registrar(any(), any(), anyInt(), any());
    }
}
