package com.cuevadeltintal.controlador;

import com.cuevadeltintal.dto.PermisosSolicitud;
import com.cuevadeltintal.modelo.Permiso;
import com.cuevadeltintal.modelo.Rol;
import com.cuevadeltintal.servicio.RolService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * API REST de roles y permisos (rutas {@code /api/roles} y {@code /api/permisos}, HU-018).
 */
@Tag(name = "Roles y permisos", description = "Consultar roles y asignarles permisos (HU-018)")
@RestController
@RequestMapping("/api")
public class RolRestController {

    private final RolService rolService;

    public RolRestController(RolService rolService) {
        this.rolService = rolService;
    }

    @Operation(summary = "Listar roles", description = "Roles del sistema con los permisos que tiene cada uno.")
    @GetMapping("/roles")
    public List<RolRespuesta> listarRoles() {
        return rolService.listarRoles().stream().map(RolRespuesta::desdeEntidad).toList();
    }

    @Operation(summary = "Listar permisos", description = "Permisos disponibles (uno por modulo del sistema).")
    @GetMapping("/permisos")
    public List<PermisoRespuesta> listarPermisos() {
        return rolService.listarPermisos().stream().map(PermisoRespuesta::desdeEntidad).toList();
    }

    @Operation(summary = "Asignar permisos a un rol",
            description = "Reemplaza los permisos del rol. Cuerpo: {\"permisos\": [2, 4, 5]}. 404 si el rol o un permiso no existe.")
    @PutMapping("/roles/{idRol}/permisos")
    public RolRespuesta asignarPermisos(@PathVariable Integer idRol, @Valid @RequestBody PermisosSolicitud solicitud) {
        return RolRespuesta.desdeEntidad(rolService.asignarPermisos(idRol, solicitud.permisos()));
    }

    /** Estructura JSON de un permiso. */
    public record PermisoRespuesta(Integer idPermiso, String nombre, String descripcion) {

        static PermisoRespuesta desdeEntidad(Permiso p) {
            return new PermisoRespuesta(p.getIdPermiso(), p.getNombre(), p.getDescripcion());
        }
    }

    /** Estructura JSON de un rol con sus permisos. */
    public record RolRespuesta(Integer idRol, String nombre, String descripcion, List<PermisoRespuesta> permisos) {

        static RolRespuesta desdeEntidad(Rol r) {
            return new RolRespuesta(r.getIdRol(), r.getNombre(), r.getDescripcion(),
                    r.getPermisos().stream().map(PermisoRespuesta::desdeEntidad).toList());
        }
    }
}
