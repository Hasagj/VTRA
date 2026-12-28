package net.hasagj.backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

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

    public record VerifyRegistrationRequest(
            @NotBlank @Email String email,
            @NotBlank @Pattern(regexp = "^\\d{6}$", message = "Code must be 6 digits") String code
    ) {
        public VerifyRegistrationRequest {
            if (email != null) email = email.trim().toLowerCase(java.util.Locale.ROOT);
            if (code != null) code = code.trim();
        }
    }

    public record ResendCodeRequest(
            @NotBlank @Email String email
    ) {
        public ResendCodeRequest {
            if (email != null) email = email.trim().toLowerCase(java.util.Locale.ROOT);
        }
    }

}
