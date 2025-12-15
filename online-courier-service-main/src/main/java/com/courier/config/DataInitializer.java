package com.courier.config;

import com.courier.model.Shipment;
import com.courier.model.ShipmentStatus;
import com.courier.model.User;
import com.courier.model.UserRole;
import com.courier.repository.ShipmentRepository;
import com.courier.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;

/**
 * Configuration class to initialize sample data in the database.
 * This runs when the application starts and populates the database with test data.
 */
@Configuration
public class DataInitializer {

    /**
     * Initialize sample data for testing.
     * @param userRepository the user repository
     * @param shipmentRepository the shipment repository
     * @param passwordEncoder the password encoder
     * @return CommandLineRunner that executes on startup
     */
    @Bean
    public CommandLineRunner initData(
            UserRepository userRepository,
            ShipmentRepository shipmentRepository,
            PasswordEncoder passwordEncoder) {
        
        return args -> {
            // Check if data already exists
            if (userRepository.count() > 0) {
                System.out.println("Database already contains data. Skipping initialization.");
                return;
            }

            System.out.println("===========================================");
            System.out.println("Initializing sample data...");
            System.out.println("===========================================");

            // Create sample users
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole(UserRole.ROLE_ADMIN);
            admin = userRepository.save(admin);
            System.out.println("✓ Created admin user: admin / admin123");

            User customer1 = new User();
            customer1.setUsername("john.doe");
            customer1.setPassword(passwordEncoder.encode("customer123"));
            customer1.setRole(UserRole.ROLE_CUSTOMER);
            customer1 = userRepository.save(customer1);
            System.out.println("✓ Created customer: john.doe / customer123");

            User customer2 = new User();
            customer2.setUsername("jane.smith");
            customer2.setPassword(passwordEncoder.encode("customer123"));
            customer2.setRole(UserRole.ROLE_CUSTOMER);
            customer2 = userRepository.save(customer2);
            System.out.println("✓ Created customer: jane.smith / customer123");

            User agent1 = new User();
            agent1.setUsername("agent.mike");
            agent1.setPassword(passwordEncoder.encode("agent123"));
            agent1.setRole(UserRole.ROLE_AGENT);
            agent1 = userRepository.save(agent1);
            System.out.println("✓ Created agent: agent.mike / agent123");

            User agent2 = new User();
            agent2.setUsername("agent.sarah");
            agent2.setPassword(passwordEncoder.encode("agent123"));
            agent2.setRole(UserRole.ROLE_AGENT);
            agent2 = userRepository.save(agent2);
            System.out.println("✓ Created agent: agent.sarah / agent123");

            // Create sample shipments
            Shipment shipment1 = new Shipment();
            shipment1.setOrigin("New York");
            shipment1.setDestination("Los Angeles");
            shipment1.setRecipientName("Robert Johnson");
            shipment1.setCreatedBy(customer1);
            shipment1.setAgent(agent1);
            shipment1.setStatus(ShipmentStatus.IN_TRANSIT);
            shipment1.setCreatedAt(LocalDateTime.now().minusDays(2));
            shipmentRepository.save(shipment1);
            System.out.println("✓ Created shipment #1: New York → Los Angeles (IN_TRANSIT)");

            Shipment shipment2 = new Shipment();
            shipment2.setOrigin("Chicago");
            shipment2.setDestination("Miami");
            shipment2.setRecipientName("Emily Davis");
            shipment2.setCreatedBy(customer1);
            shipment2.setAgent(agent2);
            shipment2.setStatus(ShipmentStatus.DELIVERED);
            shipment2.setCreatedAt(LocalDateTime.now().minusDays(5));
            shipmentRepository.save(shipment2);
            System.out.println("✓ Created shipment #2: Chicago → Miami (DELIVERED)");

            Shipment shipment3 = new Shipment();
            shipment3.setOrigin("Seattle");
            shipment3.setDestination("Boston");
            shipment3.setRecipientName("Michael Brown");
            shipment3.setCreatedBy(customer2);
            shipment3.setAgent(agent1);
            shipment3.setStatus(ShipmentStatus.ASSIGNED);
            shipment3.setCreatedAt(LocalDateTime.now().minusDays(1));
            shipmentRepository.save(shipment3);
            System.out.println("✓ Created shipment #3: Seattle → Boston (ASSIGNED)");

            Shipment shipment4 = new Shipment();
            shipment4.setOrigin("Houston");
            shipment4.setDestination("Phoenix");
            shipment4.setRecipientName("Sarah Wilson");
            shipment4.setCreatedBy(customer2);
            shipment4.setStatus(ShipmentStatus.PENDING);
            shipment4.setCreatedAt(LocalDateTime.now());
            shipmentRepository.save(shipment4);
            System.out.println("✓ Created shipment #4: Houston → Phoenix (PENDING)");

            Shipment shipment5 = new Shipment();
            shipment5.setOrigin("San Francisco");
            shipment5.setDestination("Denver");
            shipment5.setRecipientName("David Martinez");
            shipment5.setCreatedBy(customer1);
            shipment5.setAgent(agent2);
            shipment5.setStatus(ShipmentStatus.IN_TRANSIT);
            shipment5.setCreatedAt(LocalDateTime.now().minusHours(12));
            shipmentRepository.save(shipment5);
            System.out.println("✓ Created shipment #5: San Francisco → Denver (IN_TRANSIT)");

            System.out.println("===========================================");
            System.out.println("Sample data initialization complete!");
            System.out.println("===========================================");
            System.out.println("\nYou can now test the following URLs:");
            System.out.println("  • http://localhost:8080/api/shipments/track/1");
            System.out.println("  • http://localhost:8080/api/shipments/track/2");
            System.out.println("  • http://localhost:8080/api/shipments/track/3");
            System.out.println("  • http://localhost:8080/api/shipments/track/4");
            System.out.println("  • http://localhost:8080/api/shipments/track/5");
            System.out.println("\nTest users created:");
            System.out.println("  Admin: admin / admin123");
            System.out.println("  Customer: john.doe / customer123");
            System.out.println("  Customer: jane.smith / customer123");
            System.out.println("  Agent: agent.mike / agent123");
            System.out.println("  Agent: agent.sarah / agent123");
            System.out.println("===========================================\n");
        };
    }
}
