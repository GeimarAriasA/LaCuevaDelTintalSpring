package com.cuevadeltintal.controlador;

import com.cuevadeltintal.excepcion.ReglaNegocioException;
import com.cuevadeltintal.modelo.Categoria;
import com.cuevadeltintal.servicio.CategoriaService;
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
 * Controlador Spring MVC del modulo de categorias (ruta {@code /categorias}).
 */
@Controller
@RequestMapping("/categorias")
public class CategoriaController {

    private static final String VISTA_LISTA = "categorias/lista";
    private static final String VISTA_FORMULARIO = "categorias/formulario";
    private static final String REDIRECCION_LISTA = "redirect:/categorias";

    private final CategoriaService categoriaService;

    /**
     * @param categoriaService servicio de categorias
     */
    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    /**
     * GET /categorias: lista todas las categorias.
     *
     * @param modelo modelo de la vista
     * @return plantilla de la lista
     */
    @GetMapping
    public String listarCategorias(Model modelo) {
        modelo.addAttribute("categorias", categoriaService.listarCategorias());
        return VISTA_LISTA;
    }

    /**
     * GET /categorias/nueva: muestra el formulario vacio.
     *
     * @param modelo modelo de la vista
     * @return plantilla del formulario
     */
    @GetMapping("/nueva")
    public String mostrarFormularioNuevo(Model modelo) {
        modelo.addAttribute("categoria", new Categoria());
        return VISTA_FORMULARIO;
    }

    /**
     * GET /categorias/{id}/editar: muestra el formulario con los datos de la categoria.
     *
     * @param idCategoria codigo de la categoria
     * @param modelo      modelo de la vista
     * @return plantilla del formulario
     */
    @GetMapping("/{idCategoria}/editar")
    public String mostrarFormularioEdicion(@PathVariable Integer idCategoria, Model modelo) {
        modelo.addAttribute("categoria", categoriaService.buscarCategoria(idCategoria));
        return VISTA_FORMULARIO;
    }

    /**
     * POST /categorias/guardar: inserta o actualiza una categoria.
     *
     * @param categoria   datos enviados por el formulario
     * @param resultado   resultado de las validaciones
     * @param modelo      modelo de la vista
     * @param redireccion atributos flash para el mensaje de resultado
     * @return redireccion a la lista o plantilla del formulario si hay errores
     */
    @PostMapping("/guardar")
    public String guardarCategoria(@Valid @ModelAttribute("categoria") Categoria categoria,
            BindingResult resultado, Model modelo, RedirectAttributes redireccion) {
        if (resultado.hasErrors()) {
            return VISTA_FORMULARIO;
        }
        try {
            boolean esEdicion = categoria.getIdCategoria() != null;
            Categoria guardada = categoriaService.guardarCategoria(categoria);
            redireccion.addFlashAttribute("mensajeExito", esEdicion
                    ? "Categoria actualizada correctamente"
                    : "Categoria registrada con codigo " + guardada.getIdCategoria());
            return REDIRECCION_LISTA;
        } catch (ReglaNegocioException e) {
            modelo.addAttribute("mensajeError", e.getMessage());
            return VISTA_FORMULARIO;
        }
    }

    /**
     * POST /categorias/{id}/eliminar: elimina una categoria sin productos.
     *
     * @param idCategoria codigo de la categoria
     * @param redireccion atributos flash para el mensaje de resultado
     * @return redireccion a la lista
     */
    @PostMapping("/{idCategoria}/eliminar")
    public String eliminarCategoria(@PathVariable Integer idCategoria, RedirectAttributes redireccion) {
        try {
            categoriaService.eliminarCategoria(idCategoria);
            redireccion.addFlashAttribute("mensajeExito", "Categoria eliminada correctamente");
        } catch (ReglaNegocioException e) {
            redireccion.addFlashAttribute("mensajeError", e.getMessage());
        }
        return REDIRECCION_LISTA;
    }
}
