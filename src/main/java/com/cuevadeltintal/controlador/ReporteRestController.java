package com.cuevadeltintal.controlador;

import com.cuevadeltintal.servicio.ReporteService;
import com.cuevadeltintal.servicio.ReporteService.ExistenciaProducto;
import com.cuevadeltintal.servicio.ReporteService.ReporteInventario;
import com.cuevadeltintal.servicio.ReporteService.ReporteVentas;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * API REST de inventario y reportes (rutas {@code /api/inventario} y {@code /api/reportes},
 * HU-005, HU-007, HU-015 y HU-016).
 */
@Tag(name = "Inventario y reportes", description = "Consultar inventario, alertas y reportes (HU-005, HU-007, HU-015, HU-016)")
@RestController
@RequestMapping("/api")
public class ReporteRestController {

    private final ReporteService reporteService;

    public ReporteRestController(ReporteService reporteService) {
        this.reporteService = reporteService;
    }

    @Operation(summary = "Consultar inventario", description = "Existencias, stock minimo y estado de cada producto (HU-005).")
    @GetMapping("/inventario")
    public List<ExistenciaProducto> consultarInventario() {
        return reporteService.reporteInventario().productos();
    }

    @Operation(summary = "Alertas de stock bajo",
            description = "Productos activos cuyas existencias son iguales o menores al stock minimo (HU-007).")
    @GetMapping("/inventario/alertas")
    public List<ExistenciaProducto> consultarAlertas() {
        return reporteService.reporteInventario().productos().stream()
                .filter(producto -> producto.activo() && producto.stockBajo())
                .toList();
    }

    @Operation(summary = "Reporte de ventas",
            description = "Cantidad de ventas, total de ingresos y unidades por producto en un periodo (HU-015). "
                    + "400 si falta una fecha o el rango esta invertido.")
    @GetMapping("/reportes/ventas")
    public ReporteVentas reporteVentas(
            @Parameter(description = "Fecha inicial, ej. 2026-12-01")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @Parameter(description = "Fecha final incluida, ej. 2026-12-31")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return reporteService.reporteVentas(desde, hasta);
    }

    @Operation(summary = "Reporte de inventario",
            description = "Total de productos y unidades, productos con stock bajo y valor del inventario (HU-016).")
    @GetMapping("/reportes/inventario")
    public ReporteInventario reporteInventario() {
        return reporteService.reporteInventario();
    }
}
