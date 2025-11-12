package com.jwt.yf.demojwt.health;

import org.springframework.stereotype.Component;
import java.time.Duration;
import java.time.Instant;

/**
 * Guarda el instante de arranque del servicio y permite calcular el uptime.
 */
@Component
public class AppHealthInfo {

    // Se inicializa cuando se crea el bean (al iniciar la app)
    private final Instant startedAt = Instant.now();

    public Instant getStartedAt() {
        return startedAt;
    }

    public Duration getUptime() {
        return Duration.between(startedAt, Instant.now());
    }
}
