package com.booking.booking_service.dto;

import com.booking.booking_service.entity.BookingStatus;

public class UpdateBookingStatusRequest {

    private BookingStatus status;

    public BookingStatus getStatus() {
        return status;
    }

    public void setStatus(BookingStatus status) {
        this.status = status;
    }
}