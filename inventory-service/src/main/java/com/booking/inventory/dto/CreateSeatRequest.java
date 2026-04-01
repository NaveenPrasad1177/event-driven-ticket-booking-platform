package com.booking.inventory.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class CreateSeatRequest {

    @NotBlank
    private String seatNumber;

    @NotNull
    @Positive
    private Double price;
}