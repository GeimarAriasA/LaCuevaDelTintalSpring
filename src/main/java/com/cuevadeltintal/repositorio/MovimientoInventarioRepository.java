package com.cuevadeltintal.repositorio;

import com.cuevadeltintal.modelo.MovimientoInventario;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio Spring Data JPA para el historial de movimientos de inventario.
 */
public interface MovimientoInventarioRepository extends JpaRepository<MovimientoInventario, Integer> {

    /**
     * Lista los movimientos de un producto, del mas reciente al mas antiguo.
     *
     * @param idProducto codigo del producto
     * @return historial de movimientos
     */
    List<MovimientoInventario> findByProductoIdProductoOrderByIdMovimientoDesc(Integer idProducto);
}
