package com.cuevadeltintal;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Configura el cifrado de contrasenas con BCrypt. Solo se usa el modulo de cifrado
 * de Spring Security, sin filtros de seguridad.
 */
@Configuration
public class ConfiguracionSeguridad {

    /** @return cifrador BCrypt para guardar y comparar contrasenas */
    @Bean
    public PasswordEncoder cifradorContrasenas() {
        return new BCryptPasswordEncoder();
    }
}
