package com.cuevadeltintal.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cuevadeltintal.excepcion.RecursoNoEncontradoException;
import com.cuevadeltintal.excepcion.ReglaNegocioException;
import com.cuevadeltintal.modelo.Categoria;
import com.cuevadeltintal.repositorio.CategoriaRepository;
import com.cuevadeltintal.repositorio.ProductoRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Pruebas del modulo de categorias.
 */
@ExtendWith(MockitoExtension.class)
class CategoriaServiceTest {

    @Mock
    private CategoriaRepository categoriaRepository;
    @Mock
    private ProductoRepository productoRepository;

    private CategoriaService categoriaService;

    @BeforeEach
    void prepararServicio() {
        categoriaService = new CategoriaService(categoriaRepository, productoRepository);
    }

    @Test
    void guardarQuitaEspaciosDelNombre() {
        when(categoriaRepository.existsByNombreIgnoreCase("Cervezas")).thenReturn(false);
        when(categoriaRepository.save(any(Categoria.class))).thenAnswer(i -> i.getArgument(0));

        Categoria guardada = categoriaService.guardarCategoria(new Categoria("  Cervezas ", "Nacionales"));

        assertEquals("Cervezas", guardada.getNombre());
    }

    @Test
    void noPermiteNombreRepetido() {
        when(categoriaRepository.existsByNombreIgnoreCase("Rones")).thenReturn(true);

        assertThrows(ReglaNegocioException.class,
                () -> categoriaService.guardarCategoria(new Categoria("Rones", null)));
        verify(categoriaRepository, never()).save(any());
    }

    @Test
    void noPermiteEliminarCategoriaConProductos() {
        when(categoriaRepository.findById(1)).thenReturn(Optional.of(new Categoria("Whisky", null)));
        when(productoRepository.countByCategoriaIdCategoria(1)).thenReturn(3L);

        assertThrows(ReglaNegocioException.class, () -> categoriaService.eliminarCategoria(1));
        verify(categoriaRepository, never()).delete(any());
    }

    @Test
    void buscarCategoriaInexistenteLanzaError() {
        when(categoriaRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> categoriaService.buscarCategoria(99));
    }
}
