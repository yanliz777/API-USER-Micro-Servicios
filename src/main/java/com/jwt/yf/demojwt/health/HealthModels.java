package com.jwt.yf.demojwt.health;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.List;

/**
 * Modelos usados para construir la respuesta JSON de los endpoints de salud.
 */
public class HealthModels {

    /**
     * Respuesta raíz:
     * {
     *   "status": "UP",
     *   "version": "0.0.1-SNAPSHOT",
     *   "uptime": "PT2M10S",
     *   "checks": [ ... ]
     * }
     */
    @Data
    @AllArgsConstructor
    public static class HealthResponse {
        private String status;          // UP / DOWN
        private String version;         // versión del servicio
        private String uptime;          // tiempo al aire en ISO-8601 (ej: PT2M10S)
        private List<HealthCheck> checks;
    }

    /**
     * Elemento dentro del arreglo "checks".
     */
    @Data
    @AllArgsConstructor
    public static class HealthCheck {
        private String name;           // nombre del check (Readiness/Liveness)
        private String status;         // UP / DOWN
        private HealthData data;       // detalle
    }

    /**
     * Detalle de cada check.
     */
    @Data
    @AllArgsConstructor
    public static class HealthData {
        private String from;           // instante de arranque
        private String status;         // READY / ALIVE u otro texto
    }
}
