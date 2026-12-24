package net.hasagj.backend.exceptions.user;

import net.hasagj.backend.exceptions.DataConflictException;

public class PasswordIsSameException extends DataConflictException {
    public PasswordIsSameException() {
        super("New password must be different from the old");
    }
}
