package com.booking.inventory.service;

import com.booking.inventory.dto.CreateEventRequest;
import com.booking.inventory.dto.CreateSeatRequest;
import com.booking.inventory.dto.SeatResponse;
import com.booking.inventory.entity.Event;
import com.booking.inventory.entity.Seat;
import com.booking.inventory.entity.SeatStatus;
import com.booking.inventory.exception.BadRequestException;
import com.booking.inventory.exception.ResourceNotFoundException;
import com.booking.inventory.repository.EventRepository;
import com.booking.inventory.repository.SeatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.redis.core.RedisTemplate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;
@Service
@RequiredArgsConstructor
public class InventoryService {

    private final EventRepository eventRepository;
    private final SeatRepository seatRepository;
    private final RedisTemplate<String, String> redisTemplate;
//    public InventoryService(SeatRepository seatRepository,
//                            RedisTemplate<String, String> redisTemplate,
//                            EventRepository eventRepository) {
//        this.seatRepository = seatRepository;
//        this.redisTemplate = redisTemplate;
//        this.eventRepository = eventRepository;
//    }
    public Event createEvent(CreateEventRequest request) {
        Event event = Event.builder()
                .eventName(request.getEventName())
                .venue(request.getVenue())
                .eventTime(request.getEventTime())
                .build();

        return eventRepository.save(event);
    }

    public SeatResponse createSeat(Long eventId, CreateSeatRequest request) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + eventId));

        seatRepository.findByEventIdAndSeatNumber(eventId, request.getSeatNumber())
                .ifPresent(seat -> {
                    throw new BadRequestException("Seat already exists for this event");
                });

        Seat seat = Seat.builder()
                .seatNumber(request.getSeatNumber())
                .price(request.getPrice())
                .status(SeatStatus.AVAILABLE)
                .event(event)
                .build();

        Seat savedSeat = seatRepository.save(seat);
        return mapToSeatResponse(savedSeat);
    }

    public List<SeatResponse> getSeatsByEvent(Long eventId) {
        if (!eventRepository.existsById(eventId)) {
            throw new ResourceNotFoundException("Event not found with id: " + eventId);
        }

        return seatRepository.findByEventId(eventId)
                .stream()
                .map(this::mapToSeatResponse)
                .toList();
    }

    @Transactional
    public SeatResponse lockSeat(Long eventId, Long seatId, String userEmail) {

        Seat seat = seatRepository.findById(seatId)
                .orElseThrow(() -> new RuntimeException("Seat not found"));

        if (!seat.getEvent().getId().equals(eventId)) {
            throw new RuntimeException("Invalid event");
        }

        String key = "seat:lock:" + seatId;

        // ATOMIC LOCK
        Boolean success = redisTemplate.opsForValue()
                .setIfAbsent(key, userEmail, 5, TimeUnit.MINUTES);

        if (Boolean.FALSE.equals(success)) {
            throw new RuntimeException("Seat already locked by another user");
        }

        // Only ONE user reaches here

        seat.setStatus(SeatStatus.LOCKED);
        seat.setLockedBy(userEmail);
        seat.setLockedUntil(LocalDateTime.now().plusMinutes(5));

        seatRepository.save(seat);

        System.out.println("Seat locked (atomic): " + seatId);

        return mapToSeatResponse(seat);
    }

//    @Transactional
//    public SeatResponse lockSeat(Long eventId, Long seatId, String userEmail) {
//
//        Seat seat = seatRepository.findById(seatId)
//                .orElseThrow(() -> new RuntimeException("Seat not found"));
//
//        if (!seat.getEvent().getId().equals(eventId)) {
//            throw new RuntimeException("Invalid event");
//        }
//
//        String key = "seat:lock:" + seatId;
//
//        // STEP 1: CHECK REDIS
//        Boolean isLockedInRedis = redisTemplate.hasKey(key);
//
//        // STEP 2: IF DB says LOCKED but Redis says NOT → FIX DB
//        if (seat.getStatus() == SeatStatus.LOCKED && !isLockedInRedis) {
//            seat.setStatus(SeatStatus.AVAILABLE);
//            seat.setLockedBy(null);
//            seat.setLockedUntil(null);
//        }
//
//        // STEP 3: NOW CHECK AGAIN
//        if (seat.getStatus() == SeatStatus.LOCKED) {
//            throw new RuntimeException("Seat already locked");
//        }
//
//        if (seat.getStatus() == SeatStatus.SOLD) {
//            throw new RuntimeException("Seat already sold");
//        }
//
//        // STEP 4: LOCK IN REDIS (TTL)
//        redisTemplate.opsForValue().set(key, userEmail, 5, TimeUnit.MINUTES);
//
//        // STEP 5: UPDATE DB
//        seat.setStatus(SeatStatus.LOCKED);
//        seat.setLockedBy(userEmail);
//        seat.setLockedUntil(LocalDateTime.now().plusMinutes(5));
//
//        seatRepository.save(seat);
//
//        System.out.println("Seat locked in Redis: " + seatId);
//
//        return mapToSeatResponse(seat);
//    }

//    @Transactional
//    public SeatResponse confirmSeat(Long eventId, Long seatId) {
//
//        Seat seat = seatRepository.findById(seatId)
//                .orElseThrow(() -> new ResourceNotFoundException("Seat not found"));
//
//        if (!seat.getEvent().getId().equals(eventId)) {
//            throw new BadRequestException("Seat does not belong to event");
//        }
//
//        String key = "seat:lock:" + seatId;
//
//        // CHECK REDIS LOCK EXISTS
//        Boolean locked = redisTemplate.hasKey(key);
//
//        if (!Boolean.TRUE.equals(locked)) {
//            throw new BadRequestException("Seat lock expired or not found");
//        }
//
//        // mark SOLD in DB
//        seat.setStatus(SeatStatus.SOLD);
//
//        // clear DB lock fields (optional)
//        seat.setLockedBy(null);
//        seat.setLockedUntil(null);
//
//        // REMOVE REDIS LOCK
//        redisTemplate.delete(key);
//
//        return mapToSeatResponse(seatRepository.save(seat));
//    }
//    @Transactional
//    public SeatResponse releaseSeat(Long eventId, Long seatId) {
//
//        Seat seat = seatRepository.findById(seatId)
//                .orElseThrow(() -> new ResourceNotFoundException("Seat not found"));
//
//        if (!seat.getEvent().getId().equals(eventId)) {
//            throw new BadRequestException("Seat does not belong to event");
//        }
//
//        if (seat.getStatus() == SeatStatus.SOLD) {
//            throw new BadRequestException("Sold seat cannot be released");
//        }
//
//        // mark AVAILABLE
//        seat.setStatus(SeatStatus.AVAILABLE);
//
//        // REMOVE REDIS LOCK
//        redisTemplate.delete("seat:lock:" + seatId);
//
//        return mapToSeatResponse(seatRepository.save(seat));
//    }

    @Transactional
    public SeatResponse confirmSeat(Long eventId, Long seatId) {

        Seat seat = seatRepository.findById(seatId)
                .orElseThrow();

        String key = "seat:lock:" + seatId;

        // DELETE REDIS LOCK
        redisTemplate.delete(key);

        seat.setStatus(SeatStatus.SOLD);
        seat.setLockedBy(null);
        seat.setLockedUntil(null);

        return mapToSeatResponse(seatRepository.save(seat));
    }
    @Transactional
    public SeatResponse releaseSeat(Long eventId, Long seatId) {

        Seat seat = seatRepository.findById(seatId)
                .orElseThrow();

        String key = "seat:lock:" + seatId;

        // DELETE REDIS LOCK
        redisTemplate.delete(key);

        seat.setStatus(SeatStatus.AVAILABLE);
        seat.setLockedBy(null);
        seat.setLockedUntil(null);

        return mapToSeatResponse(seatRepository.save(seat));
    }
    private SeatResponse mapToSeatResponse(Seat seat) {
        return SeatResponse.builder()
                .seatId(seat.getId())
                .eventId(seat.getEvent().getId())
                .seatNumber(seat.getSeatNumber())
                .price(seat.getPrice())
                .status(seat.getStatus())
                .lockedBy(seat.getLockedBy())
                .build();
    }
}