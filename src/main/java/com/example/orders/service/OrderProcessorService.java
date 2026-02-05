package com.example.orders.service;

import com.example.orders.model.Order;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

/**
 * Kafka consumer service that processes orders asynchronously.
 * 
 * This service runs on virtual threads (configured in KafkaConfig),
 * allowing it to handle thousands of concurrent messages efficiently.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OrderProcessorService {

    private final OrderService orderService;

    /**
     * Process order messages from Kafka.
     * 
     * This method runs on a virtual thread, so blocking operations
     * (like database calls) don't prevent other messages from being processed.
     */
    @KafkaListener(topics = "orders", groupId = "order-processor")
    public void processOrder(Order order) {
        log.info("Processing order from Kafka: {}", order.getId());
        
        try {
            // Simulate complex processing with multiple blocking calls
            validateOrder(order);
            checkInventory(order);
            processPayment(order);
            
            // Update order status
            orderService.processOrder(order.getId());
            
            log.info("Order processed successfully: {}", order.getId());
            
        } catch (Exception e) {
            log.error("Failed to process order: {}", order.getId(), e);
            // In production, you'd implement proper error handling and retry logic
        }
    }

    private void validateOrder(Order order) {
        // Simulate validation (blocking)
        try {
            Thread.sleep(15);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void checkInventory(Order order) {
        // Simulate inventory check (blocking)
        try {
            Thread.sleep(25);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void processPayment(Order order) {
        // Simulate payment processing (blocking)
        try {
            Thread.sleep(40);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
