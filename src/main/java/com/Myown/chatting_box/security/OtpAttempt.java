package com.Myown.chatting_box.security;

import java.time.LocalDateTime;

public class OtpAttempt {

    private int attempts;
    private LocalDateTime blockedUntil;

    public int getAttempts() {
        return attempts;
    }

    public void increment() {
        this.attempts++;
    }

    public LocalDateTime getBlockedUntil() {
        return blockedUntil;
    }

    public void blockForMinutes(int minutes) {
        this.blockedUntil = LocalDateTime.now().plusMinutes(minutes);
    }
}
