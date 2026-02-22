package com.Myown.chatting_box.dto;

import lombok.Data;

@Data
public class GroupDeleteRequest {

	private Long messageId;
	private Long groupId;
}
