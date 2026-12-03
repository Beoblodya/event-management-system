package com.example.eventmanagement.exceptions;

public class TicketTypeNotFoundException extends RuntimeException {
    public TicketTypeNotFoundException(Long id) { super("Ticket type not found: " + id); }
}
