package com.example.service;

import com.example.model.Order;
import com.example.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class OrderConsumer {
    
    // ✅ Manual Logger
    private static final Logger log = LoggerFactory.getLogger(OrderConsumer.class);
    
    private final OrderRepository orderRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public OrderConsumer(OrderRepository orderRepository, SimpMessagingTemplate messagingTemplate) {
        this.orderRepository = orderRepository;
        this.messagingTemplate = messagingTemplate;
    }

    @KafkaListener(topics = "order-processing-topic", groupId = "order-group")
    public void processOrder(Order order) {
        log.info("📥 Kafka Consumer Received: ID={}, Customer={}, Item={}, Price={}", 
            order.getId(), order.getCustomerName(), order.getItem(), order.getPrice());
        
        try {
            log.info("⏳ Processing order {} (simulating background work)...", order.getId());
            Thread.sleep(3000);
            
            Optional<Order> dbOrder = orderRepository.findById(order.getId());
            
            if (dbOrder.isPresent()) {
                Order entity = dbOrder.get();
                entity.setStatus("PROCESSED");
                Order updated = orderRepository.save(entity);
                
                log.info("✅ Order {} marked as PROCESSED and saved to DB", updated.getId());
                messagingTemplate.convertAndSend("/topic/orders", updated);
                log.info("📡 WebSocket update sent for order {}", updated.getId());
                
            } else {
                log.warn("⚠️ Order ID {} not found in DB", order.getId());
            }
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("❌ Processing interrupted for order {}", order.getId(), e);
        } catch (Exception e) {
            log.error("❌ Unexpected error processing order {}", order.getId(), e);
        }
    }
}