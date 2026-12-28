package net.hasagj.backend.controllers;

import jakarta.validation.Valid;
import net.hasagj.backend.dto.AuthDto;
import net.hasagj.backend.dto.PendingRegistration;
import net.hasagj.backend.dto.UserDto;
import net.hasagj.backend.services.AuthService;
import net.hasagj.backend.services.EmailService;
import net.hasagj.backend.services.RegistrationRedisService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void register(@Valid @RequestBody UserDto.CreateRequest request) {
        authService.initiateRegistration(request);
    }

    @PostMapping("/register/confirm")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthDto.TokenResponse confirm(@Valid @RequestBody AuthDto.VerifyRegistrationRequest verifyRegistrationRequest) {
        return authService.register(verifyRegistrationRequest);
    }

    @PostMapping("/register/resend")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void resend(@Valid @RequestBody AuthDto.ResendCodeRequest resendCodeRequest) {
        authService.resendVerificationCode(resendCodeRequest);
    }

    @PostMapping("/login")
    public AuthDto.TokenResponse login(@Valid @RequestBody AuthDto.LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/refresh")
    public AuthDto.TokenResponse refresh(@Valid @RequestBody AuthDto.RefreshRequest request) {
        return authService.refresh(request);
    }
}
