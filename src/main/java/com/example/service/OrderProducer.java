package com.example.service;

import com.example.model.Order;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
public class OrderProducer {
    
    // ✅ Manual Logger
    private static final Logger log = LoggerFactory.getLogger(OrderProducer.class);
    private static final String TOPIC_NAME = "order-processing-topic";
    
    private final KafkaTemplate<String, Order> kafkaTemplate;

    public OrderProducer(KafkaTemplate<String, Order> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishOrder(Order order) {
        log.info("📤 Publishing order {} to Kafka topic {}", order.getId(), TOPIC_NAME);
        log.debug("Order details: customer={}, item={}, price={}", 
            order.getCustomerName(), order.getItem(), order.getPrice());
        
        CompletableFuture<SendResult<String, Order>> future = kafkaTemplate.send(TOPIC_NAME, order);
        
        future.whenComplete((result, ex) -> {
            if (ex == null) {
                log.info("✅ Order {} sent successfully to partition {} at offset {}", 
                    order.getId(), 
                    result.getRecordMetadata().partition(), 
                    result.getRecordMetadata().offset());
            } else {
                log.error("❌ Failed to send order {} to Kafka: {}", order.getId(), ex.getMessage(), ex);
            }
        });
    }
}