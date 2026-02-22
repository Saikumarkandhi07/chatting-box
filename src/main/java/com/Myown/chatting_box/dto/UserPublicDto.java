package com.Myown.chatting_box.dto;

import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class UserPublicDto {

    private Long id;
    private String username;
    private String displayName;
    private String about;
    private String profileImage;
    private Boolean online;
    private LocalDateTime lastSeen;
}
