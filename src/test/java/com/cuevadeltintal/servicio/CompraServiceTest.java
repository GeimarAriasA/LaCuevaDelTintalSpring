package com.cuevadeltintal.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cuevadeltintal.dto.CompraSolicitud;
import com.cuevadeltintal.dto.ItemSolicitud;
import com.cuevadeltintal.excepcion.DatosInvalidosException;
import com.cuevadeltintal.modelo.Compra;
import com.cuevadeltintal.modelo.Inventario;
import com.cuevadeltintal.modelo.MovimientoInventario.TipoMovimiento;
import com.cuevadeltintal.modelo.Producto;
import com.cuevadeltintal.modelo.Proveedor;
import com.cuevadeltintal.modelo.Usuario;
import com.cuevadeltintal.repositorio.CompraRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Pruebas del registro y consulta de compras (HU-008 y HU-009).
 */
@ExtendWith(MockitoExtension.class)
class CompraServiceTest {

    @Mock
    private CompraRepository compraRepository;
    @Mock
    private ProveedorService proveedorService;
    @Mock
    private UsuarioService usuarioService;
    @Mock
    private ProductoService productoService;
    @Mock
    private MovimientoInventarioService movimientoService;

    private CompraService compraService;

    @BeforeEach
    void prepararServicio() {
        compraService = new CompraService(compraRepository, proveedorService, usuarioService, productoService,
                movimientoService);
    }

    @Test
    void compraCalculaTotalYSumaUnidadesAlInventario() {
        Producto ron = new Producto();
        ron.setNombre("Ron Medellin");
        ron.asignarInventario(new Inventario(5, 2));
        when(proveedorService.buscar(1)).thenReturn(new Proveedor());
        when(usuarioService.buscarActivo(1)).thenReturn(new Usuario());
        when(productoService.buscarProducto(5)).thenReturn(ron);
        when(compraRepository.save(any(Compra.class))).thenAnswer(i -> i.getArgument(0));

        Compra compra = compraService.registrar(new CompraSolicitud(1, 1,
                List.of(new ItemSolicitud(5, 12, new BigDecimal("30000")))));

        assertEquals(new BigDecimal("360000"), compra.getTotal());
        verify(movimientoService).registrar(eq(ron), eq(TipoMovimiento.ENTRADA), eq(12), any());
    }

    @Test
    void compraSinPrecioUnitarioSeRechaza() {
        when(proveedorService.buscar(1)).thenReturn(new Proveedor());
        when(usuarioService.buscarActivo(1)).thenReturn(new Usuario());

        assertThrows(DatosInvalidosException.class, () -> compraService.registrar(
                new CompraSolicitud(1, 1, List.of(new ItemSolicitud(5, 12, null)))));
        verify(compraRepository, never()).save(any());
    }

    @Test
    void rangoDeFechasInvertidoSeRechaza() {
        assertThrows(DatosInvalidosException.class,
                () -> compraService.listar(LocalDate.of(2026, 12, 31), LocalDate.of(2026, 12, 1), null));
    }
}
