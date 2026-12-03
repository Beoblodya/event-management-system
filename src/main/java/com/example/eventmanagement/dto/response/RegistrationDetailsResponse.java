package com.example.eventmanagement.dto.response;

import com.example.eventmanagement.enums.RegistrationStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record RegistrationDetailsResponse(
    Long id,
    Long eventId,
    String eventName,
    Long participantId,
    String participantName,
    String participantEmail,
    Long ticketTypeId,
    String ticketTypeName,
    RegistrationStatus status,
    BigDecimal priceAtRegistration,
    LocalDateTime createdAt,
    String ticketCode
) {}
