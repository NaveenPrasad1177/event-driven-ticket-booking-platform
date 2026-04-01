package com.booking.payment_service.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class PaymentRequest {

    private String bookingId;
    private BigDecimal amount;
}