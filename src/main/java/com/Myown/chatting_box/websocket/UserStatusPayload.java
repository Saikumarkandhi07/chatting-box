package com.Myown.chatting_box.websocket;

import java.time.LocalDateTime;

public record UserStatusPayload(
        Long userId,
        boolean online,
        LocalDateTime lastSeen
) {}
