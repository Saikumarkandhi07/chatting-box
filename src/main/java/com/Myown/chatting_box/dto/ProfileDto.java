package com.Myown.chatting_box.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProfileDto {

    private Long id;
    private String email;
    private String username;
    private String displayName;
    private String about;
    private String profileImage;
}
