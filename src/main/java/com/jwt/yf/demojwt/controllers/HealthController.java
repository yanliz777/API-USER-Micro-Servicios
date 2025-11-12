package com.jwt.yf.demojwt.controllers;

import com.jwt.yf.demojwt.health.HealthModels.HealthResponse;
import com.jwt.yf.demojwt.services.HealthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Expone los endpoints de salud:
 * - /health       -> global (live + ready)
 * - /health/ready -> readiness
 * - /health/live  -> liveness
 *
 * Regresa 200 (UP) o 503 (DOWN) según corresponda.
 */
@RestController
@RequiredArgsConstructor
public class HealthController {

    private final HealthService healthService;

    @GetMapping("/health")
    public ResponseEntity<HealthResponse> health() {
        HealthResponse response = healthService.health();
        HttpStatus status = "UP".equals(response.getStatus())
                ? HttpStatus.OK
                : HttpStatus.SERVICE_UNAVAILABLE;
        return new ResponseEntity<>(response, status);
    }

    @GetMapping("/health/ready")
    public ResponseEntity<HealthResponse> healthReady() {
        HealthResponse response = healthService.healthReady();
        HttpStatus status = "UP".equals(response.getStatus())
                ? HttpStatus.OK
                : HttpStatus.SERVICE_UNAVAILABLE;
        return new ResponseEntity<>(response, status);
    }

    @GetMapping("/health/live")
    public ResponseEntity<HealthResponse> healthLive() {
        HealthResponse response = healthService.healthLive();
        // Liveness normalmente solo falla si la JVM está muy mal,
        // aquí siempre UP -> 200.
        return ResponseEntity.ok(response);
    }
}
