package net.hasagj.backend.exceptions.auth;

import net.hasagj.backend.exceptions.BadArgumentException;

public class InvalidVerificationCodeException extends BadArgumentException {
    public InvalidVerificationCodeException() {
        super("Invalid verification code");
    }
}
