package com.courier.repository;

import com.courier.model.Shipment;
import com.courier.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for Shipment entity.
 * Provides database access methods for Shipment operations.
 */
@Repository
public interface ShipmentRepository extends JpaRepository<Shipment, Long> {
    
    /**
     * Find all shipments assigned to a specific agent.
     * @param agent the agent user
     * @return list of shipments
     */
    List<Shipment> findByAgent(User agent);
    
    /**
     * Find all shipments created by a specific customer.
     * @param customer the customer user
     * @return list of shipments
     */
    List<Shipment> findByCreatedBy(User customer);
}
