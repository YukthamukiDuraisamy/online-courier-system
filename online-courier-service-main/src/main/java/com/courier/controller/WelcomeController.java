package com.courier.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Welcome controller providing basic information endpoints.
 */
@RestController
@RequestMapping("/api")
public class WelcomeController {

    /**
     * Welcome endpoint for API information.
     * @return welcome message with API information
     */
    @GetMapping("/welcome")
    public Map<String, Object> welcome() {
        Map<String, Object> response = new HashMap<>();
        response.put("application", "Online Courier Service");
        response.put("version", "1.0.0");
        response.put("status", "RUNNING");
        response.put("timestamp", LocalDateTime.now().toString());
        response.put("message", "Welcome to the Courier Service API!");
        
        Map<String, String> endpoints = new HashMap<>();
        endpoints.put("Track Shipment", "GET /api/shipments/track/{id}");
        endpoints.put("Book Shipment", "POST /api/shipments/book");
        endpoints.put("Health Check", "GET /api/health");
        endpoints.put("H2 Console", "GET /h2-console");
        
        response.put("available_endpoints", endpoints);
        return response;
    }

    /**
     * Health check endpoint.
     * @return health status
     */
    @GetMapping("/health")
    public Map<String, String> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("timestamp", LocalDateTime.now().toString());
        return response;
    }

    /**
     * API information endpoint.
     * @return API documentation
     */
    @GetMapping
    public Map<String, Object> apiInfo() {
        Map<String, Object> response = new HashMap<>();
        response.put("api", "Courier Service REST API");
        response.put("version", "v1");
        
        Map<String, String> shipmentEndpoints = new HashMap<>();
        shipmentEndpoints.put("Track", "GET /api/shipments/track/{id}");
        shipmentEndpoints.put("Book", "POST /api/shipments/book");
        shipmentEndpoints.put("Assign", "POST /api/shipments/assign?shipmentId={id}&agentId={id}");
        shipmentEndpoints.put("Update Status", "PUT /api/shipments/{id}/status?status={STATUS}");
        shipmentEndpoints.put("My Shipments", "GET /api/shipments/my-shipments");
        shipmentEndpoints.put("Agent Shipments", "GET /api/shipments/agent/{agentId}");
        
        response.put("shipment_endpoints", shipmentEndpoints);
        
        Map<String, String> exampleUsage = new HashMap<>();
        exampleUsage.put("Track Example", "http://localhost:8080/api/shipments/track/1");
        exampleUsage.put("Health Check", "http://localhost:8080/api/health");
        
        response.put("examples", exampleUsage);
        
        return response;
    }
}
