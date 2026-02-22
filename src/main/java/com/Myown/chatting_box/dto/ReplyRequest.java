package com.Myown.chatting_box.dto;

import lombok.Data;

@Data
public class ReplyRequest {

	 private Long senderId;
    private String message;

}
