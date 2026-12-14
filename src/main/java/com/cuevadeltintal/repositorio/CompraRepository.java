package com.cuevadeltintal.repositorio;

import com.cuevadeltintal.modelo.Compra;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.EntityGraph.EntityGraphType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Acceso a datos de las compras; siempre trae sus detalles en la misma consulta. */
public interface CompraRepository extends JpaRepository<Compra, Integer> {

    /**
     * Consulta las compras con filtros opcionales (HU-009): los parametros nulos no filtran.
     *
     * @param desde       fecha y hora inicial (incluida)
     * @param hasta       fecha y hora final (excluida)
     * @param idProveedor proveedor de la compra
     * @return compras de la mas reciente a la mas antigua
     */
    @EntityGraph(attributePaths = {"detalles", "proveedor", "usuario"}, type = EntityGraphType.LOAD)
    @Query("SELECT DISTINCT c FROM Compra c "
            + "WHERE (:desde IS NULL OR c.fechaCompra >= :desde) "
            + "AND (:hasta IS NULL OR c.fechaCompra < :hasta) "
            + "AND (:idProveedor IS NULL OR c.proveedor.idProveedor = :idProveedor) "
            + "ORDER BY c.idCompra DESC")
    List<Compra> buscar(@Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta,
            @Param("idProveedor") Integer idProveedor);

    @EntityGraph(attributePaths = {"detalles", "proveedor", "usuario"}, type = EntityGraphType.LOAD)
    Optional<Compra> findWithDetallesByIdCompra(Integer idCompra);

    boolean existsByProveedorIdProveedor(Integer idProveedor);
}
