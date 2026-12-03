package com.example.eventmanagement.exceptions;

public class EventCapacityExceededException extends RuntimeException {
    public EventCapacityExceededException(Long eventId) { super("Event capacity exceeded: " + eventId); }
    public EventCapacityExceededException(String message) { super(message); }
}
