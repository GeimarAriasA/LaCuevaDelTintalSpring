package com.cuevadeltintal.controlador;

import com.cuevadeltintal.dto.MovimientoFormulario;
import com.cuevadeltintal.excepcion.ReglaNegocioException;
import com.cuevadeltintal.modelo.MovimientoInventario;
import com.cuevadeltintal.modelo.MovimientoInventario.TipoMovimiento;
import com.cuevadeltintal.servicio.MovimientoInventarioService;
import com.cuevadeltintal.servicio.ProductoService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controlador de las entradas y salidas de inventario de un producto.
 */
@Controller
@RequestMapping("/productos/{idProducto}/movimientos")
public class MovimientoController {

    private static final String VISTA_MOVIMIENTOS = "productos/movimientos";

    private final MovimientoInventarioService movimientoService;
    private final ProductoService productoService;

    public MovimientoController(MovimientoInventarioService movimientoService, ProductoService productoService) {
        this.movimientoService = movimientoService;
        this.productoService = productoService;
    }

    /**
     * Muestra las existencias del producto, el formulario de movimiento y el historial (GET).
     */
    @GetMapping
    public String mostrarMovimientos(@PathVariable Integer idProducto, Model modelo) {
        return prepararVista(idProducto, new MovimientoFormulario(), modelo);
    }

    /**
     * Registra una entrada o salida de inventario (POST).
     */
    @PostMapping
    public String registrarMovimiento(@PathVariable Integer idProducto,
            @Valid @ModelAttribute("movimiento") MovimientoFormulario formulario,
            BindingResult resultado, Model modelo, RedirectAttributes redireccion) {
        if (resultado.hasErrors()) {
            return prepararVista(idProducto, formulario, modelo);
        }
        try {
            MovimientoInventario guardado = movimientoService.registrarMovimiento(idProducto, formulario);
            String tipo = guardado.getTipo() == TipoMovimiento.ENTRADA ? "Entrada" : "Salida";
            redireccion.addFlashAttribute("mensajeExito", tipo + " de " + guardado.getCantidad()
                    + " unidades registrada. Existencias actuales: " + guardado.getCantidadResultante());
            return "redirect:/productos/" + idProducto + "/movimientos";
        } catch (ReglaNegocioException e) {
            modelo.addAttribute("mensajeError", e.getMessage());
            return prepararVista(idProducto, formulario, modelo);
        }
    }

    private String prepararVista(Integer idProducto, MovimientoFormulario formulario, Model modelo) {
        modelo.addAttribute("producto", productoService.buscarProducto(idProducto));
        modelo.addAttribute("movimiento", formulario);
        modelo.addAttribute("tipos", TipoMovimiento.values());
        modelo.addAttribute("movimientos", movimientoService.listarMovimientos(idProducto));
        return VISTA_MOVIMIENTOS;
    }
}
