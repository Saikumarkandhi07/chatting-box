package com.Myown.chatting_box.dto;

import lombok.Data;

@Data
public class GroupMessageRequest {
    private String message;
    private Long replyToId; 
}
