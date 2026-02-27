package com.example.stripepayment.dto;

import java.io.Serializable;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

public class PaymentEvent implements Serializable {

    private String paymentIntentId;
    private String username;
    private Long amount;
    private String currency;
    private String eventType; // PAYMENT_SUCCESS

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime eventTimestamp;

    public PaymentEvent() {
    }

    public PaymentEvent(String paymentIntentId, String username, Long amount, String currency,
                        String eventType, LocalDateTime eventTimestamp) {
        this.paymentIntentId = paymentIntentId;
        this.username = username;
        this.amount = amount;
        this.currency = currency;
        this.eventType = eventType;
        this.eventTimestamp = eventTimestamp;
    }

    public String getPaymentIntentId() {
        return paymentIntentId;
    }

    public void setPaymentIntentId(String paymentIntentId) {
        this.paymentIntentId = paymentIntentId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public Long getAmount() {
        return amount;
    }

    public void setAmount(Long amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public LocalDateTime getEventTimestamp() {
        return eventTimestamp;
    }

    public void setEventTimestamp(LocalDateTime eventTimestamp) {
        this.eventTimestamp = eventTimestamp;
    }

    @Override
    public String toString() {
        return "PaymentEvent{" +
                "paymentIntentId='" + paymentIntentId + '\'' +
                ", username='" + username + '\'' +
                ", amount=" + amount +
                ", currency='" + currency + '\'' +
                ", eventType='" + eventType + '\'' +
                ", eventTimestamp=" + eventTimestamp +
                '}';
    }
}
