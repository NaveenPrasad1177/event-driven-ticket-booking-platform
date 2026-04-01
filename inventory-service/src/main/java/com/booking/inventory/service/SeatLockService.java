package com.booking.inventory.service;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class SeatLockService {

    private final RedisTemplate<String, String> redisTemplate;

    public SeatLockService(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void lockSeat(Long seatId, String userEmail) {

        String key = "seat:lock:" + seatId;

        // check if already locked
        Boolean exists = redisTemplate.hasKey(key);

        if (Boolean.TRUE.equals(exists)) {
            throw new RuntimeException("Seat already locked!");
        }

        // set lock with TTL (5 minutes)
        redisTemplate.opsForValue()
                .set(key, userEmail, Duration.ofMinutes(5));

        System.out.println("Seat locked in Redis: " + seatId);
    }
}