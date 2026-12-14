package com.cuevadeltintal.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.cuevadeltintal.dto.ClienteSolicitud;
import com.cuevadeltintal.dto.LoginSolicitud;
import com.cuevadeltintal.dto.UsuarioSolicitud;
import com.cuevadeltintal.excepcion.AutenticacionException;
import com.cuevadeltintal.excepcion.ReglaNegocioException;
import com.cuevadeltintal.modelo.Rol;
import com.cuevadeltintal.modelo.Usuario;
import com.cuevadeltintal.repositorio.ClienteRepository;
import com.cuevadeltintal.repositorio.UsuarioRepository;
import com.cuevadeltintal.repositorio.VentaRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * Pruebas de usuarios e inicio de sesion (HU-017) y de clientes duplicados (HU-013).
 */
@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private RolService rolService;
    @Mock
    private ClienteRepository clienteRepository;
    @Mock
    private VentaRepository ventaRepository;

    private final BCryptPasswordEncoder cifrador = new BCryptPasswordEncoder();
    private UsuarioService usuarioService;

    @BeforeEach
    void prepararServicio() {
        usuarioService = new UsuarioService(usuarioRepository, rolService, cifrador);
    }

    @Test
    void crearUsuarioGuardaContrasenaCifradaYCorreoEnMinusculas() {
        when(rolService.buscar(2)).thenReturn(new Rol());
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(i -> i.getArgument(0));

        Usuario usuario = usuarioService.crear(new UsuarioSolicitud("Laura Gomez", "Laura@Cueva.com", "Cajera2026", 2));

        assertEquals("laura@cueva.com", usuario.getCorreo());
        assertNotEquals("Cajera2026", usuario.getContrasena());
        assertTrue(cifrador.matches("Cajera2026", usuario.getContrasena()));
    }

    @Test
    void loginCorrectoDevuelveElUsuario() {
        Usuario guardado = usuarioConClave("Cajera2026", true);
        when(usuarioRepository.findByCorreo("laura@cueva.com")).thenReturn(Optional.of(guardado));

        assertEquals(guardado, usuarioService.autenticar(new LoginSolicitud("laura@cueva.com", "Cajera2026")));
    }

    @Test
    void loginConContrasenaIncorrectaFalla() {
        when(usuarioRepository.findByCorreo("laura@cueva.com")).thenReturn(Optional.of(usuarioConClave("Cajera2026", true)));

        AutenticacionException error = assertThrows(AutenticacionException.class,
                () -> usuarioService.autenticar(new LoginSolicitud("laura@cueva.com", "Otra2026")));
        assertEquals(UsuarioService.CREDENCIALES_INVALIDAS, error.getMessage());
    }

    @Test
    void usuarioDesactivadoNoPuedeIniciarSesion() {
        when(usuarioRepository.findByCorreo("laura@cueva.com")).thenReturn(Optional.of(usuarioConClave("Cajera2026", false)));

        assertThrows(AutenticacionException.class,
                () -> usuarioService.autenticar(new LoginSolicitud("laura@cueva.com", "Cajera2026")));
    }

    @Test
    void clienteConIdentificacionRepetidaSeRechaza() {
        ClienteService clienteService = new ClienteService(clienteRepository, ventaRepository);
        when(clienteRepository.existsByIdentificacion("1012345678")).thenReturn(true);

        assertThrows(ReglaNegocioException.class, () -> clienteService.crear(
                new ClienteSolicitud("Carlos Ruiz", "1012345678", null, null)));
    }

    private Usuario usuarioConClave(String clave, boolean activo) {
        Usuario usuario = new Usuario();
        usuario.setCorreo("laura@cueva.com");
        usuario.setContrasena(cifrador.encode(clave));
        usuario.setEstado(activo);
        return usuario;
    }
}
