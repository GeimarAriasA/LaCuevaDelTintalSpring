package com.cuevadeltintal.servicio;

import com.cuevadeltintal.dto.LoginSolicitud;
import com.cuevadeltintal.dto.UsuarioSolicitud;
import com.cuevadeltintal.excepcion.AutenticacionException;
import com.cuevadeltintal.excepcion.DatosInvalidosException;
import com.cuevadeltintal.excepcion.RecursoNoEncontradoException;
import com.cuevadeltintal.excepcion.ReglaNegocioException;
import com.cuevadeltintal.modelo.Usuario;
import com.cuevadeltintal.repositorio.UsuarioRepository;
import java.util.List;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Logica de negocio de los usuarios del sistema (HU-017).
 */
@Service
public class UsuarioService {

    /** Mismo mensaje para correo inexistente o contrasena incorrecta: no revela que cuentas existen. */
    static final String CREDENCIALES_INVALIDAS = "Error en la autenticacion: correo o contrasena incorrectos";

    private final UsuarioRepository usuarioRepository;
    private final RolService rolService;
    private final PasswordEncoder cifrador;

    public UsuarioService(UsuarioRepository usuarioRepository, RolService rolService, PasswordEncoder cifrador) {
        this.usuarioRepository = usuarioRepository;
        this.rolService = rolService;
        this.cifrador = cifrador;
    }

    /** @return usuarios ordenados por codigo */
    @Transactional(readOnly = true)
    public List<Usuario> listar() {
        return usuarioRepository.findAllByOrderByIdUsuarioAsc();
    }

    /**
     * @param idUsuario codigo del usuario
     * @return usuario encontrado
     * @throws RecursoNoEncontradoException si no existe
     */
    @Transactional(readOnly = true)
    public Usuario buscar(Integer idUsuario) {
        return usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el usuario con codigo " + idUsuario));
    }

    /**
     * Busca un usuario que pueda registrar operaciones (compras o ventas).
     *
     * @param idUsuario codigo del usuario
     * @return usuario activo
     * @throws ReglaNegocioException si la cuenta esta desactivada
     */
    @Transactional(readOnly = true)
    public Usuario buscarActivo(Integer idUsuario) {
        Usuario usuario = buscar(idUsuario);
        if (!usuario.isEstado()) {
            throw new ReglaNegocioException("El usuario " + usuario.getNombre() + " esta desactivado");
        }
        return usuario;
    }

    /**
     * Crea un usuario con su rol y la contrasena cifrada con BCrypt (HU-017, criterios 1 y 2).
     *
     * @param solicitud datos validados
     * @return usuario guardado
     */
    @Transactional
    public Usuario crear(UsuarioSolicitud solicitud) {
        if (solicitud.contrasena() == null || solicitud.contrasena().isBlank()) {
            throw new DatosInvalidosException("La contrasena es obligatoria");
        }
        String correo = normalizarCorreo(solicitud.correo());
        if (usuarioRepository.existsByCorreo(correo)) {
            throw new ReglaNegocioException("Ya existe un usuario con el correo " + correo);
        }
        Usuario usuario = new Usuario();
        usuario.setContrasena(cifrador.encode(solicitud.contrasena()));
        return usuarioRepository.save(copiarDatos(usuario, solicitud, correo));
    }

    /**
     * Actualiza nombre, correo y rol; si llega una contrasena nueva tambien la cambia (HU-017, criterio 3).
     *
     * @param idUsuario codigo del usuario
     * @param solicitud datos validados
     * @return usuario actualizado
     */
    @Transactional
    public Usuario actualizar(Integer idUsuario, UsuarioSolicitud solicitud) {
        Usuario usuario = buscar(idUsuario);
        String correo = normalizarCorreo(solicitud.correo());
        if (usuarioRepository.existsByCorreoAndIdUsuarioNot(correo, idUsuario)) {
            throw new ReglaNegocioException("Ya existe otro usuario con el correo " + correo);
        }
        if (solicitud.contrasena() != null && !solicitud.contrasena().isBlank()) {
            usuario.setContrasena(cifrador.encode(solicitud.contrasena()));
        }
        return usuarioRepository.save(copiarDatos(usuario, solicitud, correo));
    }

    /**
     * Activa o desactiva una cuenta (HU-017, criterio 3).
     *
     * @param idUsuario codigo del usuario
     * @param activo    nuevo estado
     * @return usuario actualizado
     */
    @Transactional
    public Usuario cambiarEstado(Integer idUsuario, boolean activo) {
        Usuario usuario = buscar(idUsuario);
        usuario.setEstado(activo);
        return usuarioRepository.save(usuario);
    }

    /**
     * Valida las credenciales de acceso (HU-017, criterio 4).
     *
     * @param solicitud correo y contrasena
     * @return usuario autenticado, con su rol y permisos
     * @throws AutenticacionException si las credenciales no son validas o la cuenta esta desactivada
     */
    @Transactional(readOnly = true)
    public Usuario autenticar(LoginSolicitud solicitud) {
        Usuario usuario = usuarioRepository.findByCorreo(normalizarCorreo(solicitud.correo()))
                .filter(encontrado -> cifrador.matches(solicitud.contrasena(), encontrado.getContrasena()))
                .orElseThrow(() -> new AutenticacionException(CREDENCIALES_INVALIDAS));
        if (!usuario.isEstado()) {
            throw new AutenticacionException("La cuenta esta desactivada. Comuniquese con el administrador");
        }
        return usuario;
    }

    private Usuario copiarDatos(Usuario usuario, UsuarioSolicitud solicitud, String correo) {
        usuario.setNombre(solicitud.nombre().trim());
        usuario.setCorreo(correo);
        usuario.setRol(rolService.buscar(solicitud.idRol()));
        return usuario;
    }

    private String normalizarCorreo(String correo) {
        return correo.trim().toLowerCase(Locale.ROOT);
    }
}
