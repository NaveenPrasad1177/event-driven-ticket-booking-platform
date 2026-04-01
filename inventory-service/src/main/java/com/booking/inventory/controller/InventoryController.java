package com.booking.inventory.controller;

import com.booking.inventory.dto.CreateEventRequest;
import com.booking.inventory.dto.CreateSeatRequest;
import com.booking.inventory.dto.LockSeatRequest;
import com.booking.inventory.dto.SeatResponse;
import com.booking.inventory.entity.Event;
import com.booking.inventory.service.InventoryService;
import com.booking.inventory.service.SeatLockService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;
    private final SeatLockService seatLockService;

    @PostMapping("/events")
    public ResponseEntity<Event> createEvent(@Valid @RequestBody CreateEventRequest request) {
        return new ResponseEntity<>(inventoryService.createEvent(request), HttpStatus.CREATED);
    }

    @PostMapping("/events/{eventId}/seats")
    public ResponseEntity<SeatResponse> createSeat(
            @PathVariable Long eventId,
            @Valid @RequestBody CreateSeatRequest request) {
        return new ResponseEntity<>(inventoryService.createSeat(eventId, request), HttpStatus.CREATED);
    }

    @GetMapping("/events/{eventId}/seats")
    public ResponseEntity<List<SeatResponse>> getSeats(@PathVariable Long eventId) {
        return ResponseEntity.ok(inventoryService.getSeatsByEvent(eventId));
    }

//    @PutMapping("/events/{eventId}/seats/{seatId}/lock")
//    public ResponseEntity<SeatResponse> lockSeat(
//            @PathVariable Long eventId,
//            @PathVariable Long seatId,
//            @Valid @RequestBody LockSeatRequest request) {
//        return ResponseEntity.ok(inventoryService.lockSeat(eventId, seatId, request.getUserEmail()));
//    }

    @PutMapping("/events/{eventId}/seats/{seatId}/lock")
    public ResponseEntity<?> lockSeat(
            @PathVariable Long eventId,
            @PathVariable Long seatId,
            @RequestBody Map<String, String> request
    ) {
        seatLockService.lockSeat(seatId, request.get("userEmail"));
        return ResponseEntity.ok("Seat locked");
    }

    @PutMapping("/events/{eventId}/seats/{seatId}/confirm")
    public ResponseEntity<SeatResponse> confirmSeat(
            @PathVariable Long eventId,
            @PathVariable Long seatId) {
        return ResponseEntity.ok(inventoryService.confirmSeat(eventId, seatId));
    }

    @PutMapping("/events/{eventId}/seats/{seatId}/release")
    public ResponseEntity<SeatResponse> releaseSeat(
            @PathVariable Long eventId,
            @PathVariable Long seatId) {
        return ResponseEntity.ok(inventoryService.releaseSeat(eventId, seatId));
    }
}