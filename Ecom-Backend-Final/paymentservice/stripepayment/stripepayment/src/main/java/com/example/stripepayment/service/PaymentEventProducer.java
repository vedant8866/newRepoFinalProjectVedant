package com.example.stripepayment.service;

import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.example.stripepayment.dto.PaymentEvent;

@Service
public class PaymentEventProducer {

    private static final Logger logger = LoggerFactory.getLogger(PaymentEventProducer.class);
    private static final String TOPIC = "payment-events";

    private final KafkaTemplate<String, PaymentEvent> kafkaTemplate;

    public PaymentEventProducer(KafkaTemplate<String, PaymentEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendPaymentEvent(String paymentIntentId, String username, Long amount, String currency) {
        PaymentEvent event = new PaymentEvent(
                paymentIntentId,
                username,
                amount,
                currency,
                "PAYMENT_SUCCESS",
                LocalDateTime.now()
        );

        kafkaTemplate.send(TOPIC, paymentIntentId, event)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        logger.info("Kafka event sent successfully: [PAYMENT_SUCCESS] username={}, amount={}, topic={}, partition={}, offset={}",
                                username, amount,
                                result.getRecordMetadata().topic(),
                                result.getRecordMetadata().partition(),
                                result.getRecordMetadata().offset());
                    } else {
                        logger.error("Failed to send Kafka event: [PAYMENT_SUCCESS] username={}, error={}",
                                username, ex.getMessage());
                    }
                });
    }
}
