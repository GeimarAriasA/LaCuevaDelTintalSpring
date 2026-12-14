package com.cuevadeltintal;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Datos generales de la documentacion de la API que muestra Swagger UI
 * en {@code http://localhost:8080/swagger-ui.html}.
 */
@Configuration
public class ConfiguracionOpenApi {

    /** @return descripcion de la API para OpenAPI 3 */
    @Bean
    public OpenAPI documentacionApi() {
        return new OpenAPI().info(new Info()
                .title("API La Cueva del Tintal")
                .version("1.0")
                .description("Servicios web del Sistema de Informacion para Bar y Servicios de Licor "
                        + "La Cueva del Tintal: productos, inventario, compras, ventas, clientes, "
                        + "proveedores, reportes, usuarios y permisos. Todas las rutas reciben y devuelven JSON.")
                .contact(new Contact().name("Grupo 4 - ADSO SENA (3134707)")));
    }
}
