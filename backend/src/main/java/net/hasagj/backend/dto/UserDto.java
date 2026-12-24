package net.hasagj.backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.Locale;
import net.hasagj.backend.models.User;

public sealed interface UserDto {
    record CreateRequest(
            @NotBlank(message = "Username must not be blank")
                    @Size(min = 3, max = 30, message = "Username must be between 3 and 30 characters")
                    @Pattern(
                            regexp = "^[a-zA-Z0-9](?!.*__)[a-zA-Z0-9_]*[a-zA-Z0-9]$",
                            message =
                                    "Username may only contain letters, digits, and single underscores, and cannot start or end with an underscore")
                    String username,
            @NotBlank(message = "Display name must not be blank") @Size(max = 30, message = "30 characters maximum")
                    String displayName,
            @NotBlank(message = "Email must not be blank") @Email(message = "Email must be a valid email address")
                    String email,
            @NotBlank(message = "Password must not be blank")
                    @Size(min = 8, max = 72, message = "Password must be between 8 and 72 characters")
                    @Pattern(
                            regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)\\S+$",
                            message =
                                    "Password must contain at least one uppercase letter, one lowercase letter, and one digit, without spaces")
                    String rawPassword)
            implements UserDto {
        public CreateRequest {
            if (username != null) username = username.trim().toLowerCase(Locale.ROOT);
            if (displayName != null) displayName = displayName.trim();
            if (email != null) email = email.trim().toLowerCase(Locale.ROOT);
        }
    }

    record UpdateRequest(
            @Size(min = 3, max = 30, message = "Username must be between 3 and 30 characters")
                    @Pattern(
                            regexp = "^[a-zA-Z0-9](?!.*__)[a-zA-Z0-9_]*[a-zA-Z0-9]$",
                            message =
                                    "Username may only contain letters, digits, and single underscores, and cannot start or end with an underscore")
                    String username,
            @Size(max = 30, message = "30 characters maximum") String displayName,
            @Email(message = "Email must be a valid email address") String email,
            @Size(min = 8, max = 72, message = "Password must be between 8 and 72 characters")
                    @Pattern(
                            regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)\\S+$",
                            message =
                                    "Password must contain at least one uppercase letter, one lowercase letter, and one digit, without spaces")
                    String rawPassword)
            implements UserDto {
        public UpdateRequest {
            username = username == null || username.isBlank()
                    ? null
                    : username.trim().toLowerCase(Locale.ROOT);
            displayName = displayName == null || displayName.isBlank() ? null : displayName.trim();
            email = email == null || email.isBlank() ? null : email.trim().toLowerCase(Locale.ROOT);
            rawPassword = rawPassword == null || rawPassword.isBlank() ? null : rawPassword;
        }
    }

    record Response(
            Long id,
            String username,
            String displayName,
            String email,
            PhotoDto.SimpleResponse profileImage)
            implements UserDto {
        public static Response from(User user) {
            return new Response(
                    user.getId(),
                    user.getUsername(),
                    user.getDisplayName(),
                    user.getEmail(),
                    user.getProfileImage() != null ? PhotoDto.SimpleResponse.from(user.getProfileImage()) : null);
        }
    }

    record SimpleResponse(
            Long id,
            String username,
            String displayName,
            String email)
            implements UserDto {
        public static SimpleResponse from(User user) {
            return new SimpleResponse(
                    user.getId(),
                    user.getUsername(),
                    user.getDisplayName(),
                    user.getEmail());
        }
    }
}
