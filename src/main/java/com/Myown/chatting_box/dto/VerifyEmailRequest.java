package com.Myown.chatting_box.dto;

import lombok.Data;

@Data
public class VerifyEmailRequest {

	private String email;
    private String code;
}
