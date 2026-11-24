package com.project.eventra.exceptions;

public class QrCodeNotFoundException extends EventraException {

    public QrCodeNotFoundException(String message) {
        super(message);
    }

    public QrCodeNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
