package com.cuevadeltintal.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cuevadeltintal.dto.MovimientoFormulario;
import com.cuevadeltintal.excepcion.ReglaNegocioException;
import com.cuevadeltintal.modelo.Inventario;
import com.cuevadeltintal.modelo.MovimientoInventario;
import com.cuevadeltintal.modelo.MovimientoInventario.TipoMovimiento;
import com.cuevadeltintal.modelo.Producto;
import com.cuevadeltintal.repositorio.MovimientoInventarioRepository;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Pruebas de las entradas y salidas de inventario (HU-006).
 */
@ExtendWith(MockitoExtension.class)
class MovimientoInventarioServiceTest {

    @Mock
    private MovimientoInventarioRepository movimientoRepository;

    @Mock
    private ProductoService productoService;

    private MovimientoInventarioService movimientoService;

    private Producto ron;

    /** Prepara un producto con 10 unidades y stock minimo de 6. */
    @BeforeEach
    void prepararDatos() {
        movimientoService = new MovimientoInventarioService(movimientoRepository, productoService);
        ron = new Producto();
        ron.setIdProducto(5);
        ron.setNombre("Ron Medellin 750 ml");
        ron.asignarInventario(new Inventario(10, 6));
    }

    @Test
    void entradaSumaUnidadesYGuardaMovimiento() {
        when(productoService.buscarProducto(5)).thenReturn(ron);
        when(movimientoRepository.save(any(MovimientoInventario.class))).thenAnswer(i -> i.getArgument(0));

        MovimientoInventario guardado = movimientoService.registrarMovimiento(5, formulario(TipoMovimiento.ENTRADA, 24));

        assertEquals(34, ron.getInventario().getCantidadDisponible());
        assertEquals(34, guardado.getCantidadResultante());
        assertEquals(TipoMovimiento.ENTRADA, guardado.getTipo());
    }

    @Test
    void salidaRestaUnidadesYActivaAlertaDeStockBajo() {
        when(productoService.buscarProducto(5)).thenReturn(ron);
        when(movimientoRepository.save(any(MovimientoInventario.class))).thenAnswer(i -> i.getArgument(0));

        movimientoService.registrarMovimiento(5, formulario(TipoMovimiento.SALIDA, 6));

        assertEquals(4, ron.getInventario().getCantidadDisponible());
        assertTrue(ron.tieneStockBajo());
    }

    @Test
    void salidaMayorALasExistenciasNoEstaPermitida() {
        when(productoService.buscarProducto(5)).thenReturn(ron);

        ReglaNegocioException error = assertThrows(ReglaNegocioException.class,
                () -> movimientoService.registrarMovimiento(5, formulario(TipoMovimiento.SALIDA, 11)));

        assertEquals("No hay existencias suficientes de Ron Medellin 750 ml: solo hay 10 unidades disponibles", error.getMessage());
        assertEquals(10, ron.getInventario().getCantidadDisponible());
        verify(movimientoRepository, never()).save(any(MovimientoInventario.class));
    }

    @Test
    void entradaQueSuperaLaExistenciaMaximaNoEstaPermitida() {
        when(productoService.buscarProducto(5)).thenReturn(ron);

        assertThrows(ReglaNegocioException.class,
                () -> movimientoService.registrarMovimiento(5, formulario(TipoMovimiento.ENTRADA, 99995)));
        verify(movimientoRepository, never()).save(any(MovimientoInventario.class));
    }

    @Test
    void formularioDeMovimientoValidaTipoCantidadYCaracteres() {
        Validator validador = Validation.buildDefaultValidatorFactory().getValidator();
        MovimientoFormulario formulario = new MovimientoFormulario();
        formulario.setCantidad(0);
        formulario.setObservacion("<script>");

        Set<String> campos = validador.validate(formulario).stream()
                .map(ConstraintViolation::getPropertyPath).map(Object::toString).collect(Collectors.toSet());

        assertEquals(Set.of("tipo", "cantidad", "observacion"), campos);
    }

    private MovimientoFormulario formulario(TipoMovimiento tipo, int cantidad) {
        MovimientoFormulario formulario = new MovimientoFormulario();
        formulario.setTipo(tipo);
        formulario.setCantidad(cantidad);
        formulario.setObservacion("Prueba");
        return formulario;
    }
}
