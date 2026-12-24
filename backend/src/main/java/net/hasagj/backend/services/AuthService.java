package net.hasagj.backend.services;

import net.hasagj.backend.dto.AuthDto;
import net.hasagj.backend.dto.UserDto;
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

    public AuthService(
            UserRepository userRepository,
            UserService userService,
            JwtService jwtService,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.userService = userService;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public AuthDto.TokenResponse register(UserDto.CreateRequest createRequest) {
        UserDto.SimpleResponse userData = userService.create(createRequest);
        String accessToken = jwtService.generateAccessToken(userData.id(), userData.username());
        String refreshToken = jwtService.generateRefreshToken(userData.id(), userData.username());
        return new AuthDto.TokenResponse(accessToken, refreshToken);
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
