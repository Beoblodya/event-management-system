package com.example.eventmanagement.exceptions;

public class TicketNotFoundException extends RuntimeException {
    public TicketNotFoundException(String code) { super("Ticket not found: " + code); }
}
