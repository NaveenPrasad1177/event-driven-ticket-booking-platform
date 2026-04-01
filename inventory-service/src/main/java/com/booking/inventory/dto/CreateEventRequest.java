package com.booking.inventory.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CreateEventRequest {

    @NotBlank
    private String eventName;

    @NotBlank
    private String venue;

    @NotNull
    @Future
    private LocalDateTime eventTime;
}