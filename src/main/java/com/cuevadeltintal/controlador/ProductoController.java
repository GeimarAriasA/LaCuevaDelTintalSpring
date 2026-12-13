package com.cuevadeltintal.controlador;

import com.cuevadeltintal.dto.ProductoFormulario;
import com.cuevadeltintal.excepcion.ReglaNegocioException;
import com.cuevadeltintal.modelo.Producto;
import com.cuevadeltintal.servicio.CategoriaService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controlador Spring MVC del modulo de productos.
 *
 * <p>Atiende las peticiones HTTP de la ruta {@code /productos}, invoca la capa de
 * servicios y devuelve el nombre de la plantilla Thymeleaf que se debe mostrar.
 * Reemplaza al ProductoServlet de la evidencia AA2-EV02.</p>
 */
@Controller
@RequestMapping("/productos")
public class ProductoController {

    private static final String VISTA_LISTA = "productos/lista";
    private static final String VISTA_FORMULARIO = "productos/formulario";
    private static final String REDIRECCION_LISTA = "redirect:/productos";

    private final ProductoService productoService;
    private final CategoriaService categoriaService;

    /**
     * @param productoService  servicio de productos
     * @param categoriaService servicio de categorias, para llenar la lista desplegable
     */
    public ProductoController(ProductoService productoService, CategoriaService categoriaService) {
        this.productoService = productoService;
        this.categoriaService = categoriaService;
    }

    /**
     * GET /productos: lista los productos y permite filtrarlos por nombre.
     *
     * @param buscar texto de busqueda opcional
     * @param modelo modelo con los datos para la vista
     * @return plantilla de la lista
     */
    @GetMapping
    public String listarProductos(@RequestParam(required = false) String buscar, Model modelo) {
        modelo.addAttribute("productos", productoService.listarProductos(buscar));
        modelo.addAttribute("buscar", buscar);
        return VISTA_LISTA;
    }

    /**
     * GET /productos/nuevo: muestra el formulario vacio.
     *
     * @param modelo modelo de la vista
     * @return plantilla del formulario
     */
    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model modelo) {
        return prepararFormulario(new ProductoFormulario(), modelo);
    }

    /**
     * GET /productos/{id}/editar: muestra el formulario con los datos del producto.
     *
     * @param idProducto codigo del producto
     * @param modelo     modelo de la vista
     * @return plantilla del formulario
     */
    @GetMapping("/{idProducto}/editar")
    public String mostrarFormularioEdicion(@PathVariable Integer idProducto, Model modelo) {
        Producto producto = productoService.buscarProducto(idProducto);
        return prepararFormulario(ProductoFormulario.desdeEntidad(producto), modelo);
    }

    /**
     * POST /productos/guardar: inserta o actualiza un producto.
     *
     * <p>{@code @Valid} ejecuta las validaciones del DTO; si hay errores se vuelve
     * a mostrar el formulario con los mensajes junto a cada campo.</p>
     *
     * @param formulario  datos enviados por el formulario
     * @param resultado   resultado de las validaciones
     * @param modelo      modelo de la vista
     * @param redireccion atributos flash que sobreviven a la redireccion
     * @return redireccion a la lista o plantilla del formulario si hay errores
     */
    @PostMapping("/guardar")
    public String guardarProducto(@Valid @ModelAttribute("producto") ProductoFormulario formulario,
            BindingResult resultado, Model modelo, RedirectAttributes redireccion) {
        if (resultado.hasErrors()) {
            return prepararFormulario(formulario, modelo);
        }
        try {
            boolean esEdicion = formulario.esEdicion();
            Producto guardado = productoService.guardarProducto(formulario);
            redireccion.addFlashAttribute("mensajeExito", esEdicion
                    ? "Producto actualizado correctamente"
                    : "Producto registrado con codigo " + guardado.getIdProducto());
            return REDIRECCION_LISTA;
        } catch (ReglaNegocioException e) {
            modelo.addAttribute("mensajeError", e.getMessage());
            return prepararFormulario(formulario, modelo);
        }
    }

    /**
     * POST /productos/{id}/eliminar: elimina un producto y su inventario.
     *
     * @param idProducto  codigo del producto
     * @param redireccion atributos flash para el mensaje de resultado
     * @return redireccion a la lista
     */
    @PostMapping("/{idProducto}/eliminar")
    public String eliminarProducto(@PathVariable Integer idProducto, RedirectAttributes redireccion) {
        productoService.eliminarProducto(idProducto);
        redireccion.addFlashAttribute("mensajeExito", "Producto eliminado correctamente");
        return REDIRECCION_LISTA;
    }

    /**
     * Agrega al modelo el formulario y las categorias para la lista desplegable.
     */
    private String prepararFormulario(ProductoFormulario formulario, Model modelo) {
        modelo.addAttribute("producto", formulario);
        modelo.addAttribute("categorias", categoriaService.listarCategorias());
        return VISTA_FORMULARIO;
    }
}
