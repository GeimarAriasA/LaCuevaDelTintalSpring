package com.cuevadeltintal.servicio;

import com.cuevadeltintal.excepcion.RecursoNoEncontradoException;
import com.cuevadeltintal.modelo.Permiso;
import com.cuevadeltintal.modelo.Rol;
import com.cuevadeltintal.repositorio.PermisoRepository;
import com.cuevadeltintal.repositorio.RolRepository;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Logica de negocio de los roles y sus permisos (HU-018).
 */
@Service
public class RolService {

    private final RolRepository rolRepository;
    private final PermisoRepository permisoRepository;

    public RolService(RolRepository rolRepository, PermisoRepository permisoRepository) {
        this.rolRepository = rolRepository;
        this.permisoRepository = permisoRepository;
    }

    /** @return roles con sus permisos */
    @Transactional(readOnly = true)
    public List<Rol> listarRoles() {
        return rolRepository.findAllByOrderByIdRolAsc();
    }

    /** @return permisos disponibles en el sistema */
    @Transactional(readOnly = true)
    public List<Permiso> listarPermisos() {
        return permisoRepository.findAllByOrderByIdPermisoAsc();
    }

    /**
     * @param idRol codigo del rol
     * @return rol encontrado
     * @throws RecursoNoEncontradoException si no existe
     */
    @Transactional(readOnly = true)
    public Rol buscar(Integer idRol) {
        return rolRepository.findById(idRol)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el rol con codigo " + idRol));
    }

    /**
     * Reemplaza los permisos de un rol (HU-018, criterio 1).
     *
     * @param idRol      codigo del rol
     * @param idPermisos codigos de los permisos que tendra el rol
     * @return rol actualizado
     * @throws RecursoNoEncontradoException si algun permiso no existe
     */
    @Transactional
    public Rol asignarPermisos(Integer idRol, List<Integer> idPermisos) {
        Rol rol = buscar(idRol);
        Set<Permiso> permisos = new LinkedHashSet<>();
        for (Integer idPermiso : idPermisos) {
            permisos.add(permisoRepository.findById(idPermiso)
                    .orElseThrow(() -> new RecursoNoEncontradoException("No existe el permiso con codigo " + idPermiso)));
        }
        rol.setPermisos(permisos);
        return rolRepository.save(rol);
    }
}
