package com.example.eventmanagement.dto.response;

import com.example.eventmanagement.enums.RegistrationStatus;

public record RegistrationResponse(
    Long registrationId,
    Long eventId,
    String ticketCode,
    RegistrationStatus status
) {}
