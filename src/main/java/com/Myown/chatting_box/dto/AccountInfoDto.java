package com.Myown.chatting_box.dto;

import lombok.Data;

@Data
public class AccountInfoDto {
    private Long id;
    private String email;
    private String name;
    private String phone;
    private String profileImage;
}
