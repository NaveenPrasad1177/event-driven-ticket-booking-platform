package com.booking.booking_service.controller;

import com.booking.booking_service.dto.CreateBookingRequest;
import com.booking.booking_service.dto.UpdateBookingStatusRequest;
import com.booking.booking_service.entity.Booking;
import com.booking.booking_service.service.BookingService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    public ResponseEntity<?> createBooking(@RequestBody CreateBookingRequest request) {
        try {
            Booking booking = bookingService.createBooking(
                    request.getUserEmail(),
                    request.getEventId(),
                    request.getSeatId(),
                    request.getAmount()
            );
            return new ResponseEntity<>(booking, HttpStatus.CREATED);

        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/{bookingId}")
    public ResponseEntity<Booking> getBooking(@PathVariable String bookingId) {
        return ResponseEntity.ok(bookingService.getBooking(bookingId));
    }

    @PutMapping("/{bookingId}/status")
    public ResponseEntity<Booking> updateStatus(@PathVariable String bookingId,
                                                @RequestBody UpdateBookingStatusRequest request) {
        return ResponseEntity.ok(bookingService.updateBookingStatus(bookingId, request));
    }
}