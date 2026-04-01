package com.booking.booking_service.client;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class InventoryClient {

    private final RestTemplateBuilder restTemplateBuilder;

    public void confirmSeat(Long eventId, String seatNumber) {

        RestTemplate restTemplate = restTemplateBuilder.build();

        String url = "http://localhost:8083/api/inventory/events/"
                + eventId + "/seats/" + seatNumber + "/confirm";

        try {
            restTemplate.put(url, null);
        } catch (Exception ex) {
            throw new RuntimeException("Failed to confirm seat");
        }
    }

    public void releaseSeat(Long eventId, String seatNumber) {

        RestTemplate restTemplate = restTemplateBuilder.build();

        String url = "http://localhost:8083/api/inventory/events/"
                + eventId + "/seats/" + seatNumber + "/release";

        try {
            restTemplate.put(url, null);
        } catch (Exception ex) {
            throw new RuntimeException("Failed to release seat");
        }
    }

    public void lockSeat(Long eventId, Long seatId, String userEmail) {

        RestTemplate restTemplate = restTemplateBuilder
                .setConnectTimeout(Duration.ofSeconds(5))
                .setReadTimeout(Duration.ofSeconds(5))
                .build();

        String url = "http://localhost:8083/api/inventory/events/"
                + eventId + "/seats/" + seatId + "/lock";

        Map<String, String> body = new HashMap<>();
        body.put("userEmail", userEmail);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, String>> request = new HttpEntity<>(body, headers);

        try {
            restTemplate.exchange(url, HttpMethod.PUT, request, String.class);

        } catch (HttpStatusCodeException ex) {

            // VERY IMPORTANT FOR DEBUG
            System.out.println("Inventory ERROR RESPONSE: " + ex.getResponseBodyAsString());

            // RETURN CLEAN BUSINESS ERROR (NOT 500)
            throw new IllegalStateException("Seat not available");

        } catch (Exception ex) {

            System.out.println("Inventory SERVICE DOWN");

            throw new IllegalStateException("Inventory service unavailable");
        }
    }
}