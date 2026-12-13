package com.cuevadeltintal.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cuevadeltintal.dto.ProductoFormulario;
import com.cuevadeltintal.excepcion.RecursoNoEncontradoException;
import com.cuevadeltintal.excepcion.ReglaNegocioException;
import com.cuevadeltintal.modelo.Categoria;
import com.cuevadeltintal.modelo.Producto;
import com.cuevadeltintal.repositorio.CategoriaRepository;
import com.cuevadeltintal.repositorio.ProductoRepository;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Pruebas unitarias de las reglas de negocio de productos y categorias.
 *
 * <p>Los repositorios se simulan con Mockito, por lo que estas pruebas no
 * necesitan una base de datos.</p>
 */
@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private CategoriaRepository categoriaRepository;

    @InjectMocks
    private CategoriaService categoriaService;

    private ProductoService productoService;

    private Categoria cervezas;

    /** Prepara los servicios y una categoria de ejemplo antes de cada prueba. */
    @BeforeEach
    void prepararDatos() {
        productoService = new ProductoService(productoRepository, categoriaService);
        cervezas = new Categoria("Cervezas", "Cervezas nacionales");
        cervezas.setIdCategoria(1);
    }

    @Test
    void guardarProductoNuevoCreaInventarioConStockBajo() {
        when(categoriaRepository.findById(1)).thenReturn(Optional.of(cervezas));
        when(productoRepository.save(any(Producto.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        Producto guardado = productoService.guardarProducto(crearFormulario(5, 10));

        assertEquals("Club Colombia", guardado.getNombre());
        assertSame(cervezas, guardado.getCategoria());
        assertSame(guardado, guardado.getInventario().getProducto());
        assertTrue(guardado.tieneStockBajo());
        verify(productoRepository).save(guardado);
    }

    @Test
    void guardarProductoConCategoriaInexistenteLanzaExcepcion() {
        when(categoriaRepository.findById(1)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class,
                () -> productoService.guardarProducto(crearFormulario(5, 10)));
    }

    @Test
    void eliminarCategoriaConProductosNoEstaPermitido() {
        when(categoriaRepository.findById(1)).thenReturn(Optional.of(cervezas));
        when(productoRepository.countByCategoriaIdCategoria(1)).thenReturn(3L);

        assertThrows(ReglaNegocioException.class, () -> categoriaService.eliminarCategoria(1));
    }

    @Test
    void guardarCategoriaConNombreRepetidoNoEstaPermitido() {
        when(categoriaRepository.existsByNombreIgnoreCase("Cervezas")).thenReturn(true);

        assertThrows(ReglaNegocioException.class,
                () -> categoriaService.guardarCategoria(new Categoria(" Cervezas ", null)));
    }

    /** Crea un formulario de producto valido con las cantidades indicadas. */
    @Test
    void guardarProductoConNombreRepetidoNoEstaPermitido() {
        when(productoRepository.existsByNombreIgnoreCase(anyString())).thenReturn(true);

        ReglaNegocioException error = assertThrows(ReglaNegocioException.class,
                () -> productoService.guardarProducto(crearFormulario(5, 10)));

        assertEquals("Ya existe un producto con el nombre Club Colombia", error.getMessage());
        verify(productoRepository, never()).save(any(Producto.class));
    }

    private ProductoFormulario crearFormulario(int cantidad, int stockMinimo) {
        ProductoFormulario formulario = new ProductoFormulario();
        formulario.setIdCategoria(1);
        formulario.setNombre(" Club Colombia ");
        formulario.setPrecioVenta(new BigDecimal("5500"));
        formulario.setCantidadDisponible(cantidad);
        formulario.setStockMinimo(stockMinimo);
        return formulario;
    }
}
