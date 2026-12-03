package com.example.eventmanagement.dto.response;

public record TicketCheckInResponse(
    boolean valid,
    String message,
    TicketResponse ticket
) {}
