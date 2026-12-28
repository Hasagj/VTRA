package net.hasagj.backend.exceptions.auth;

import net.hasagj.backend.exceptions.BadStateException;

public class VerificationCodeCooldownException extends BadStateException {
    public VerificationCodeCooldownException(String message) {
        super(message);
    }
}
