package com.Myown.chatting_box.websocket;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;

import com.Myown.chatting_box.dto.GroupDeleteRequest;
import com.Myown.chatting_box.dto.GroupMessageDto;
import com.Myown.chatting_box.dto.GroupSeenRequest;
import com.Myown.chatting_box.dto.GroupSocketMessageRequest;
import com.Myown.chatting_box.dto.GroupTypingRequest;
import com.Myown.chatting_box.entity.User;
import com.Myown.chatting_box.repository.UserRepository;
import com.Myown.chatting_box.service.GroupMessageService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class GroupSocketController {

    private final SimpMessagingTemplate messagingTemplate;
    private final GroupMessageService service;
    private final UserRepository userRepository;   // 🔥 ADD THIS

    /* ================= SEND ================= */

    @MessageMapping("/group.send")
    public void send(GroupSocketMessageRequest request,
                     Authentication authentication) {

        if (authentication == null) return;

        String email = authentication.getName();   // 🔥 FIX

        User me = userRepository
                .findByEmailAndDeletedFalse(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        var saved = service.sendMessage(
                request.getGroupId(),
                request.getContent(),
                request.getReplyToId(),
                request.getType() != null ? request.getType().name() : "TEXT",
                me
        );

        GroupMessageDto dto = service.getGroupMessageDtos(saved.getGroupId())
                .stream()
                .filter(m -> m.getId().equals(saved.getId()))
                .findFirst()
                .orElseThrow();

        messagingTemplate.convertAndSend(
                "/topic/group/" + request.getGroupId(),
                dto
        );
    }

    /* ================= TYPING ================= */

    @MessageMapping("/group.typing")
    public void typing(GroupTypingRequest request,
                       Authentication authentication) {

        if (authentication == null) return;

        String email = authentication.getName();   // 🔥 FIX

        User me = userRepository
                .findByEmailAndDeletedFalse(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        messagingTemplate.convertAndSend(
                "/topic/group/" + request.getGroupId() + "/typing",
                me.getUsername()
        );
    }

    /* ================= SEEN ================= */

    @MessageMapping("/group.seen")
    public void seen(GroupSeenRequest request,
                     Authentication authentication) {

        if (authentication == null) return;

        String email = authentication.getName();   // 🔥 FIX

        User me = userRepository
                .findByEmailAndDeletedFalse(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        service.markGroupMessagesSeen(
                request.getGroupId(),
                me.getId()
        );

        messagingTemplate.convertAndSend(
                "/topic/group/" + request.getGroupId() + "/seen",
                me.getId()
        );
    }

    /* ================= DELETE ================= */

    @MessageMapping("/group.delete")
    public void delete(GroupDeleteRequest request,
                       Authentication authentication) {

        if (authentication == null) return;

        String email = authentication.getName();   // 🔥 FIX

        User me = userRepository
                .findByEmailAndDeletedFalse(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        service.deleteMessage(request.getMessageId(), me);

        messagingTemplate.convertAndSend(
                "/topic/group/" + request.getGroupId() + "/delete",
                request.getMessageId()
        );
    }
}
