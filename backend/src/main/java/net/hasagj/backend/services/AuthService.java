package net.hasagj.backend.services;

import net.hasagj.backend.dto.AuthDto;
import net.hasagj.backend.dto.PendingRegistration;
import net.hasagj.backend.dto.UserDto;
import net.hasagj.backend.exceptions.user.UserAlreadyExistsException;
import net.hasagj.backend.exceptions.user.UserNotFoundException;
import net.hasagj.backend.models.User;
import net.hasagj.backend.repositories.UserRepository;
import net.hasagj.backend.util.TokenType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final UserService userService;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final RegistrationRedisService registrationService;

    public AuthService(
            UserRepository userRepository,
            UserService userService,
            JwtService jwtService,
            PasswordEncoder passwordEncoder, EmailService emailService, RegistrationRedisService registrationService) {
        this.userRepository = userRepository;
        this.userService = userService;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
        this.registrationService = registrationService;
    }

    @Transactional(readOnly = true)
    public void initiateRegistration(UserDto.CreateRequest createRequest) {
        if (userRepository.existsByUsername(createRequest.username())) {
            throw new UserAlreadyExistsException("Username must be unique");
        }
        if (userRepository.existsByEmail(createRequest.email())) {
            throw new UserAlreadyExistsException("This email is already in use");
        }
        String verificationCode = registrationService.savePendingRegistration(createRequest);
        emailService.sendVerificationCode(createRequest.email(), verificationCode);
    }

    @Transactional
    public AuthDto.TokenResponse register(AuthDto.VerifyRegistrationRequest registrationRequest) {
        PendingRegistration pendingRegistration =
                registrationService.verifyAndConsume(registrationRequest.email(), registrationRequest.code());
        UserDto.SimpleResponse userData = userService.createFromPending(pendingRegistration);
        String accessToken = jwtService.generateAccessToken(userData.id(), userData.username());
        String refreshToken = jwtService.generateRefreshToken(userData.id(), userData.username());
        return new AuthDto.TokenResponse(accessToken, refreshToken);
    }

    public void resendVerificationCode(AuthDto.ResendCodeRequest resendCodeRequest) {
        String verificationCode = registrationService.regenerateCode(resendCodeRequest.email());
        emailService.sendVerificationCode(resendCodeRequest.email(), verificationCode);
    }

    @Transactional
    public AuthDto.TokenResponse login(AuthDto.LoginRequest loginRequest) {
        User user = userRepository
                .findByUsernameOrEmail(loginRequest.login(), loginRequest.login())
                .orElseThrow(() -> new BadCredentialsException("Invalid login"));

        if (!passwordEncoder.matches(loginRequest.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid password");
        }

        String accessToken = jwtService.generateAccessToken(user.getId(), user.getUsername());
        String refreshToken = jwtService.generateRefreshToken(user.getId(), user.getUsername());
        return new AuthDto.TokenResponse(accessToken, refreshToken);
    }

    @Transactional(readOnly = true)
    public AuthDto.TokenResponse refresh(AuthDto.RefreshRequest refreshRequest) {
        String refreshToken = refreshRequest.refreshToken();
        if (!jwtService.isTokenValid(refreshToken, TokenType.REFRESH)) {
            throw new BadCredentialsException("Invalid or expired refresh token");
        }
        Long userId = jwtService.extractUserId(refreshToken);
        User user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException(userId));
        String accessToken = jwtService.generateAccessToken(user.getId(), user.getUsername());
        return new AuthDto.TokenResponse(accessToken, refreshToken);
    }
}
