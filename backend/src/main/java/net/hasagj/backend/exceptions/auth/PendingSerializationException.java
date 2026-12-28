package net.hasagj.backend.exceptions.auth;

import net.hasagj.backend.exceptions.BadStateException;

public class PendingSerializationException extends BadStateException {
    public PendingSerializationException() {
    super("Failed to serialize pending registration");
  }
    public PendingSerializationException(Exception e) {
        super("Failed to serialize pending registration", e);
    }
}
