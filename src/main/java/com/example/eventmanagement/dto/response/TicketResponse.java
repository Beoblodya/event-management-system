package com.example.eventmanagement.dto.response;

import java.time.LocalDateTime;

public record TicketResponse(
    Long id,
    String code,
    boolean used,
    LocalDateTime issuedAt,
    LocalDateTime usedAt,
    Long registrationId,
    Long eventId
) {}
