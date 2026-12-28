package net.hasagj.backend.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import net.hasagj.backend.dto.PendingRegistration;
import net.hasagj.backend.dto.UserDto;
import net.hasagj.backend.exceptions.auth.InvalidVerificationCodeException;
import net.hasagj.backend.exceptions.auth.PendingSerializationException;
import net.hasagj.backend.exceptions.auth.RegistrationSessionExpiredException;
import net.hasagj.backend.exceptions.auth.VerificationCodeCooldownException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Duration;

@Service
public class RegistrationRedisService {
    private static final Duration PENDING_TTL = Duration.ofMinutes(15);
    private static final Duration RESEND_COOLDOWN = Duration.ofSeconds(60);
    private static final int MAX_ATTEMPTS = 10;

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final PasswordEncoder passwordEncoder;
    private final SecureRandom secureRandom = new SecureRandom();

    public RegistrationRedisService(StringRedisTemplate redisTemplate, ObjectMapper objectMapper, PasswordEncoder passwordEncoder) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
        this.passwordEncoder = passwordEncoder;
    }

    public String savePendingRegistration(UserDto.CreateRequest createRequest) {
        this.checkCooldown(createRequest.email());

        String rawCode = this.generateCode();
        PendingRegistration pendingRegistration = new PendingRegistration(
                createRequest.username(),
                createRequest.displayName(),
                createRequest.email(),
                passwordEncoder.encode(createRequest.rawPassword()),
                passwordEncoder.encode(rawCode)
        );

        this.saveToRedis(createRequest.email(), pendingRegistration);
        return rawCode;

    }

    public String regenerateCode(String email) {
        this.checkCooldown(email);
        PendingRegistration existingPending = this.getPending(email);

        String newRawCode = this.generateCode();
        PendingRegistration updatedPending = new PendingRegistration(
                existingPending.username(),
                existingPending.displayName(),
                existingPending.email(),
                existingPending.passwordHash(),
                passwordEncoder.encode(newRawCode)
        );
        this.saveToRedis(email, updatedPending);
        return newRawCode;
    }

    public PendingRegistration verifyAndConsume(String email, String rawCode) {
        PendingRegistration pending = getPending(email);
        String attemptsKey = "reg:attempts:" + email;

        Long attempts = redisTemplate.opsForValue().increment(attemptsKey);
        if (attempts != null && attempts == 1) {
            redisTemplate.expire(attemptsKey, PENDING_TTL);
        }
        if (attempts != null && attempts > MAX_ATTEMPTS) {
            deletePending(email);
            throw new RegistrationSessionExpiredException();
        }

        if (!passwordEncoder.matches(rawCode, pending.codeHash())) {
            throw new InvalidVerificationCodeException();
        }

        deletePending(email);
        return pending;
    }

    private PendingRegistration getPending(String email) {
        String json = redisTemplate.opsForValue().get("reg:pending:" + email);
        if (json == null) {
            throw new RegistrationSessionExpiredException();
        }

        try {
            return objectMapper.readValue(json, PendingRegistration.class);
        } catch (JsonProcessingException e) {
            throw new PendingSerializationException(e);
        }
    }

    private void saveToRedis(String email, PendingRegistration pendingRegistration) {
        try {
            String json = objectMapper.writeValueAsString(pendingRegistration);
            redisTemplate.opsForValue().set("reg:pending:" + email, json, PENDING_TTL);
            redisTemplate.delete("reg:attempts:" + email);
            redisTemplate.opsForValue().set("reg:cooldown:" + email, "1", RESEND_COOLDOWN);
        } catch (JsonProcessingException e) {
            throw new PendingSerializationException(e);
        }
    }

    private void deletePending(String email) {
        redisTemplate.delete("reg:pending:" + email);
        redisTemplate.delete("reg:attempts:" + email);
        redisTemplate.delete("reg:cooldown:" + email);
    }

    private void checkCooldown(String email) {
        if (Boolean.TRUE.equals(redisTemplate.hasKey("reg:cooldown:" + email))) {
            throw new VerificationCodeCooldownException("Please wait 60 seconds before requesting a new code");
        }
    }

    private String generateCode() {
        return String.format("%06d", secureRandom.nextInt(1_000_000));
    }
}
