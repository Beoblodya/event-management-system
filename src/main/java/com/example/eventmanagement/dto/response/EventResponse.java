package com.example.eventmanagement.dto.response;

import com.example.eventmanagement.enums.EventStatus;

import java.time.LocalDateTime;
import java.util.List;

public record EventResponse(
    Long id,
    String name,
    String description,
    LocalDateTime startDate,
    LocalDateTime endDate,
    Integer capacity,
    EventStatus status,
    Long venueId,
    String venueName,
    List<TicketTypeResponse> ticketTypes
) {}
