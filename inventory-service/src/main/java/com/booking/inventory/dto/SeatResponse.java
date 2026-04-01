package com.booking.inventory.dto;

import com.booking.inventory.entity.SeatStatus;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SeatResponse {
    private Long seatId;
    private Long eventId;
    private String seatNumber;
    private Double price;
    private SeatStatus status;
    private String lockedBy;
}