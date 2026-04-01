package com.booking.booking_service.service;

import com.booking.booking_service.dto.UpdateBookingStatusRequest;
import com.booking.booking_service.entity.Booking;
import com.booking.booking_service.entity.BookingStatus;
import com.booking.booking_service.repository.BookingRepository;
import org.springframework.stereotype.Service;
import com.booking.booking_service.client.InventoryClient;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.Optional;

@Service
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final InventoryClient inventoryClient;

    public BookingServiceImpl(BookingRepository bookingRepository,
                              InventoryClient inventoryClient) {
        this.bookingRepository = bookingRepository;
        this.inventoryClient = inventoryClient;
    }
    @Override
    public Booking createBooking(String userEmail,
                                 String eventId,
                                 String seatId,
                                 BigDecimal amount) {

        // STEP 1: Lock seat via inventory-service
        inventoryClient.lockSeat(
                Long.parseLong(eventId),
                Long.parseLong(seatId),
                userEmail
        );

        // STEP 2: Only if above succeeds → create booking
        Booking booking = new Booking();

        booking.setBookingId(UUID.randomUUID().toString());
        booking.setUserEmail(userEmail);
        booking.setEventId(eventId);
        booking.setSeatId(seatId);
        booking.setAmount(amount);

        booking.setStatus(BookingStatus.PENDING_PAYMENT);

        booking.setCreatedAt(LocalDateTime.now());
        booking.setUpdatedAt(LocalDateTime.now());

        return bookingRepository.save(booking);
    }

    @Override
    public Booking getBooking(String bookingId) {
        return bookingRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
    }

    @Override
    public Booking updateBookingStatus(String bookingId,
                                       UpdateBookingStatusRequest request) {

        Booking booking = bookingRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        booking.setStatus(request.getStatus());
        booking.setUpdatedAt(LocalDateTime.now());

        return bookingRepository.save(booking);
    }
    public void confirmBooking(String bookingId) {

        Booking booking = bookingRepository.findByBookingId(bookingId)
                .orElseThrow();

        booking.setStatus(BookingStatus.CONFIRMED);

        inventoryClient.confirmSeat(
                Long.parseLong(booking.getEventId()),
                booking.getSeatId()
        );

        bookingRepository.save(booking);
    }
    public void failBooking(String bookingId) {

        int retries = 5;

        while (retries-- > 0) {
            Optional<Booking> optional = bookingRepository.findByBookingId(bookingId);

            if (optional.isPresent()) {

                Booking booking = optional.get();

                booking.setStatus(BookingStatus.FAILED);

                inventoryClient.releaseSeat(
                        Long.parseLong(booking.getEventId()),
                        booking.getSeatId()
                );

                bookingRepository.save(booking);

                System.out.println("Booking FAILED after retry");
                return;
            }

            try {
                Thread.sleep(500); // wait 0.5 sec
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        throw new RuntimeException("Booking not found after retries");
    }
}