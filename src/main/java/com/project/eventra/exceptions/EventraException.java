package com.project.eventra.exceptions;

/**
 * Base class for all application-specific exceptions.
 */
public class EventraException extends RuntimeException {

    public EventraException(String message) {
        super(message);
    }

    public EventraException(String message, Throwable cause) {
        super(message, cause);
    }
}
