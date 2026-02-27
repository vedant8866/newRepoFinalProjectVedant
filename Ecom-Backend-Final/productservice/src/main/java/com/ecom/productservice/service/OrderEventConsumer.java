package com.ecom.productservice.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import com.ecom.productservice.dto.OrderEvent;

@Service
public class OrderEventConsumer {

    private static final Logger logger = LoggerFactory.getLogger(OrderEventConsumer.class);

    @KafkaListener(topics = "order-events", groupId = "product-service-group")
    public void consumeOrderEvent(OrderEvent event) {
        logger.info("===== Kafka Event Received =====");
        logger.info("Event Type  : {}", event.getEventType());
        logger.info("Order ID    : {}", event.getOrderId());
        logger.info("Username    : {}", event.getUsername());
        logger.info("Product ID  : {}", event.getProductId());
        logger.info("Category    : {}", event.getCategory());
        logger.info("Quantity    : {}", event.getQuantity());
        logger.info("Total Price : {}", event.getTotalPrice());
        logger.info("Order Status: {}", event.getOrderStatus());
        logger.info("Ship Status : {}", event.getShippingStatus());
        logger.info("Timestamp   : {}", event.getEventTimestamp());
        logger.info("================================");
    }
}
