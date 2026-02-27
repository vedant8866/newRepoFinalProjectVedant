package com.ecom.authservice.service;

import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.ecom.authservice.dto.AuthEvent;
import com.ecom.authservice.models.User;

@Service
public class AuthEventProducer {

    private static final Logger logger = LoggerFactory.getLogger(AuthEventProducer.class);
    private static final String TOPIC = "auth-events";

    private final KafkaTemplate<String, AuthEvent> kafkaTemplate;

    public AuthEventProducer(KafkaTemplate<String, AuthEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendAuthEvent(User user, String eventType) {
        AuthEvent event = new AuthEvent(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                eventType,
                LocalDateTime.now()
        );

        kafkaTemplate.send(TOPIC, user.getUsername(), event)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        logger.info("Kafka event sent successfully: [{}] username={}, topic={}, partition={}, offset={}",
                                eventType, user.getUsername(),
                                result.getRecordMetadata().topic(),
                                result.getRecordMetadata().partition(),
                                result.getRecordMetadata().offset());
                    } else {
                        logger.error("Failed to send Kafka event: [{}] username={}, error={}",
                                eventType, user.getUsername(), ex.getMessage());
                    }
                });
    }
}
