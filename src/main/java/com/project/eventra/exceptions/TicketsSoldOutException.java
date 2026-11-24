package com.project.eventra.exceptions;

public class TicketsSoldOutException extends EventraException {

    public TicketsSoldOutException(String message) {
        super(message);
    }

    public TicketsSoldOutException(String message, Throwable cause) {
        super(message, cause);
    }
}
