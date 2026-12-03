package com.example.eventmanagement.exceptions;

public class ParticipantNotFoundException extends RuntimeException {
    public ParticipantNotFoundException(Long id) { super("Participant not found: " + id); }
}
