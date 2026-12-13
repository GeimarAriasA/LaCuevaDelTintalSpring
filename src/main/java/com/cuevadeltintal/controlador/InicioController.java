package com.cuevadeltintal.controlador;

import com.cuevadeltintal.modelo.Producto;
import com.cuevadeltintal.servicio.CategoriaService;
import com.cuevadeltintal.servicio.ProductoService;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controlador de la pagina de inicio: muestra un resumen del inventario.
 */
@Controller
public class InicioController {

    private final ProductoService productoService;
    private final CategoriaService categoriaService;

    /**
     * @param productoService  servicio de productos
     * @param categoriaService servicio de categorias
     */
    public InicioController(ProductoService productoService, CategoriaService categoriaService) {
        this.productoService = productoService;
        this.categoriaService = categoriaService;
    }

    /**
     * GET /: calcula los indicadores del tablero principal.
     *
     * @param modelo modelo de la vista
     * @return plantilla de inicio
     */
    @GetMapping("/")
    public String mostrarInicio(Model modelo) {
        List<Producto> productos = productoService.listarProductos(null);
        List<Producto> productosStockBajo = productos.stream()
                .filter(Producto::tieneStockBajo)
                .toList();
        modelo.addAttribute("totalProductos", productos.size());
        modelo.addAttribute("totalCategorias", categoriaService.listarCategorias().size());
        modelo.addAttribute("productosStockBajo", productosStockBajo);
        return "index";
    }
}
