package com.booking.common.event;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PaymentEvent {

    private String bookingId;
    private String status; // SUCCESS / FAILED
}