package com.project.eventra.exceptions;

public class TicketTypeNotFoundException extends EventraException {

    public TicketTypeNotFoundException(String message) {
        super(message);
    }

    public TicketTypeNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
