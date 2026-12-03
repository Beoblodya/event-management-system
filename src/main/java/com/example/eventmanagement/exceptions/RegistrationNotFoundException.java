package com.example.eventmanagement.exceptions;

public class RegistrationNotFoundException extends RuntimeException {
    public RegistrationNotFoundException(Long id) { super("Registration not found: " + id); }
}
