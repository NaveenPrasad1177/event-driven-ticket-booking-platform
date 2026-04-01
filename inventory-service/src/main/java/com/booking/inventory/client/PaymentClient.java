package com.booking.inventory.client;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class PaymentClient {

    private final RestTemplate restTemplate = new RestTemplate();

    public String processPayment(String bookingId, BigDecimal amount) {

        String url = "http://localhost:8084/api/payments";

        Map<String, Object> body = new HashMap<>();
        body.put("bookingId", bookingId);
        body.put("amount", amount);

        ResponseEntity<String> response =
                restTemplate.postForEntity(url, body, String.class);

        return response.getBody();
    }
}