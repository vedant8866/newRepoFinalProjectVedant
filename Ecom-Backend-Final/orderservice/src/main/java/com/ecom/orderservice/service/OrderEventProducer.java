package com.ecom.orderservice.service;

import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import com.ecom.orderservice.dto.OrderEvent;
import com.ecom.orderservice.models.Order;

@Service
public class OrderEventProducer {

    private static final Logger logger = LoggerFactory.getLogger(OrderEventProducer.class);
    private static final String TOPIC = "order-events";

    private final KafkaTemplate<String, OrderEvent> kafkaTemplate;

    public OrderEventProducer(KafkaTemplate<String, OrderEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendOrderEvent(Order order, String eventType) {
        OrderEvent event = new OrderEvent(
                order.getId(),
                order.getUsername(),
                order.getProductId(),
                order.getCategory(),
                order.getQuantity(),
                order.getTotalPrice(),
                order.getOrderStatus(),
                order.getShippingStatus(),
                eventType,
                LocalDateTime.now()
        );

        kafkaTemplate.send(TOPIC, String.valueOf(order.getId()), event)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        logger.info("Kafka event sent successfully: [{}] orderId={}, topic={}, partition={}, offset={}",
                                eventType, order.getId(),
                                result.getRecordMetadata().topic(),
                                result.getRecordMetadata().partition(),
                                result.getRecordMetadata().offset());
                    } else {
                        logger.error("Failed to send Kafka event: [{}] orderId={}, error={}",
                                eventType, order.getId(), ex.getMessage());
                    }
                });
    }
}
