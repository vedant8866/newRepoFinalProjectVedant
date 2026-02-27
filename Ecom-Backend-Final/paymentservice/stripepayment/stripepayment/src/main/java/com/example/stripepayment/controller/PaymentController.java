package com.example.stripepayment.controller;

import com.example.stripepayment.service.PaymentEventProducer;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.param.PaymentIntentCreateParams;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/payments")
public class PaymentController {

	private final PaymentEventProducer paymentEventProducer;

	public PaymentController(PaymentEventProducer paymentEventProducer) {
		this.paymentEventProducer = paymentEventProducer;
	}

	@PostMapping("/create")
	public ResponseEntity<Map<String, String>> createPayment(@RequestBody Map<String, Object> data) throws StripeException {
	    Object amountObj = data.get("amount");
	    Long amount;
	    if (amountObj instanceof Number) {
	        amount = ((Number) amountObj).longValue();
	    } else if (amountObj instanceof String) {
	        amount = Long.parseLong((String) amountObj);
	    } else {
	        return ResponseEntity.badRequest().body(Map.of("error", "Invalid amount"));
	    }
	    String currency = "usd"; // fixed for now

	    PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
	        .setAmount(amount)
	        .setCurrency(currency)
	        .build();

	    PaymentIntent intent = PaymentIntent.create(params);
	    Map<String, String> response = new HashMap<>();
	    response.put("clientSecret", intent.getClientSecret());
	    return ResponseEntity.ok(response);
	}

	@PostMapping("/confirm")
	public ResponseEntity<Map<String, String>> confirmPayment(@RequestBody Map<String, Object> data) {
	    String paymentIntentId = (String) data.get("paymentIntentId");
	    String username = (String) data.get("username");
	    Object amountObj = data.get("amount");
	    Long amount = (amountObj instanceof Number) ? ((Number) amountObj).longValue() : 0L;
	    String currency = (String) data.getOrDefault("currency", "usd");

	    paymentEventProducer.sendPaymentEvent(paymentIntentId, username, amount, currency);

	    Map<String, String> response = new HashMap<>();
	    response.put("message", "Payment confirmed and event published");
	    return ResponseEntity.ok(response);
	}
}
