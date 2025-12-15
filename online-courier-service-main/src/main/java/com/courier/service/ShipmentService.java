package com.courier.service;

import com.courier.model.Shipment;
import com.courier.model.ShipmentStatus;
import com.courier.model.User;
import com.courier.repository.ShipmentRepository;
import com.courier.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service class for handling shipment-related business logic.
 */
@Service
@Transactional
public class ShipmentService {

    @Autowired
    private ShipmentRepository shipmentRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * Create a new shipment for a customer.
     * @param shipment the shipment details
     * @param customerUsername the username of the customer
     * @return the created shipment
     */
    public Shipment createShipment(Shipment shipment, String customerUsername) {
        User customer = userRepository.findByUsername(customerUsername)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        shipment.setCreatedBy(customer);
        shipment.setStatus(ShipmentStatus.PENDING);
        shipment.setCreatedAt(LocalDateTime.now());
        return shipmentRepository.save(shipment);
    }

    /**
     * Assign a shipment to an agent.
     * @param shipmentId the shipment ID
     * @param agentId the agent ID
     * @return the updated shipment
     */
    public Shipment assignShipment(Long shipmentId, Long agentId) {
        Shipment shipment = shipmentRepository.findById(shipmentId)
                .orElseThrow(() -> new RuntimeException("Shipment not found"));
        User agent = userRepository.findById(agentId)
                .orElseThrow(() -> new RuntimeException("Agent not found"));

        shipment.setAgent(agent);
        shipment.setStatus(ShipmentStatus.ASSIGNED);
        return shipmentRepository.save(shipment);
    }

    /**
     * Get shipment by ID.
     * @param shipmentId the shipment ID
     * @return the shipment
     */
    public Shipment getShipmentById(Long shipmentId) {
        return shipmentRepository.findById(shipmentId)
                .orElseThrow(() -> new RuntimeException("Shipment not found with ID: " + shipmentId));
    }

    /**
     * Track a shipment by ID.
     * @param shipmentId the shipment ID
     * @return the shipment status
     */
    public ShipmentStatus trackShipment(Long shipmentId) {
        return shipmentRepository.findById(shipmentId)
                .map(Shipment::getStatus)
                .orElseThrow(() -> new RuntimeException("Shipment not found"));
    }

    /**
     * Get all shipments.
     * @return list of all shipments
     */
    public List<Shipment> getAllShipments() {
        return shipmentRepository.findAll();
    }

    /**
     * Get all shipments for a customer.
     * @param customerUsername the customer username
     * @return list of shipments
     */
    public List<Shipment> getCustomerShipments(String customerUsername) {
        User customer = userRepository.findByUsername(customerUsername)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        return shipmentRepository.findByCreatedBy(customer);
    }

    /**
     * Get all shipments assigned to an agent.
     * @param agentId the agent ID
     * @return list of shipments
     */
    public List<Shipment> getAgentShipments(Long agentId) {
        User agent = userRepository.findById(agentId)
                .orElseThrow(() -> new RuntimeException("Agent not found"));
        return shipmentRepository.findByAgent(agent);
    }

    /**
     * Update shipment status.
     * @param shipmentId the shipment ID
     * @param status the new status
     * @return the updated shipment
     */
    public Shipment updateShipmentStatus(Long shipmentId, ShipmentStatus status) {
        Shipment shipment = shipmentRepository.findById(shipmentId)
                .orElseThrow(() -> new RuntimeException("Shipment not found"));
        shipment.setStatus(status);
        return shipmentRepository.save(shipment);
    }
}
