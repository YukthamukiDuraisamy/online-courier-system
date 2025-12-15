package com.courier.controller;

import com.courier.service.RouteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * Enhanced REST Controller for Indian courier route optimization using advanced Dijkstra algorithm.
 * Provides comprehensive shortest path calculation and route visualization endpoints.
 */
@RestController
@RequestMapping("/api/routes")
@CrossOrigin(origins = "*")
public class RouteController {

    @Autowired
    private RouteService routeService;

    /**
     * Calculate shortest route between two Indian cities with full path reconstruction.
     * @param origin Origin city name
     * @param destination Destination city name
     * @return Enhanced route information with complete path details
     */
    @GetMapping("/shortest")
    public ResponseEntity<?> getShortestRoute(
            @RequestParam String origin, 
            @RequestParam String destination) {
        
        try {
            // Validate input
            if (origin == null || origin.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(
                    Map.of("error", "Origin city is required", "success", false)
                );
            }
            
            if (destination == null || destination.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(
                    Map.of("error", "Destination city is required", "success", false)
                );
            }

            RouteService.RouteResult result = routeService.findShortestRoute(
                origin.trim(), destination.trim()
            );

            // Enhanced response with additional metadata
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("origin", result.getOrigin());
            response.put("destination", result.getDestination());
            response.put("distance", result.getDistance());
            response.put("formattedDistance", result.getFormattedDistance());
            response.put("path", result.getPath());
            response.put("pathAsString", result.getPathAsString());
            response.put("originCoordinates", result.getOriginCoordinates());
            response.put("destinationCoordinates", result.getDestinationCoordinates());
            response.put("pathCoordinates", result.getPathCoordinates());
            response.put("intermediateCities", result.getIntermediateCities());
            response.put("reachable", result.isReachable());
            response.put("estimatedTravelTime", result.getEstimatedTravelTime());
            response.put("routeSummary", result.getRouteSummary());

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(
                Map.of("error", e.getMessage(), "success", false)
            );
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                Map.of("error", "Internal server error: " + e.getMessage(), "success", false)
            );
        }
    }

    /**
     * Get all available Indian cities in the courier network.
     * @return List of major Indian city names
     */
    @GetMapping("/cities")
    public ResponseEntity<List<String>> getAllCities() {
        try {
            List<String> cities = routeService.getMajorIndianCities();
            return ResponseEntity.ok(cities);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Collections.emptyList());
        }
    }

    /**
     * Get coordinates for all Indian cities for map visualization.
     * @return Map of city name to [latitude, longitude] coordinates
     */
    @GetMapping("/coordinates")
    public ResponseEntity<Map<String, double[]>> getCityCoordinates() {
        try {
            Map<String, double[]> coordinates = routeService.getCityCoordinates();
            return ResponseEntity.ok(coordinates);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Collections.emptyMap());
        }
    }

    /**
     * Get distances from a source city to all other cities.
     * @param sourceCity Source city name
     * @return Map of city to distance
     */
    @GetMapping("/distances")
    public ResponseEntity<?> getDistancesFromCity(@RequestParam String sourceCity) {
        try {
            if (sourceCity == null || sourceCity.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(
                    Map.of("error", "Source city is required", "success", false)
                );
            }

            Map<String, Integer> distances = routeService.getDistancesFromCity(sourceCity.trim());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("sourceCity", sourceCity.trim());
            response.put("distances", distances);
            response.put("reachableCities", distances.entrySet().stream()
                .filter(entry -> !entry.getKey().equals(sourceCity.trim()))
                .filter(entry -> entry.getValue() != Integer.MAX_VALUE)
                .count());

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(
                Map.of("error", e.getMessage(), "success", false)
            );
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                Map.of("error", "Internal server error: " + e.getMessage(), "success", false)
            );
        }
    }

    /**
     * Find nearest cities within a specified distance.
     * @param sourceCity Source city name
     * @param maxDistance Maximum distance in kilometers (default: 500)
     * @return List of nearest cities
     */
    @GetMapping("/nearest")
    public ResponseEntity<?> getNearestCities(
            @RequestParam String sourceCity,
            @RequestParam(defaultValue = "500") int maxDistance) {
        
        try {
            if (sourceCity == null || sourceCity.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(
                    Map.of("error", "Source city is required", "success", false)
                );
            }

            List<String> nearestCities = routeService.getNearestCities(sourceCity.trim(), maxDistance);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("sourceCity", sourceCity.trim());
            response.put("maxDistance", maxDistance);
            response.put("nearestCities", nearestCities);
            response.put("count", nearestCities.size());

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(
                Map.of("error", e.getMessage(), "success", false)
            );
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                Map.of("error", "Internal server error: " + e.getMessage(), "success", false)
            );
        }
    }

    /**
     * Initialize the enhanced Indian route network.
     * @return success message
     */
    @PostMapping("/initialize")
    public ResponseEntity<Map<String, Object>> initializeNetwork() {
        try {
            routeService.initializeIndianRouteNetwork();
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Indian courier route network initialized successfully");
            response.put("networkType", "Enhanced Dijkstra with Indian Cities");
            response.put("totalCities", routeService.getAllCities().size());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                Map.of("error", "Failed to initialize network: " + e.getMessage(), "success", false)
            );
        }
    }

    /**
     * Get network statistics and health information.
     * @return Network statistics
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getNetworkStats() {
        try {
            Set<String> allCities = routeService.getAllCities();
            
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalCities", allCities.size());
            stats.put("country", "India");
            stats.put("algorithmUsed", "Enhanced Dijkstra with Path Reconstruction");
            stats.put("networkType", "Indian Major Cities Courier Network");
            stats.put("sampleCities", allCities.stream().limit(10).collect(ArrayList::new, ArrayList::add, ArrayList::addAll));

            return ResponseEntity.ok(stats);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                Map.of("error", "Internal server error: " + e.getMessage())
            );
        }
    }
}