package com.cuevadeltintal.controlador;

import com.cuevadeltintal.excepcion.RecursoNoEncontradoException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Manejador global de excepciones para los controladores MVC.
 *
 * <p>{@link ControllerAdvice} centraliza el tratamiento de errores para no repetir
 * bloques try/catch en cada controlador.</p>
 */
@ControllerAdvice(assignableTypes = {ProductoController.class, CategoriaController.class, MovimientoController.class})
public class ManejadorErrores {

    /**
     * Muestra la pagina de error cuando se consulta un registro inexistente.
     *
     * @param excepcion excepcion lanzada por el servicio
     * @param modelo    modelo de la vista
     * @return plantilla de error
     */
    @ExceptionHandler(RecursoNoEncontradoException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String manejarNoEncontrado(RecursoNoEncontradoException excepcion, Model modelo) {
        modelo.addAttribute("codigo", HttpStatus.NOT_FOUND.value());
        modelo.addAttribute("mensaje", excepcion.getMessage());
        return "error";
    }
}
