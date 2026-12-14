package com.cuevadeltintal.repositorio;

import com.cuevadeltintal.modelo.Venta;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.EntityGraph.EntityGraphType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Acceso a datos de las ventas; siempre trae sus detalles en la misma consulta. */
public interface VentaRepository extends JpaRepository<Venta, Integer> {

    /**
     * Consulta las ventas en un rango de fechas opcional (HU-011 y HU-015).
     *
     * @param desde fecha y hora inicial (incluida)
     * @param hasta fecha y hora final (excluida)
     * @return ventas de la mas reciente a la mas antigua
     */
    @EntityGraph(attributePaths = {"detalles", "cliente", "usuario"}, type = EntityGraphType.LOAD)
    @Query("SELECT DISTINCT v FROM Venta v "
            + "WHERE (:desde IS NULL OR v.fechaVenta >= :desde) "
            + "AND (:hasta IS NULL OR v.fechaVenta < :hasta) "
            + "ORDER BY v.idVenta DESC")
    List<Venta> buscar(@Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta);

    @EntityGraph(attributePaths = {"detalles", "cliente", "usuario"}, type = EntityGraphType.LOAD)
    Optional<Venta> findWithDetallesByIdVenta(Integer idVenta);

    boolean existsByClienteIdCliente(Integer idCliente);
}
