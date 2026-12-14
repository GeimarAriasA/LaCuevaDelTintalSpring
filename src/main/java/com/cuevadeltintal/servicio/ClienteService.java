package com.cuevadeltintal.servicio;

import com.cuevadeltintal.dto.ClienteSolicitud;
import com.cuevadeltintal.excepcion.RecursoNoEncontradoException;
import com.cuevadeltintal.excepcion.ReglaNegocioException;
import com.cuevadeltintal.modelo.Cliente;
import com.cuevadeltintal.repositorio.ClienteRepository;
import com.cuevadeltintal.repositorio.VentaRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Logica de negocio de los clientes (HU-013).
 */
@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final VentaRepository ventaRepository;

    public ClienteService(ClienteRepository clienteRepository, VentaRepository ventaRepository) {
        this.clienteRepository = clienteRepository;
        this.ventaRepository = ventaRepository;
    }

    /** @return clientes ordenados por nombre */
    @Transactional(readOnly = true)
    public List<Cliente> listar() {
        return clienteRepository.findAllByOrderByNombreAsc();
    }

    /**
     * @param idCliente codigo del cliente
     * @return cliente encontrado
     * @throws RecursoNoEncontradoException si no existe
     */
    @Transactional(readOnly = true)
    public Cliente buscar(Integer idCliente) {
        return clienteRepository.findById(idCliente)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el cliente con codigo " + idCliente));
    }

    /**
     * Registra un cliente nuevo.
     *
     * @param solicitud datos validados
     * @return cliente guardado
     * @throws ReglaNegocioException si la identificacion ya existe (HU-013, criterio 3)
     */
    @Transactional
    public Cliente crear(ClienteSolicitud solicitud) {
        if (clienteRepository.existsByIdentificacion(solicitud.identificacion())) {
            throw new ReglaNegocioException("Ya existe un cliente con la identificacion " + solicitud.identificacion());
        }
        return clienteRepository.save(copiarDatos(new Cliente(), solicitud));
    }

    /**
     * Actualiza los datos de un cliente.
     *
     * @param idCliente codigo del cliente
     * @param solicitud datos validados
     * @return cliente actualizado
     */
    @Transactional
    public Cliente actualizar(Integer idCliente, ClienteSolicitud solicitud) {
        Cliente cliente = buscar(idCliente);
        if (clienteRepository.existsByIdentificacionAndIdClienteNot(solicitud.identificacion(), idCliente)) {
            throw new ReglaNegocioException("Ya existe otro cliente con la identificacion " + solicitud.identificacion());
        }
        return clienteRepository.save(copiarDatos(cliente, solicitud));
    }

    /**
     * Elimina un cliente que no tenga ventas asociadas.
     *
     * @param idCliente codigo del cliente
     * @throws ReglaNegocioException si el cliente tiene ventas
     */
    @Transactional
    public void eliminar(Integer idCliente) {
        Cliente cliente = buscar(idCliente);
        if (ventaRepository.existsByClienteIdCliente(idCliente)) {
            throw new ReglaNegocioException("No se puede eliminar el cliente porque tiene ventas registradas");
        }
        clienteRepository.delete(cliente);
    }

    private Cliente copiarDatos(Cliente cliente, ClienteSolicitud solicitud) {
        cliente.setNombre(solicitud.nombre().trim());
        cliente.setIdentificacion(solicitud.identificacion());
        cliente.setTelefono(Textos.limpiar(solicitud.telefono()));
        cliente.setCorreo(Textos.limpiar(solicitud.correo()));
        return cliente;
    }
}
