package com.Myown.chatting_box.dto;

import java.util.List;

import lombok.Data;

@Data
public class CreateGroupRequest {

	private String groupName;
    private List<Long> memberIds;
}
