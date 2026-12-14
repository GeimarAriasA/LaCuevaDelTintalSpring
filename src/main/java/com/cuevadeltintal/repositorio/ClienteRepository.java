package com.cuevadeltintal.repositorio;

import com.cuevadeltintal.modelo.Cliente;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a datos de la tabla {@code cliente}. */
public interface ClienteRepository extends JpaRepository<Cliente, Integer> {

    List<Cliente> findAllByOrderByNombreAsc();

    /** Busca otro cliente con la misma identificacion (HU-013, criterio 3). */
    boolean existsByIdentificacionAndIdClienteNot(String identificacion, Integer idCliente);

    boolean existsByIdentificacion(String identificacion);
}
