package com.lifeline.bloodconnect.service;

import com.lifeline.bloodconnect.entity.User;
import com.lifeline.bloodconnect.entity.enums.OtpPurpose;
import com.lifeline.bloodconnect.exception.InvalidOtpException;
import com.lifeline.bloodconnect.exception.TooManyRequestsException;
import com.lifeline.bloodconnect.notification.SmsSender;
import com.lifeline.bloodconnect.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

@Service
@RequiredArgsConstructor
public class OtpService {

    private final StringRedisTemplate redis;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final SmsSender smsSender;
    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${app.otp.ttl-minutes:5}")
    private long ttlMinutes;

    @Value("${app.otp.max-sends-per-hour:3}")
    private int maxSendsPerHour;

    @Value("${app.otp.resend-cooldown-seconds:60}")
    private long cooldownSeconds;

    @Value("${app.otp.max-attempts:5}")
    private int maxAttempts;

    // ------------------------------------------------------------------
    // Use-case 1: phone verification
    // ------------------------------------------------------------------

    public void sendOtp(String phone) {
        issue(OtpPurpose.PHONE_VERIFICATION, phone, user -> !user.isPhoneVerified());
    }

    @Transactional
    public void verifyOtp(String phone, String otp) {
        consume(OtpPurpose.PHONE_VERIFICATION, phone, otp);
        findUser(phone).setPhoneVerified(true);
    }

    // ------------------------------------------------------------------
    // Use-case 2: forgot / reset password
    // ------------------------------------------------------------------

    public void sendPasswordResetOtp(String phone) {
        issue(OtpPurpose.PASSWORD_RESET, phone, user -> true);
    }

    @Transactional
    public void resetPassword(String phone, String otp, String newPassword) {
        consume(OtpPurpose.PASSWORD_RESET, phone, otp);
        User user = findUser(phone);
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        user.setPhoneVerified(true);   // receiving the OTP proves they control this phone
    }

    // ------------------------------------------------------------------
    // Shared core
    // ------------------------------------------------------------------

    private void issue(OtpPurpose purpose, String phone, Predicate<User> eligible) {
        // Rate limits first, for ANY phone, so behaviour doesn't reveal who is registered
        Boolean cooldownFree = redis.opsForValue()
                .setIfAbsent(key(purpose, "cooldown", phone), "1", Duration.ofSeconds(cooldownSeconds));
        if (!Boolean.TRUE.equals(cooldownFree)) {
            throw new TooManyRequestsException("Please wait a moment before requesting another OTP.");
        }

        String sendsKey = key(purpose, "sends", phone);
        Long sends = redis.opsForValue().increment(sendsKey);
        if (sends != null && sends == 1) {
            redis.expire(sendsKey, Duration.ofHours(1));
        }
        if (sends != null && sends > maxSendsPerHour) {
            throw new TooManyRequestsException("Too many OTP requests. Please try again later.");
        }

        Optional<User> user = userRepository.findByPhone(phone);
        if (user.isEmpty() || !eligible.test(user.get())) {
            return;   // silent: same response as a real send
        }

        String otp = String.format("%06d", secureRandom.nextInt(1_000_000));
        redis.opsForValue().set(key(purpose, "code", phone),
                passwordEncoder.encode(otp), Duration.ofMinutes(ttlMinutes));
        redis.delete(key(purpose, "attempts", phone));

        smsSender.send(phone, message(purpose, otp));
    }

    private void consume(OtpPurpose purpose, String phone, String otp) {
        String attemptsKey = key(purpose, "attempts", phone);
        String codeKey = key(purpose, "code", phone);

        Long attempts = redis.opsForValue().increment(attemptsKey);
        if (attempts != null && attempts == 1) {
            redis.expire(attemptsKey, Duration.ofMinutes(ttlMinutes));
        }
        if (attempts != null && attempts > maxAttempts) {
            redis.delete(codeKey);
            throw new TooManyRequestsException("Too many wrong attempts. Please request a new OTP.");
        }

        String storedHash = redis.opsForValue().get(codeKey);
        if (storedHash == null || !passwordEncoder.matches(otp, storedHash)) {
            throw new InvalidOtpException();
        }

        redis.delete(List.of(codeKey, attemptsKey));   // one-time use
    }

    private User findUser(String phone) {
        return userRepository.findByPhone(phone).orElseThrow(InvalidOtpException::new);
    }

    // e.g. otp:password_reset:code:9876543210
    private String key(OtpPurpose purpose, String type, String phone) {
        return "otp:" + purpose.name().toLowerCase() + ":" + type + ":" + phone;
    }

    private String message(OtpPurpose purpose, String otp) {
        return switch (purpose) {
            case PHONE_VERIFICATION -> "Your Lifeline Blood Connect OTP is " + otp
                    + ". It is valid for " + ttlMinutes + " minutes.";
            case PASSWORD_RESET -> "Use OTP " + otp + " to reset your Lifeline password. Valid for "
                    + ttlMinutes + " minutes. Never share this code.";
        };
    }
}