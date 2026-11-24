package com.project.eventra.exceptions;

public class TicketNotFoundException extends EventraException {

    public TicketNotFoundException(String message) {
        super(message);
    }

    public TicketNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
