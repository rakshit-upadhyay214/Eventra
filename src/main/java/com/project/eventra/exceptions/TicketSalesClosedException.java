package com.project.eventra.exceptions;

public class TicketSalesClosedException extends EventraException {

    public TicketSalesClosedException(String message) {
        super(message);
    }

    public TicketSalesClosedException(String message, Throwable cause) {
        super(message, cause);
    }
}
