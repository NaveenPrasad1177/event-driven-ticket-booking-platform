package com.booking.booking_service.service;

import com.booking.booking_service.dto.UpdateBookingStatusRequest;
import com.booking.booking_service.entity.Booking;

import java.math.BigDecimal;

public interface BookingService {

    Booking createBooking(String userEmail,
                          String eventId,
                          String seatId,
                          BigDecimal amount);

    Booking getBooking(String bookingId);

    Booking updateBookingStatus(String bookingId,
                                UpdateBookingStatusRequest request);
    void confirmBooking(String bookingId);
    void failBooking(String bookingId);
}