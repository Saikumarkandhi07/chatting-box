package com.Myown.chatting_box.dto;

import java.time.LocalDateTime;

public record UserStatusDto(
        boolean online,
        LocalDateTime lastSeen
) {}
