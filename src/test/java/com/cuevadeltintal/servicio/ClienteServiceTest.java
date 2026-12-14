package com.cuevadeltintal.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cuevadeltintal.dto.ClienteSolicitud;
import com.cuevadeltintal.excepcion.RecursoNoEncontradoException;
import com.cuevadeltintal.excepcion.ReglaNegocioException;
import com.cuevadeltintal.modelo.Cliente;
import com.cuevadeltintal.repositorio.ClienteRepository;
import com.cuevadeltintal.repositorio.VentaRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Pruebas del modulo de clientes (HU-013).
 */
@ExtendWith(MockitoExtension.class)
class ClienteServiceTest {

    @Mock
    private ClienteRepository clienteRepository;
    @Mock
    private VentaRepository ventaRepository;

    private ClienteService clienteService;

    @BeforeEach
    void prepararServicio() {
        clienteService = new ClienteService(clienteRepository, ventaRepository);
    }

    @Test
    void crearClienteLimpiaLosDatosYLoGuarda() {
        when(clienteRepository.save(any(Cliente.class))).thenAnswer(i -> i.getArgument(0));

        Cliente cliente = clienteService.crear(new ClienteSolicitud("  Carlos Ruiz ", "1040404040", " ", "carlos@correo.com"));

        assertEquals("Carlos Ruiz", cliente.getNombre());
        assertEquals("1040404040", cliente.getIdentificacion());
        assertEquals(null, cliente.getTelefono());
    }

    @Test
    void noPermiteIdentificacionRepetida() {
        when(clienteRepository.existsByIdentificacion("1040404040")).thenReturn(true);

        assertThrows(ReglaNegocioException.class,
                () -> clienteService.crear(new ClienteSolicitud("Carlos Ruiz", "1040404040", null, null)));
        verify(clienteRepository, never()).save(any());
    }

    @Test
    void noEliminaClienteConVentas() {
        when(clienteRepository.findById(3)).thenReturn(Optional.of(new Cliente()));
        when(ventaRepository.existsByClienteIdCliente(3)).thenReturn(true);

        assertThrows(ReglaNegocioException.class, () -> clienteService.eliminar(3));
        verify(clienteRepository, never()).delete(any());
    }

    @Test
    void buscarClienteInexistenteLanzaError() {
        when(clienteRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> clienteService.buscar(99));
    }
}
