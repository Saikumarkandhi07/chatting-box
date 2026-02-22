package com.Myown.chatting_box.dto;

import java.time.LocalDateTime;

import com.Myown.chatting_box.entity.MessageType;

import lombok.Data;

@Data
public class GroupMessageDto {

	private Long id;
	private String message;
	private Long senderId;
	private String senderName;
	private LocalDateTime timestamp;
	private boolean deleted;

	private long seenCount;
	
	private MessageType type;
	
	 // 🔥 REPLY SUPPORT (NEW)
    private Long replyToId;
    private String replyToMessage;
    private String replyToSender;
}
