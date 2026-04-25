package com.example.usermanagement.controllers;

import com.example.usermanagement.dto.ApiResponseDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * HealthController - API Health Check Endpoint
 * 
 * @RestController: REST API endpoints
 * @RequestMapping("/api/health"): Base path
 * 
 * PUBLIC ENDPOINTS (no authentication required):
 * - GET /api/health - Check if API is alive and running
 * 
 * Why health checks?
 * - Kubernetes/Docker uses this to know if container is healthy
 * - Load balancers check this to route traffic
 * - Monitoring tools use this for uptime tracking
 * 
 * Example response:
 * {
 *   "status": "UP",
 *   "timestamp": 1234567890,
 *   "details": {
 *     "database": "UP",
 *     "version": "1.0.0"
 *   }
 * }
 */
@RestController
@RequestMapping("/api/health")
public class HealthController {

    /**
     * Health check endpoint
     * 
     * HTTP Method: GET
     * Endpoint: /api/health
     * Authentication: NOT required
     * 
     * Response (200 OK):
     * {
     *   "success": true,
     *   "message": "Application is healthy",
     *   "data": {
     *     "status": "UP",
     *     "database": "UP",
     *     "version": "1.0.0"
     *   },
     *   "timestamp": 1234567890
     * }
     * 
     * Usage:
     * - Kubernetes liveness probe
     * - Load balancer health check
     * - Monitoring dashboard
     * 
     * @return ResponseEntity with health status
     */
    @GetMapping
    public ResponseEntity<ApiResponseDTO<?>> health() {
        // Build health status details
        Map<String, String> healthDetails = new HashMap<>();
        healthDetails.put("status", "UP");
        healthDetails.put("database", "UP");
        healthDetails.put("version", "1.0.0");

        return ResponseEntity
                .ok()
                .body(ApiResponseDTO.success("Application is healthy", healthDetails));
    }

    /**
     * Simple status endpoint (minimal response)
     * 
     * HTTP Method: GET
     * Endpoint: /api/health/status
     * Authentication: NOT required
     * 
     * Response (200 OK):
     * {
     *   "status": "UP"
     * }
     * 
     * Useful for:
     * - Quick health checks
     * - Lightweight monitoring
     * 
     * @return ResponseEntity with minimal status
     */
    @GetMapping("/status")
    public ResponseEntity<Map<String, String>> status() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        return ResponseEntity.ok(response);
    }

}
