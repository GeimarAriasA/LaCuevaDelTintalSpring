package com.cuevadeltintal.controlador;

import com.cuevadeltintal.dto.ClienteSolicitud;
import com.cuevadeltintal.modelo.Cliente;
import com.cuevadeltintal.servicio.ClienteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * API REST de clientes (ruta {@code /api/clientes}, HU-013).
 */
@Tag(name = "Clientes", description = "Registrar, consultar, actualizar y eliminar clientes (HU-013)")
@RestController
@RequestMapping("/api/clientes")
public class ClienteRestController {

    private final ClienteService clienteService;

    public ClienteRestController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @Operation(summary = "Listar clientes", description = "Devuelve todos los clientes ordenados por nombre.")
    @GetMapping
    public List<ClienteRespuesta> listar() {
        return clienteService.listar().stream().map(ClienteRespuesta::desdeEntidad).toList();
    }

    @Operation(summary = "Consultar un cliente", description = "404 si el codigo no existe.")
    @GetMapping("/{idCliente}")
    public ClienteRespuesta buscar(@PathVariable Integer idCliente) {
        return ClienteRespuesta.desdeEntidad(clienteService.buscar(idCliente));
    }

    @Operation(summary = "Registrar un cliente",
            description = "201 si se guarda; 400 si faltan datos obligatorios; 409 si la identificacion ya existe.")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClienteRespuesta crear(@Valid @RequestBody ClienteSolicitud solicitud) {
        return ClienteRespuesta.desdeEntidad(clienteService.crear(solicitud));
    }

    @Operation(summary = "Actualizar un cliente", description = "409 si la identificacion pertenece a otro cliente.")
    @PutMapping("/{idCliente}")
    public ClienteRespuesta actualizar(@PathVariable Integer idCliente,
            @Valid @RequestBody ClienteSolicitud solicitud) {
        return ClienteRespuesta.desdeEntidad(clienteService.actualizar(idCliente, solicitud));
    }

    @Operation(summary = "Eliminar un cliente", description = "204 si se elimina; 409 si tiene ventas registradas.")
    @DeleteMapping("/{idCliente}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Integer idCliente) {
        clienteService.eliminar(idCliente);
    }

    /** Estructura JSON de un cliente. */
    public record ClienteRespuesta(Integer idCliente, String nombre, String identificacion,
            String telefono, String correo) {

        static ClienteRespuesta desdeEntidad(Cliente c) {
            return new ClienteRespuesta(c.getIdCliente(), c.getNombre(), c.getIdentificacion(),
                    c.getTelefono(), c.getCorreo());
        }
    }
}
