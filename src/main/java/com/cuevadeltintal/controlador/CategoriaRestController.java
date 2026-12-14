package com.cuevadeltintal.controlador;

import com.cuevadeltintal.modelo.Categoria;
import com.cuevadeltintal.servicio.CategoriaService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * API REST de consulta de categorias (ruta {@code /api/categorias}).
 *
 * <p>La usa el frontend en React para llenar el filtro y el selector de categorias.</p>
 */
@Tag(name = "Categorias", description = "Consultar categorias de productos")
@RestController
@RequestMapping("/api/categorias")
public class CategoriaRestController {

    private final CategoriaService categoriaService;

    /**
     * @param categoriaService servicio de categorias
     */
    public CategoriaRestController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    /**
     * GET /api/categorias: lista las categorias ordenadas por nombre.
     *
     * @return categorias en formato JSON
     */
    @GetMapping
    public List<CategoriaRespuesta> listarCategorias() {
        return categoriaService.listarCategorias().stream()
                .map(CategoriaRespuesta::desdeEntidad)
                .toList();
    }

    /**
     * Estructura JSON de una categoria.
     */
    public record CategoriaRespuesta(Integer idCategoria, String nombre, String descripcion) {

        static CategoriaRespuesta desdeEntidad(Categoria categoria) {
            return new CategoriaRespuesta(categoria.getIdCategoria(), categoria.getNombre(),
                    categoria.getDescripcion());
        }
    }
}
