package com.example.eventmanagement.exceptions;

public class VenueNotFoundException extends RuntimeException {
    public VenueNotFoundException(Long id) { super("Venue not found: " + id); }
}
