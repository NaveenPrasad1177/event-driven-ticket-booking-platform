package com.booking.booking_service.kafka;

import com.booking.booking_service.dto.UpdateBookingStatusRequest;
import com.booking.booking_service.entity.BookingStatus;
import com.booking.booking_service.service.BookingService;
import com.booking.common.event.PaymentEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class PaymentConsumer {

    private final BookingService bookingService;

    public PaymentConsumer(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @KafkaListener(topics = "payment-events", groupId = "booking-group")
    public void consume(PaymentEvent event) {
        try {
            System.out.println("Received Event: " + event);

            UpdateBookingStatusRequest request = new UpdateBookingStatusRequest();

            if ("SUCCESS".equals(event.getStatus())) {
                request.setStatus(BookingStatus.CONFIRMED);

                bookingService.confirmBooking(event.getBookingId());

                System.out.println("Booking CONFIRMED");

            } else {
                request.setStatus(BookingStatus.FAILED);

                bookingService.failBooking(event.getBookingId());

                System.out.println("Booking FAILED");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

    }
}