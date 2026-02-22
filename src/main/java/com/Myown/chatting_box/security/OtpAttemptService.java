package com.Myown.chatting_box.security;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

import com.Myown.chatting_box.exception.BadRequestException;

@Component
public class OtpAttemptService {

    private static final int MAX_ATTEMPTS = 3;
    private static final int BLOCK_MINUTES = 10;

    private final Map<String, OtpAttempt> store = new ConcurrentHashMap<>();

    /* ================= CHECK BLOCK ================= */

    public void checkBlocked(String email) {

        OtpAttempt attempt = store.get(email);

        if (attempt == null) return;

        LocalDateTime blockedUntil = attempt.getBlockedUntil();

        if (blockedUntil != null) {

            if (blockedUntil.isAfter(LocalDateTime.now())) {

                long minutesLeft = Duration.between(
                        LocalDateTime.now(),
                        blockedUntil
                ).toMinutes();

                throw new BadRequestException(
                        "Too many OTP attempts. Try again after "
                        + minutesLeft + " minutes"
                );
            }

            // 🔥 Block expired → clean up
            store.remove(email);
        }
    }

    /* ================= RECORD FAILURE ================= */

    public void recordFailure(String email) {

        OtpAttempt attempt =
                store.computeIfAbsent(email, e -> new OtpAttempt());

        attempt.increment();

        if (attempt.getAttempts() >= MAX_ATTEMPTS) {

            attempt.blockForMinutes(BLOCK_MINUTES);
        }
    }

    /* ================= RESET ================= */

    public void reset(String email) {
        store.remove(email);
    }
}
