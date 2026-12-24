package net.hasagj.backend.exceptions.user;

import net.hasagj.backend.exceptions.ResourceNotFoundException;

public class UserNotFoundException extends ResourceNotFoundException {
    public UserNotFoundException(Long id) {
        super("User Not Found, ID: " + id);
    }
}
