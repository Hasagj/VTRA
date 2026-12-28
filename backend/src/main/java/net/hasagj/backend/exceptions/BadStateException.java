package net.hasagj.backend.exceptions;

public abstract class BadStateException extends IllegalStateException {
    public BadStateException(String message) {
        super(message);
    }
    public BadStateException(String message, Exception e) {
        super(message, e);
    }
}
