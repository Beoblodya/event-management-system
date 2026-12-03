package com.example.eventmanagement.exceptions;

public class DuplicateRegistrationException extends RuntimeException {
    public DuplicateRegistrationException(Long eventId, Long participantId) {
        super("Participant " + participantId + " is already registered for event " + eventId);
    }
}
