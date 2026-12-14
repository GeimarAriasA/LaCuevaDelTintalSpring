package com.cuevadeltintal.controlador;

import com.cuevadeltintal.dto.VentaSolicitud;
import com.cuevadeltintal.modelo.DetalleVenta;
import com.cuevadeltintal.modelo.Venta;
import com.cuevadeltintal.servicio.VentaService;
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
 * API REST de ventas (ruta {@code /api/ventas}, HU-010 a HU-012).
 */
@Tag(name = "Ventas", description = "Registrar ventas, consultarlas y ver su detalle (HU-010, HU-011, HU-012)")
@RestController
@RequestMapping("/api/ventas")
public class VentaRestController {

    private final VentaService ventaService;

    public VentaRestController(VentaService ventaService) {
        this.ventaService = ventaService;
    }

    @Operation(summary = "Registrar una venta",
            description = "Valida existencias y productos activos, calcula subtotales y total, guarda la venta "
                    + "y descuenta el inventario. 201 si se guarda; 400 datos invalidos; 404 producto, cliente "
                    + "o usuario inexistente; 409 sin existencias suficientes o producto inactivo.")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VentaRespuesta registrar(@Valid @RequestBody VentaSolicitud solicitud) {
        return VentaRespuesta.desdeEntidad(ventaService.registrar(solicitud));
    }

    @Operation(summary = "Consultar ventas", description = "Filtro opcional por rango de fechas (AAAA-MM-DD).")
    @GetMapping
    public List<VentaRespuesta> listar(
            @Parameter(description = "Fecha inicial, ej. 2026-12-01")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @Parameter(description = "Fecha final incluida, ej. 2026-12-31")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return ventaService.listar(desde, hasta).stream().map(VentaRespuesta::desdeEntidad).toList();
    }

    @Operation(summary = "Consultar detalle de una venta",
            description = "Productos, cantidades, precios y total de la venta. 404 si no existe.")
    @GetMapping("/{idVenta}")
    public VentaRespuesta buscar(@PathVariable Integer idVenta) {
        return VentaRespuesta.desdeEntidad(ventaService.buscar(idVenta));
    }

    /** Estructura JSON de un producto vendido. */
    public record DetalleRespuesta(Integer idProducto, String producto, int cantidad,
            BigDecimal precioUnitario, BigDecimal subtotal) {

        static DetalleRespuesta desdeEntidad(DetalleVenta d) {
            return new DetalleRespuesta(d.getProducto().getIdProducto(), d.getProducto().getNombre(),
                    d.getCantidad(), d.getPrecioUnitario(), d.getSubtotal());
        }
    }

    /** Estructura JSON de una venta. */
    public record VentaRespuesta(Integer idVenta, LocalDateTime fecha, Integer idCliente, String cliente,
            String vendedor, BigDecimal total, List<DetalleRespuesta> productos) {

        static VentaRespuesta desdeEntidad(Venta v) {
            return new VentaRespuesta(v.getIdVenta(), v.getFechaVenta(),
                    v.getCliente() == null ? null : v.getCliente().getIdCliente(),
                    v.getCliente() == null ? "Cliente general" : v.getCliente().getNombre(),
                    v.getUsuario().getNombre(), v.getTotal(),
                    v.getDetalles().stream().map(DetalleRespuesta::desdeEntidad).toList());
        }
    }
}
