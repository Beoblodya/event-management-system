package com.example.eventmanagement.exceptions;

public class EventNotPublishedException extends RuntimeException {
    public EventNotPublishedException(Long id) { super("Event is not published: " + id); }
    public EventNotPublishedException(String message) { super(message); }
}
