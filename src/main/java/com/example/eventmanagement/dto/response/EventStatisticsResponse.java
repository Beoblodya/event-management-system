package com.example.eventmanagement.dto.response;

import java.math.BigDecimal;

public record EventStatisticsResponse(
    Long eventId,
    String eventName,
    Integer capacity,
    long totalRegistrations,
    long confirmedRegistrations,
    long attendedRegistrations,
    long cancelledRegistrations,
    long freePlaces,
    BigDecimal totalRevenue,
    String currency
) {}
