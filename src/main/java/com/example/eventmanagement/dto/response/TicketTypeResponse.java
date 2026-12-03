package com.example.eventmanagement.dto.response;

import java.math.BigDecimal;

public record TicketTypeResponse(
    Long id,
    Long eventId,
    String name,
    BigDecimal price,
    Integer quantity
) {}
