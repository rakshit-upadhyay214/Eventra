package com.project.eventra.exceptions;

public class QrCodeGenerationException extends EventraException {

    public QrCodeGenerationException(String message) {
        super(message);
    }

    public QrCodeGenerationException(String message, Throwable cause) {
        super(message, cause);
    }
}
