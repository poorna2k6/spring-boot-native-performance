package com.example.orders.controller;

import com.example.orders.model.Order;
import com.example.orders.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST API controller for order operations.
 * 
 * All HTTP requests are handled by virtual threads (configured in VirtualThreadConfig),
 * enabling the application to handle thousands of concurrent requests efficiently.
 */
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Slf4j
public class OrderController {

    private final OrderService orderService;

    /**
     * Create a new order.
     */
    @PostMapping
    public ResponseEntity<Order> createOrder(@Valid @RequestBody Order order) {
        log.info("Received request to create order for user: {}", order.getUserId());
        Order createdOrder = orderService.createOrder(order);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdOrder);
    }

    /**
     * Get order by ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrder(@PathVariable Long id) {
        log.info("Received request to get order: {}", id);
        Order order = orderService.getOrder(id);
        return ResponseEntity.ok(order);
    }

    /**
     * Get all orders for a user.
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Order>> getUserOrders(@PathVariable String userId) {
        log.info("Received request to get orders for user: {}", userId);
        List<Order> orders = orderService.getUserOrders(userId);
        return ResponseEntity.ok(orders);
    }

    /**
     * Get orders by status.
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Order>> getOrdersByStatus(@PathVariable Order.OrderStatus status) {
        log.info("Received request to get orders with status: {}", status);
        List<Order> orders = orderService.getOrdersByStatus(status);
        return ResponseEntity.ok(orders);
    }

    /**
     * Process an order.
     */
    @PutMapping("/{id}/process")
    public ResponseEntity<Order> processOrder(@PathVariable Long id) {
        log.info("Received request to process order: {}", id);
        Order order = orderService.processOrder(id);
        return ResponseEntity.ok(order);
    }

    /**
     * Confirm an order.
     */
    @PutMapping("/{id}/confirm")
    public ResponseEntity<Order> confirmOrder(@PathVariable Long id) {
        log.info("Received request to confirm order: {}", id);
        Order order = orderService.confirmOrder(id);
        return ResponseEntity.ok(order);
    }

    /**
     * Health check endpoint that also reports virtual thread usage.
     */
    @GetMapping("/health")
    public ResponseEntity<HealthStatus> health() {
        long virtualThreadCount = Thread.getAllStackTraces().keySet().stream()
            .filter(Thread::isVirtual)
            .count();
        
        Runtime runtime = Runtime.getRuntime();
        long usedMemory = (runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024);
        
        HealthStatus status = new HealthStatus(
            "UP",
            virtualThreadCount,
            usedMemory,
            runtime.availableProcessors()
        );
        
        return ResponseEntity.ok(status);
    }

    record HealthStatus(
        String status,
        long virtualThreadCount,
        long memoryUsedMB,
        int availableProcessors
    ) {}
}
