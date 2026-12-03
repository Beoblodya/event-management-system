package com.example.eventmanagement.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CreateTicketTypeRequest(
    @NotBlank @Size(max = 120) String name,
    @NotNull @DecimalMin("0.00") BigDecimal price,
    @NotNull @Positive Integer quantity
) {}
