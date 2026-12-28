package net.hasagj.backend.dto;

public record PendingRegistration(
        String username,
        String displayName,
        String email,
        String passwordHash,
        String codeHash
) { }
