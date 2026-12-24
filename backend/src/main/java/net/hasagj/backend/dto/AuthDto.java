package net.hasagj.backend.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.Locale;

public class AuthDto {

    public record LoginRequest(
            @NotBlank(message = "Login (username or email) must not be blank") String login,
            @NotBlank(message = "Password must not be blank") String password) {
        public LoginRequest {
            if (login != null) login = login.trim().toLowerCase(Locale.ROOT);
        }
    }

    public record RefreshRequest(@NotBlank(message = "Refresh token must not be blank") String refreshToken) {}

    public record TokenResponse(String accessToken, String refreshToken) {}
}
