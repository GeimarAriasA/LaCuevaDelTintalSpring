package com.cuevadeltintal.servicio;

import com.cuevadeltintal.excepcion.RecursoNoEncontradoException;
import com.cuevadeltintal.excepcion.ReglaNegocioException;
import com.cuevadeltintal.modelo.Categoria;
import com.cuevadeltintal.repositorio.CategoriaRepository;
import com.cuevadeltintal.repositorio.ProductoRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Servicio con la logica de negocio del modulo de categorias.
 *
 * <p>Los repositorios se reciben por inyeccion de dependencias en el constructor,
 * por lo que Spring crea y entrega las instancias automaticamente.</p>
 */
@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;

    /**
     * @param categoriaRepository repositorio de categorias
     * @param productoRepository  repositorio de productos, usado para validar eliminaciones
     */
    public CategoriaService(CategoriaRepository categoriaRepository, ProductoRepository productoRepository) {
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
    }

    /**
     * Consulta todas las categorias.
     *
     * @return categorias ordenadas por nombre
     */
    @Transactional(readOnly = true)
    public List<Categoria> listarCategorias() {
        return categoriaRepository.findAllByOrderByNombreAsc();
    }

    /**
     * Consulta una categoria por su codigo.
     *
     * @param idCategoria codigo de la categoria
     * @return categoria encontrada
     * @throws RecursoNoEncontradoException si no existe
     */
    @Transactional(readOnly = true)
    public Categoria buscarCategoria(Integer idCategoria) {
        return categoriaRepository.findById(idCategoria)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe la categoria con codigo " + idCategoria));
    }

    /**
     * Inserta o actualiza una categoria validando que el nombre no se repita.
     *
     * @param categoria categoria a guardar
     * @return categoria guardada con su codigo asignado
     */
    @Transactional
    public Categoria guardarCategoria(Categoria categoria) {
        String nombre = categoria.getNombre().trim();
        boolean nombreRepetido = categoria.getIdCategoria() == null
                ? categoriaRepository.existsByNombreIgnoreCase(nombre)
                : categoriaRepository.existsByNombreIgnoreCaseAndIdCategoriaNot(nombre, categoria.getIdCategoria());
        if (nombreRepetido) {
            throw new ReglaNegocioException("Ya existe una categoria con el nombre " + nombre);
        }
        categoria.setNombre(nombre);
        return categoriaRepository.save(categoria);
    }

    /**
     * Elimina una categoria siempre que no tenga productos asociados.
     *
     * @param idCategoria codigo de la categoria
     */
    @Transactional
    public void eliminarCategoria(Integer idCategoria) {
        Categoria categoria = buscarCategoria(idCategoria);
        if (productoRepository.countByCategoriaIdCategoria(idCategoria) > 0) {
            throw new ReglaNegocioException(
                    "No se puede eliminar " + categoria.getNombre() + ": tiene productos asociados");
        }
        categoriaRepository.delete(categoria);
    }
}
