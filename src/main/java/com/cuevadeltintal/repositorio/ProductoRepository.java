package com.cuevadeltintal.repositorio;

import com.cuevadeltintal.modelo.Producto;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repositorio de acceso a datos para {@link Producto}.
 *
 * <p>Las consultas JPQL usan {@code JOIN FETCH} para traer la categoria y el
 * inventario en una sola consulta y evitar el problema N+1.</p>
 */
public interface ProductoRepository extends JpaRepository<Producto, Integer> {

    /** Consulta base compartida por los metodos de listado. */
    String CONSULTA_BASE = "SELECT p FROM Producto p "
            + "JOIN FETCH p.categoria "
            + "LEFT JOIN FETCH p.inventario ";

    /**
     * Lista todos los productos con su categoria e inventario.
     *
     * @return productos ordenados por codigo
     */
    @Query(CONSULTA_BASE + "ORDER BY p.idProducto")
    List<Producto> listarConDetalle();

    /**
     * Busca productos cuyo nombre contenga el texto indicado.
     *
     * @param texto texto a buscar sin distinguir mayusculas
     * @return productos que coinciden ordenados por nombre
     */
    @Query(CONSULTA_BASE + "WHERE LOWER(p.nombre) LIKE LOWER(CONCAT('%', :texto, '%')) ORDER BY p.nombre")
    List<Producto> buscarPorNombre(@Param("texto") String texto);

    /**
     * Consulta un producto por su codigo incluyendo categoria e inventario.
     *
     * @param idProducto codigo del producto
     * @return producto encontrado o vacio
     */
    @Query(CONSULTA_BASE + "WHERE p.idProducto = :idProducto")
    Optional<Producto> buscarConDetalle(@Param("idProducto") Integer idProducto);

    /**
     * Cuenta los productos asociados a una categoria. Se usa para impedir
     * eliminar categorias que tienen productos.
     *
     * @param idCategoria codigo de la categoria
     * @return cantidad de productos de la categoria
     */
    long countByCategoriaIdCategoria(Integer idCategoria);
}
