package com.example.eventmanagement.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record UpdateEventRequest(
    @NotBlank @Size(max = 200) String name,
    String description,
    @NotNull LocalDateTime startDate,
    @NotNull LocalDateTime endDate,
    @NotNull Long venueId,
    @NotNull @Positive Integer capacity
) {}
