package com.Myown.chatting_box.dto;

import lombok.Data;

@Data
public class ChatMessageDTO {
	
	private Long receiverId;
	private String message;
	
	private String type; 
	
	private Long replyToId;
}
