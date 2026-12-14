package com.cuevadeltintal.repositorio;

import com.cuevadeltintal.modelo.Rol;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a datos de la tabla {@code rol} y sus permisos. */
public interface RolRepository extends JpaRepository<Rol, Integer> {

    List<Rol> findAllByOrderByIdRolAsc();
}
