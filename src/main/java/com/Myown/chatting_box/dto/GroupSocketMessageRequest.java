package com.Myown.chatting_box.dto;

import com.Myown.chatting_box.entity.MessageType;

import lombok.Data;

@Data
public class GroupSocketMessageRequest {

    private Long groupId;
    private String content;
    private Long replyToId;
    private MessageType type;
}