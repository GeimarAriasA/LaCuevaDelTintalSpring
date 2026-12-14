package com.cuevadeltintal.controlador;

import com.cuevadeltintal.dto.LoginSolicitud;
import com.cuevadeltintal.dto.UsuarioSolicitud;
import com.cuevadeltintal.modelo.Permiso;
import com.cuevadeltintal.modelo.Usuario;
import com.cuevadeltintal.servicio.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * API REST de usuarios e inicio de sesion (ruta {@code /api/usuarios}, HU-017).
 *
 * <p>Las respuestas nunca incluyen la contrasena ni su hash.</p>
 */
@Tag(name = "Usuarios", description = "Administrar usuarios e iniciar sesion (HU-017)")
@RestController
@RequestMapping("/api/usuarios")
public class UsuarioRestController {

    private final UsuarioService usuarioService;

    public UsuarioRestController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @Operation(summary = "Listar usuarios", description = "Devuelve los usuarios con su rol y estado.")
    @GetMapping
    public List<UsuarioRespuesta> listar() {
        return usuarioService.listar().stream().map(UsuarioRespuesta::desdeEntidad).toList();
    }

    @Operation(summary = "Consultar un usuario", description = "404 si el codigo no existe.")
    @GetMapping("/{idUsuario}")
    public UsuarioRespuesta buscar(@PathVariable Integer idUsuario) {
        return UsuarioRespuesta.desdeEntidad(usuarioService.buscar(idUsuario));
    }

    @Operation(summary = "Crear un usuario",
            description = "Guarda la contrasena cifrada con BCrypt. 201 si se crea; 400 datos invalidos; "
                    + "404 rol inexistente; 409 correo repetido.")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioRespuesta crear(@Valid @RequestBody UsuarioSolicitud solicitud) {
        return UsuarioRespuesta.desdeEntidad(usuarioService.crear(solicitud));
    }

    @Operation(summary = "Actualizar un usuario",
            description = "Cambia nombre, correo y rol. La contrasena es opcional: si no se envia se conserva.")
    @PutMapping("/{idUsuario}")
    public UsuarioRespuesta actualizar(@PathVariable Integer idUsuario,
            @Valid @RequestBody UsuarioSolicitud solicitud) {
        return UsuarioRespuesta.desdeEntidad(usuarioService.actualizar(idUsuario, solicitud));
    }

    @Operation(summary = "Activar o desactivar un usuario",
            description = "Ej. PATCH /api/usuarios/2/estado?activo=false. Un usuario desactivado no puede iniciar sesion.")
    @PatchMapping("/{idUsuario}/estado")
    public UsuarioRespuesta cambiarEstado(@PathVariable Integer idUsuario, @RequestParam boolean activo) {
        return UsuarioRespuesta.desdeEntidad(usuarioService.cambiarEstado(idUsuario, activo));
    }

    @Operation(summary = "Iniciar sesion",
            description = "Valida correo y contrasena. 200 con el rol y los permisos del usuario para que el "
                    + "frontend muestre solo las opciones permitidas (HU-018); 401 si las credenciales son "
                    + "incorrectas o la cuenta esta desactivada.")
    @PostMapping("/login")
    public LoginRespuesta iniciarSesion(@Valid @RequestBody LoginSolicitud solicitud) {
        Usuario usuario = usuarioService.autenticar(solicitud);
        return new LoginRespuesta(true, "Autenticacion satisfactoria", UsuarioRespuesta.desdeEntidad(usuario));
    }

    /** Estructura JSON de un usuario (sin contrasena). */
    public record UsuarioRespuesta(Integer idUsuario, String nombre, String correo, Integer idRol,
            String rol, boolean activo, List<String> permisos) {

        static UsuarioRespuesta desdeEntidad(Usuario u) {
            return new UsuarioRespuesta(u.getIdUsuario(), u.getNombre(), u.getCorreo(),
                    u.getRol().getIdRol(), u.getRol().getNombre(), u.isEstado(),
                    u.getRol().getPermisos().stream().map(Permiso::getNombre).toList());
        }
    }

    /** Respuesta de un inicio de sesion correcto. */
    public record LoginRespuesta(boolean exito, String mensaje, UsuarioRespuesta usuario) {
    }
}
