package com.Myown.chatting_box.dto;

import lombok.Data;

@Data
public class RegisterRequest {

	public String username;
    public String email;
    public String mobile;
    public String password;
    public String confirmPassword;
}
