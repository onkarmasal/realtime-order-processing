package com.example.controller;

import com.example.model.Order;
import com.example.repository.OrderRepository;
import com.example.service.OrderProducer;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private static final Logger log = LoggerFactory.getLogger(OrderController.class);

    private final OrderRepository orderRepository;
    private final OrderProducer orderProducer;

    public OrderController(OrderRepository orderRepository, OrderProducer orderProducer) {
        this.orderRepository = orderRepository;
        this.orderProducer = orderProducer;
    }

    @PostMapping
    public ResponseEntity<?> createOrder(@Valid @RequestBody Order order) {
        try {
            log.info("Received Order from Frontend: {}", order);
            
            order.setStatus("PENDING");
            Order savedOrder = orderRepository.save(order);
            
            log.info("Order saved to DB with ID: {}", savedOrder.getId());
            
            orderProducer.publishOrder(savedOrder);
            log.info("Order published to Kafka successfully.");
            
            return ResponseEntity.ok(savedOrder);
        } catch (Exception e) {
            log.error("Error creating order: {}", e.getMessage(), e);
            return ResponseEntity.status(500).body("Failed to create order: " + e.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<List<Order>> getAllOrders() {
        return ResponseEntity.ok(orderRepository.findAll());
    }
}