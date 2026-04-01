package com.booking.inventory.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LockSeatRequest {

    @NotBlank
    private String userEmail;
}