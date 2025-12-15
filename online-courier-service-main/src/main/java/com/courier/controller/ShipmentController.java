package com.courier.controller;

import com.courier.model.Shipment;
import com.courier.model.ShipmentStatus;
import com.courier.service.ShipmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for managing shipment operations.
 */
@RestController
@RequestMapping("/api/shipments")
@CrossOrigin(origins = "*")
public class ShipmentController {

    @Autowired
    private ShipmentService shipmentService;

    /**
     * Book a new shipment.
     * @param shipment the shipment details
     * @return the created shipment
     */
    @PostMapping("/book")
    public ResponseEntity<Shipment> bookShipment(@RequestBody Shipment shipment) {
        // Use a default customer for testing (john.doe)
        String customerUsername = "john.doe";
        Shipment createdShipment = shipmentService.createShipment(shipment, customerUsername);
        return new ResponseEntity<>(createdShipment, HttpStatus.CREATED);
    }

    /**
     * Track a shipment by ID.
     * @param id the shipment ID
     * @return the full shipment details
     */
    @GetMapping("/track/{id}")
    public ResponseEntity<?> trackShipment(@PathVariable Long id) {
        try {
            // Get the full shipment details instead of just status
            Shipment shipment = shipmentService.getShipmentById(id);
            return ResponseEntity.ok(shipment);
        } catch (RuntimeException e) {
            // Return a helpful error message
            Map<String, String> error = new HashMap<>();
            error.put("error", "Shipment not found");
            error.put("message", "No shipment found with ID: " + id);
            error.put("suggestion", "Try tracking shipment IDs 1-5 or check http://localhost:8080/api for available endpoints");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }

    /**
     * Assign a shipment to an agent.
     * @param shipmentId the shipment ID
     * @param agentId the agent ID
     * @return the updated shipment
     */
    @PostMapping("/assign")
    public ResponseEntity<Shipment> assignShipment(
            @RequestParam Long shipmentId, 
            @RequestParam Long agentId) {
        try {
            Shipment assignedShipment = shipmentService.assignShipment(shipmentId, agentId);
            return ResponseEntity.ok(assignedShipment);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Update shipment status.
     * @param id the shipment ID
     * @param status the new status
     * @return the updated shipment
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<Shipment> updateStatus(
            @PathVariable Long id, 
            @RequestParam ShipmentStatus status) {
        try {
            Shipment updatedShipment = shipmentService.updateShipmentStatus(id, status);
            return ResponseEntity.ok(updatedShipment);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Get all shipments.
     * @return list of all shipments
     */
    @GetMapping("")
    public ResponseEntity<List<Shipment>> getAllShipments() {
        List<Shipment> shipments = shipmentService.getAllShipments();
        return ResponseEntity.ok(shipments);
    }

    /**
     * Get all shipments for a specific customer.
     * @return list of shipments
     */
    @GetMapping("/my-shipments")
    public ResponseEntity<List<Shipment>> getMyShipments() {
        String customerUsername = "john.doe"; // Default test user
        List<Shipment> shipments = shipmentService.getCustomerShipments(customerUsername);
        return ResponseEntity.ok(shipments);
    }

    /**
     * Get all shipments assigned to an agent.
     * @param agentId the agent ID
     * @return list of shipments
     */
    @GetMapping("/agent/{agentId}")
    public ResponseEntity<List<Shipment>> getAgentShipments(@PathVariable Long agentId) {
        try {
            List<Shipment> shipments = shipmentService.getAgentShipments(agentId);
            return ResponseEntity.ok(shipments);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
