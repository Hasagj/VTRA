package net.hasagj.backend.exceptions;

public abstract class DataConflictException extends RuntimeException {
    public DataConflictException(String message) {
        super(message);
    }
}
