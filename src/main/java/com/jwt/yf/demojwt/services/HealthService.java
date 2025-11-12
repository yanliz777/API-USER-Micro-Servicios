package com.jwt.yf.demojwt.services;

import com.jwt.yf.demojwt.health.AppHealthInfo;
import com.jwt.yf.demojwt.health.HealthModels.HealthCheck;
import com.jwt.yf.demojwt.health.HealthModels.HealthData;
import com.jwt.yf.demojwt.health.HealthModels.HealthResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import java.time.Duration;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementa la lógica de salud del microservicio.
 * - Separa liveness y readiness (MicroProfile style).
 * - Chequea dependencias (DB, RabbitMQ) para readiness.
 * - Usa cache de 5 segundos para no recargar dependencias.
 */
@Service
@RequiredArgsConstructor
public class HealthService {

    private final AppHealthInfo appHealthInfo;
    private final JdbcTemplate jdbcTemplate;     // para probar conexión a MySQL
    private final RabbitTemplate rabbitTemplate; // para probar conexión a RabbitMQ

    @Value("${app.version}")
    private String appVersion;

    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_INSTANT;
    private static final Duration CACHE_TTL = Duration.ofSeconds(5);

    // Cache simple del último resultado de /health
    private Instant lastCheckTime;
    private HealthResponse lastCachedHealth;

    /**
     * Health global: combina readiness + liveness.
     */
    public HealthResponse health() {
        if (isCacheValid()) {
            return lastCachedHealth;
        }

        String from = ISO.format(appHealthInfo.getStartedAt());
        String uptime = appHealthInfo.getUptime().toString();

        List<HealthCheck> checks = new ArrayList<>();

        // LIVENESS: mientras el proceso esté vivo -> UP
        HealthCheck liveness = new HealthCheck(
                "Liveness check",
                "UP",
                new HealthData(from, "ALIVE")
        );
        checks.add(liveness);

        // READINESS: verifica dependencias clave
        boolean depsOk = checkDependencies();
        HealthCheck readiness = new HealthCheck(
                "Readiness check",
                depsOk ? "UP" : "DOWN",
                new HealthData(from, "READY")
        );
        checks.add(readiness);

        // Estado global: DOWN si alguna dependencia crítica falla
        String overallStatus = depsOk ? "UP" : "DOWN";

        HealthResponse response = new HealthResponse(
                overallStatus,
                appVersion,
                uptime,
                checks
        );

        lastCachedHealth = response;
        lastCheckTime = Instant.now();

        return response;
    }

    /**
     * Health readiness: enfoque en si el servicio está listo para recibir tráfico.
     */
    public HealthResponse healthReady() {
        String from = ISO.format(appHealthInfo.getStartedAt());
        String uptime = appHealthInfo.getUptime().toString();

        boolean depsOk = checkDependencies();

        HealthCheck readiness = new HealthCheck(
                "Readiness check",
                depsOk ? "UP" : "DOWN",
                new HealthData(from, "READY")
        );

        return new HealthResponse(
                depsOk ? "UP" : "DOWN",
                appVersion,
                uptime,
                List.of(readiness)
        );
    }

    /**
     * Health liveness: solo indica si la app está viva (JVM ok).
     */
    public HealthResponse healthLive() {
        String from = ISO.format(appHealthInfo.getStartedAt());
        String uptime = appHealthInfo.getUptime().toString();

        HealthCheck liveness = new HealthCheck(
                "Liveness check",
                "UP",
                new HealthData(from, "ALIVE")
        );

        return new HealthResponse(
                "UP",
                appVersion,
                uptime,
                List.of(liveness)
        );
    }

    /**
     * Verifica dependencias críticas:
     * - MySQL: SELECT 1
     * - RabbitMQ: prueba una operación ligera
     */
    private boolean checkDependencies() {
        boolean dbOk = true;
        boolean rabbitOk = true;

        try {
            jdbcTemplate.queryForObject("SELECT 1", Integer.class);
        } catch (Exception e) {
            dbOk = false;
        }

        try {
            // Ejecuta una operación mínima para validar conexión
            rabbitTemplate.execute(channel -> null);
        } catch (Exception e) {
            rabbitOk = false;
        }

        return dbOk && rabbitOk;
    }

    private boolean isCacheValid() {
        if (lastCachedHealth == null || lastCheckTime == null) {
            return false;
        }
        Duration age = Duration.between(lastCheckTime, Instant.now());
        return age.compareTo(CACHE_TTL) < 0;
    }
}
