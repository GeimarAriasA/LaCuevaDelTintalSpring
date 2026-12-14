package com.cuevadeltintal.controlador;

import com.cuevadeltintal.dto.CompraSolicitud;
import com.cuevadeltintal.modelo.Compra;
import com.cuevadeltintal.modelo.DetalleCompra;
import com.cuevadeltintal.servicio.CompraService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * API REST de compras a proveedores (ruta {@code /api/compras}, HU-008 y HU-009).
 */
@Tag(name = "Compras", description = "Registrar compras y consultar su historial (HU-008, HU-009)")
@RestController
@RequestMapping("/api/compras")
public class CompraRestController {

    private final CompraService compraService;

    public CompraRestController(CompraService compraService) {
        this.compraService = compraService;
    }

    @Operation(summary = "Registrar una compra",
            description = "Guarda la compra con sus productos, calcula el total y suma las unidades al inventario. "
                    + "201 si se guarda; 400 datos invalidos; 404 proveedor, usuario o producto inexistente.")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CompraRespuesta registrar(@Valid @RequestBody CompraSolicitud solicitud) {
        return CompraRespuesta.desdeEntidad(compraService.registrar(solicitud));
    }

    @Operation(summary = "Consultar historial de compras",
            description = "Filtros opcionales por fecha (AAAA-MM-DD) y proveedor.")
    @GetMapping
    public List<CompraRespuesta> listar(
            @Parameter(description = "Fecha inicial, ej. 2026-12-01")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @Parameter(description = "Fecha final incluida, ej. 2026-12-31")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @Parameter(description = "Codigo del proveedor")
            @RequestParam(required = false) Integer idProveedor) {
        return compraService.listar(desde, hasta, idProveedor).stream().map(CompraRespuesta::desdeEntidad).toList();
    }

    @Operation(summary = "Consultar una compra", description = "Devuelve la compra con sus productos. 404 si no existe.")
    @GetMapping("/{idCompra}")
    public CompraRespuesta buscar(@PathVariable Integer idCompra) {
        return CompraRespuesta.desdeEntidad(compraService.buscar(idCompra));
    }

    /** Estructura JSON de un producto comprado. */
    public record DetalleRespuesta(Integer idProducto, String producto, int cantidad,
            BigDecimal precioUnitario, BigDecimal subtotal) {

        static DetalleRespuesta desdeEntidad(DetalleCompra d) {
            return new DetalleRespuesta(d.getProducto().getIdProducto(), d.getProducto().getNombre(),
                    d.getCantidad(), d.getPrecioUnitario(), d.getSubtotal());
        }
    }

    /** Estructura JSON de una compra. */
    public record CompraRespuesta(Integer idCompra, LocalDateTime fecha, Integer idProveedor, String proveedor,
            String registradaPor, BigDecimal total, List<DetalleRespuesta> productos) {

        static CompraRespuesta desdeEntidad(Compra c) {
            return new CompraRespuesta(c.getIdCompra(), c.getFechaCompra(), c.getProveedor().getIdProveedor(),
                    c.getProveedor().getNombre(), c.getUsuario().getNombre(), c.getTotal(),
                    c.getDetalles().stream().map(DetalleRespuesta::desdeEntidad).toList());
        }
    }
}
