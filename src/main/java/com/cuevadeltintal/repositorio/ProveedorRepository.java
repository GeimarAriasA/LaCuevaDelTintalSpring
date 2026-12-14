package com.cuevadeltintal.repositorio;

import com.cuevadeltintal.modelo.Proveedor;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a datos de la tabla {@code proveedor}. */
public interface ProveedorRepository extends JpaRepository<Proveedor, Integer> {

    List<Proveedor> findAllByOrderByNombreAsc();

    /** Busca otro proveedor con la misma identificacion (para evitar duplicados). */
    boolean existsByIdentificacionAndIdProveedorNot(String identificacion, Integer idProveedor);

    boolean existsByIdentificacion(String identificacion);
}
