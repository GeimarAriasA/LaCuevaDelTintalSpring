package com.cuevadeltintal.repositorio;

import com.cuevadeltintal.modelo.Permiso;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a datos de la tabla {@code permiso}. */
public interface PermisoRepository extends JpaRepository<Permiso, Integer> {

    List<Permiso> findAllByOrderByIdPermisoAsc();
}
