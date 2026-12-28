package net.hasagj.backend.exceptions.auth;

import net.hasagj.backend.exceptions.BadStateException;

public class RegistrationSessionExpiredException extends BadStateException {
    public RegistrationSessionExpiredException() {
        super("Registration session expired or not found");
    }
}
