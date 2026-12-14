package com.cuevadeltintal.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cuevadeltintal.excepcion.RecursoNoEncontradoException;
import com.cuevadeltintal.modelo.Permiso;
import com.cuevadeltintal.modelo.Rol;
import com.cuevadeltintal.repositorio.PermisoRepository;
import com.cuevadeltintal.repositorio.RolRepository;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Pruebas de la asignacion de permisos por rol (HU-018).
 */
@ExtendWith(MockitoExtension.class)
class RolServiceTest {

    @Mock
    private RolRepository rolRepository;
    @Mock
    private PermisoRepository permisoRepository;

    private RolService rolService;

    @BeforeEach
    void prepararServicio() {
        rolService = new RolService(rolRepository, permisoRepository);
    }

    private static Permiso permiso(int id, String nombre) {
        Permiso permiso = new Permiso();
        permiso.setIdPermiso(id);
        permiso.setNombre(nombre);
        return permiso;
    }

    @Test
    void asignarPermisosReemplazaLosAnteriores() {
        Rol mesero = new Rol();
        mesero.setPermisos(Set.of(permiso(8, "USUARIOS")));
        when(rolRepository.findById(3)).thenReturn(Optional.of(mesero));
        when(permisoRepository.findById(4)).thenReturn(Optional.of(permiso(4, "VENTAS")));
        when(permisoRepository.findById(5)).thenReturn(Optional.of(permiso(5, "CLIENTES")));
        when(rolRepository.save(any(Rol.class))).thenAnswer(i -> i.getArgument(0));

        Rol actualizado = rolService.asignarPermisos(3, List.of(4, 5));

        assertEquals(List.of("VENTAS", "CLIENTES"),
                actualizado.getPermisos().stream().map(Permiso::getNombre).toList());
    }

    @Test
    void permisoInexistenteNoModificaElRol() {
        when(rolRepository.findById(3)).thenReturn(Optional.of(new Rol()));
        when(permisoRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> rolService.asignarPermisos(3, List.of(99)));
        verify(rolRepository, never()).save(any());
    }
}
