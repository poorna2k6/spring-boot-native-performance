package com.example.orders.service;

import com.example.orders.model.Order;
import com.example.orders.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Order service demonstrating virtual thread benefits.
 * 
 * All methods in this service can safely make blocking calls
 * because they run on virtual threads, not platform threads.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final KafkaTemplate<String, Order> kafkaTemplate;

    private static final String ORDER_TOPIC = "orders";

    /**
     * Create a new order and publish to Kafka.
     * 
     * This method makes multiple blocking calls:
     * 1. Save to database (I/O)
     * 2. Publish to Kafka (network I/O)
     * 
     * With virtual threads, these blocking calls don't tie up platform threads.
     */
    @Transactional
    public Order createOrder(Order order) {
        log.info("Creating order for user: {}", order.getUserId());
        
        // Simulate some validation logic (blocking)
        simulateValidation();
        
        // Save to database (blocking I/O)
        Order savedOrder = orderRepository.save(order);
        
        // Publish to Kafka (network I/O)
        kafkaTemplate.send(ORDER_TOPIC, savedOrder.getId().toString(), savedOrder);
        
        log.info("Order created successfully: {}", savedOrder.getId());
        return savedOrder;
    }

    /**
     * Get order by ID with simulated external API call.
     */
    public Order getOrder(Long id) {
        // Simulate external service call (blocking)
        simulateExternalServiceCall();
        
        return orderRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Order not found: " + id));
    }

    /**
     * Get all orders for a user.
     */
    public List<Order> getUserOrders(String userId) {
        // Simulate permission check (blocking)
        simulatePermissionCheck();
        
        return orderRepository.findByUserId(userId);
    }

    /**
     * Get orders by status.
     */
    public List<Order> getOrdersByStatus(Order.OrderStatus status) {
        return orderRepository.findByStatus(status);
    }

    /**
     * Process order - update status.
     */
    @Transactional
    public Order processOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new RuntimeException("Order not found: " + orderId));
        
        // Simulate payment processing (blocking)
        simulatePaymentProcessing();
        
        order.setStatus(Order.OrderStatus.PROCESSING);
        order.setProcessedAt(LocalDateTime.now());
        
        return orderRepository.save(order);
    }

    /**
     * Confirm order.
     */
    @Transactional
    public Order confirmOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new RuntimeException("Order not found: " + orderId));
        
        // Simulate inventory check (blocking)
        simulateInventoryCheck();
        
        order.setStatus(Order.OrderStatus.CONFIRMED);
        
        return orderRepository.save(order);
    }

    // Simulation methods to represent blocking I/O operations
    
    private void simulateValidation() {
        try {
            Thread.sleep(10); // 10ms validation
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void simulateExternalServiceCall() {
        try {
            Thread.sleep(20); // 20ms external API call
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void simulatePermissionCheck() {
        try {
            Thread.sleep(5); // 5ms permission check
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void simulatePaymentProcessing() {
        try {
            Thread.sleep(50); // 50ms payment processing
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void simulateInventoryCheck() {
        try {
            Thread.sleep(30); // 30ms inventory check
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
