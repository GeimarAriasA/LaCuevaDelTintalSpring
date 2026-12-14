package com.cuevadeltintal.controlador;

import com.cuevadeltintal.dto.ProveedorSolicitud;
import com.cuevadeltintal.modelo.Proveedor;
import com.cuevadeltintal.servicio.ProveedorService;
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
 * API REST de proveedores (ruta {@code /api/proveedores}, HU-014).
 */
@Tag(name = "Proveedores", description = "Registrar, consultar, actualizar y eliminar proveedores (HU-014)")
@RestController
@RequestMapping("/api/proveedores")
public class ProveedorRestController {

    private final ProveedorService proveedorService;

    public ProveedorRestController(ProveedorService proveedorService) {
        this.proveedorService = proveedorService;
    }

    @Operation(summary = "Listar proveedores", description = "Devuelve todos los proveedores ordenados por nombre.")
    @GetMapping
    public List<ProveedorRespuesta> listar() {
        return proveedorService.listar().stream().map(ProveedorRespuesta::desdeEntidad).toList();
    }

    @Operation(summary = "Consultar un proveedor", description = "404 si el codigo no existe.")
    @GetMapping("/{idProveedor}")
    public ProveedorRespuesta buscar(@PathVariable Integer idProveedor) {
        return ProveedorRespuesta.desdeEntidad(proveedorService.buscar(idProveedor));
    }

    @Operation(summary = "Registrar un proveedor",
            description = "201 si se guarda; 400 si los datos son invalidos; 409 si la identificacion ya existe.")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProveedorRespuesta crear(@Valid @RequestBody ProveedorSolicitud solicitud) {
        return ProveedorRespuesta.desdeEntidad(proveedorService.crear(solicitud));
    }

    @Operation(summary = "Actualizar un proveedor",
            description = "Modifica los datos del proveedor; sus compras anteriores se conservan.")
    @PutMapping("/{idProveedor}")
    public ProveedorRespuesta actualizar(@PathVariable Integer idProveedor,
            @Valid @RequestBody ProveedorSolicitud solicitud) {
        return ProveedorRespuesta.desdeEntidad(proveedorService.actualizar(idProveedor, solicitud));
    }

    @Operation(summary = "Eliminar un proveedor",
            description = "204 si se elimina; 409 si tiene compras registradas (se conserva el historial).")
    @DeleteMapping("/{idProveedor}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Integer idProveedor) {
        proveedorService.eliminar(idProveedor);
    }

    /** Estructura JSON de un proveedor. */
    public record ProveedorRespuesta(Integer idProveedor, String nombre, String identificacion,
            String telefono, String correo, String direccion) {

        static ProveedorRespuesta desdeEntidad(Proveedor p) {
            return new ProveedorRespuesta(p.getIdProveedor(), p.getNombre(), p.getIdentificacion(),
                    p.getTelefono(), p.getCorreo(), p.getDireccion());
        }
    }
}
