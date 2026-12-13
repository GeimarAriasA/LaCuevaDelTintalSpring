package com.cuevadeltintal;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Clase principal del Sistema de Informacion para Bar y Servicios de Licor
 * "La Cueva del Tintal".
 *
 * <p>La anotacion {@link SpringBootApplication} activa la configuracion automatica de
 * Spring Boot y el escaneo de componentes (controladores, servicios y repositorios)
 * dentro del paquete {@code com.cuevadeltintal}.</p>
 *
 * @author Natty Geimar Arias - Grupo 4, SENA ADSO
 */
@SpringBootApplication
public class LaCuevaDelTintalApplication {

    /**
     * Punto de entrada: inicia el servidor Tomcat embebido en el puerto 8080.
     *
     * @param args argumentos de linea de comandos
     */
    public static void main(String[] args) {
        SpringApplication.run(LaCuevaDelTintalApplication.class, args);
    }
}
