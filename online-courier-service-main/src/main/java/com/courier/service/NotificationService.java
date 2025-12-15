package com.courier.service;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * Service for sending notifications asynchronously.
 * Uses @Async to handle notifications in background threads.
 */
@Service
public class NotificationService {

    /**
     * Send a booking confirmation email asynchronously.
     * @param userEmail the recipient email
     * @param shipmentId the shipment ID
     */
    @Async
    public void sendBookingConfirmation(String userEmail, Long shipmentId) {
        System.out.println("Preparing to send email for shipment: " + shipmentId 
                + " on thread: " + Thread.currentThread().getName());

        // Simulate email sending delay
        try {
            Thread.sleep(2000); // Simulate a 2-second delay
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Email sending interrupted for shipment: " + shipmentId);
        }

        System.out.println("Successfully sent email for shipment: " + shipmentId + " to " + userEmail);
    }

    /**
     * Send shipment status update notification.
     * @param userEmail the recipient email
     * @param shipmentId the shipment ID
     * @param status the new status
     */
    @Async
    public void sendStatusUpdate(String userEmail, Long shipmentId, String status) {
        System.out.println("Sending status update email for shipment: " + shipmentId 
                + " - Status: " + status);
        
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        System.out.println("Status update email sent to: " + userEmail);
    }
}
