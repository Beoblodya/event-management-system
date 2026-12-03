package com.example.eventmanagement.exceptions;

public class ParticipantEmailAlreadyExistsException extends RuntimeException {
    public ParticipantEmailAlreadyExistsException(String email) { super("Participant email already exists: " + email); }
}
