package com.example.eventmanagement.exceptions;

public class TicketAlreadyUsedException extends RuntimeException {
    public TicketAlreadyUsedException(String code) { super("Ticket has already been used: " + code); }
}
