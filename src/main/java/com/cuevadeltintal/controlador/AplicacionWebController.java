package com.cuevadeltintal.controlador;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Entrega la aplicacion web React compilada (carpeta static/app) en /app.
 * Asi el frontend y la API REST funcionan desde el mismo servidor y puerto.
 */
@Controller
public class AplicacionWebController {

    /**
     * GET /app: abre la pagina principal de la aplicacion React.
     *
     * @return reenvio interno al index.html compilado
     */
    @GetMapping({"/app", "/app/"})
    public String abrirAplicacion() {
        return "forward:/app/index.html";
    }
}
