package com.lifeline.bloodconnect.notification;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class LoggingSmsSender implements SmsSender {

    @Override
    public void send(String phone, String message) {
        // DEV ONLY: logging an OTP is a leak in production
        log.info("[DEV SMS] to={} message={}", phone, message);
    }
}