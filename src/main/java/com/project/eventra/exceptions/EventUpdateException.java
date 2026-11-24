package com.project.eventra.exceptions;

public class EventUpdateException extends EventraException {

    public EventUpdateException(String message) {
        super(message);
    }

    public EventUpdateException(String message, Throwable cause) {
        super(message, cause);
    }
}
