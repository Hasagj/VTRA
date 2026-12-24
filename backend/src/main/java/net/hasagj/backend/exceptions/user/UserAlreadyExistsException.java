package net.hasagj.backend.exceptions.user;

import net.hasagj.backend.exceptions.DataConflictException;

public class UserAlreadyExistsException extends DataConflictException {
    public UserAlreadyExistsException(String message) {
        super(message);
    }
}
