package com.cuevadeltintal.controlador;

import com.cuevadeltintal.excepcion.RecursoNoEncontradoException;
import com.cuevadeltintal.excepcion.ReglaNegocioException;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import com.cuevadeltintal.excepcion.AutenticacionException;
import com.cuevadeltintal.excepcion.DatosInvalidosException;

/**
 * Manejador de errores de la API REST.
 *
 * <p>Devuelve los errores en JSON con un mensaje claro para que el frontend en
 * React los muestre al usuario: {@code {"mensaje": "...", "errores": {campo: mensaje}}}.</p>
 */
@RestControllerAdvice(annotations = RestController.class)
public class ManejadorErroresApi {

    /**
     * 400: datos que no cumplen las validaciones de Bean Validation.
     *
     * @param excepcion errores de validacion por campo
     * @return mensaje general y errores por campo
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> manejarValidacion(MethodArgumentNotValidException excepcion) {
        Map<String, String> errores = new LinkedHashMap<>();
        excepcion.getBindingResult().getFieldErrors()
                .forEach(error -> errores.putIfAbsent(error.getField(), error.getDefaultMessage()));
        return Map.of("mensaje", "Revise los datos del formulario", "errores", errores);
    }

    /**
     * 400: el cuerpo de la peticion no es un JSON valido (por ejemplo, letras en un numero).
     *
     * @param excepcion error de lectura del JSON
     * @return mensaje de error
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> manejarJsonInvalido(HttpMessageNotReadableException excepcion) {
        return Map.of("mensaje", "Los datos enviados no tienen el formato correcto");
    }

    /**
     * 409: la operacion viola una regla de negocio (nombre repetido, existencias insuficientes...).
     *
     * @param excepcion regla incumplida
     * @return mensaje de error
     */
    @ExceptionHandler(ReglaNegocioException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, Object> manejarReglaNegocio(ReglaNegocioException excepcion) {
        return Map.of("mensaje", excepcion.getMessage());
    }

    /**
     * 404: el recurso solicitado no existe.
     *
     * @param excepcion recurso no encontrado
     * @return mensaje de error
     */
    @ExceptionHandler(RecursoNoEncontradoException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, Object> manejarNoEncontrado(RecursoNoEncontradoException excepcion) {
        return Map.of("mensaje", excepcion.getMessage());
    }
    /**
     * 400: datos invalidos segun la operacion (rango de fechas invertido, precio faltante...).
     *
     * @param excepcion dato invalido
     * @return mensaje de error
     */
    @ExceptionHandler(DatosInvalidosException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> manejarDatosInvalidos(DatosInvalidosException excepcion) {
        return Map.of("mensaje", excepcion.getMessage());
    }

    /**
     * 400: un parametro de la URL tiene un formato incorrecto (por ejemplo, una fecha que no es AAAA-MM-DD).
     *
     * @param excepcion parametro con tipo incorrecto
     * @return mensaje de error
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> manejarParametroInvalido(MethodArgumentTypeMismatchException excepcion) {
        return Map.of("mensaje", "El parametro '" + excepcion.getName() + "' no tiene un formato valido");
    }

    /**
     * 400: falta un parametro obligatorio de la URL.
     *
     * @param excepcion parametro faltante
     * @return mensaje de error
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> manejarParametroFaltante(MissingServletRequestParameterException excepcion) {
        return Map.of("mensaje", "Falta el parametro obligatorio '" + excepcion.getParameterName() + "'");
    }

    /**
     * 401: credenciales incorrectas o cuenta desactivada.
     *
     * @param excepcion error de autenticacion
     * @return mensaje de error
     */
    @ExceptionHandler(AutenticacionException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public Map<String, Object> manejarAutenticacion(AutenticacionException excepcion) {
        return Map.of("exito", false, "mensaje", excepcion.getMessage());
    }
}
