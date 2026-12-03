package com.example.eventmanagement.utils;

import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class TicketCodeGenerator {

    /** The registration ID makes the code deterministic and unique under the DB identity sequence. */
    public String generate(Long eventId, Long registrationId) {
        if (eventId == null || registrationId == null) {
            throw new IllegalArgumentException("Event ID and registration ID are required");
        }
        return String.format(Locale.ROOT, "EVT-%d-%05d", eventId, registrationId);
    }
}
