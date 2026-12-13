package com.cuevadeltintal.repositorio;

import com.cuevadeltintal.modelo.Categoria;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio de acceso a datos para {@link Categoria}.
 *
 * <p>Spring Data JPA genera automaticamente la implementacion de los metodos CRUD
 * (save, findById, findAll, deleteById) y de las consultas derivadas del nombre
 * del metodo. Reemplaza al CategoriaDAOImpl escrito con JDBC en la evidencia AA2.</p>
 */
public interface CategoriaRepository extends JpaRepository<Categoria, Integer> {

    /**
     * Lista todas las categorias ordenadas alfabeticamente.
     *
     * @return categorias ordenadas por nombre
     */
    List<Categoria> findAllByOrderByNombreAsc();

    /**
     * Verifica si ya existe una categoria con el nombre indicado.
     *
     * @param nombre nombre a buscar sin distinguir mayusculas
     * @return {@code true} si el nombre ya esta registrado
     */
    boolean existsByNombreIgnoreCase(String nombre);

    /**
     * Verifica si otra categoria (distinta a la indicada) usa el mismo nombre.
     *
     * @param nombre      nombre a buscar
     * @param idCategoria identificador de la categoria que se esta editando
     * @return {@code true} si el nombre esta en uso por otra categoria
     */
    boolean existsByNombreIgnoreCaseAndIdCategoriaNot(String nombre, Integer idCategoria);
}
