package com.Myown.chatting_box.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ChatListDto {

    private Long userId;
    private String username;
    private String profileImage;
    private String email;
    private String mobile;
    private String lastMessage;
    private String lastMessageTime;

    private Long unreadCount;
    private boolean online; 
}
