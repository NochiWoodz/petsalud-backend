package com.petsalud.backendpetsalud.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.time.Clock;
import java.time.ZoneId;

/**
 * Configuracion general. El {@link Clock} se inyecta en lugar de llamar a
 * LocalDateTime.now() directamente, lo que permite probar reglas dependientes
 * del tiempo (citas futuras, expiracion de JWT, bloqueos) con un reloj fijo.
 */
@Configuration
@EnableScheduling
public class AppConfig {

    public static final ZoneId ZONA_CHILE = ZoneId.of("America/Santiago");

    @Bean
    public Clock clock() {
        return Clock.system(ZONA_CHILE);
    }
}
