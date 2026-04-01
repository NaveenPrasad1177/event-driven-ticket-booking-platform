package com.booking.payment_service.service;

import com.booking.payment_service.dto.PaymentRequest;
import com.booking.payment_service.entity.Payment;
import com.booking.payment_service.entity.PaymentStatus;
import com.booking.payment_service.repository.PaymentRepository;
import com.booking.common.event.PaymentEvent;
import com.booking.payment_service.kafka.PaymentProducer;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final PaymentProducer paymentProducer;

    public PaymentService(PaymentRepository paymentRepository,
                          PaymentProducer paymentProducer) {
        this.paymentRepository = paymentRepository;
        this.paymentProducer = paymentProducer;
    }
    public Payment processPayment(PaymentRequest request) {

        Payment payment = new Payment();

        payment.setPaymentId(UUID.randomUUID().toString());
        payment.setBookingId(request.getBookingId());
        payment.setAmount(request.getAmount());

        boolean success = Math.random() > 0.2;

        if (success) {
            payment.setStatus(PaymentStatus.SUCCESS);
        } else {
            payment.setStatus(PaymentStatus.FAILED);
        }

        payment.setCreatedAt(LocalDateTime.now());

        Payment savedPayment = paymentRepository.save(payment);

        // Kafka Event
        PaymentEvent event = new PaymentEvent();
        event.setBookingId(savedPayment.getBookingId());
        event.setStatus(savedPayment.getStatus().name());

        paymentProducer.sendPaymentEvent(event);

        return savedPayment;
    }
}