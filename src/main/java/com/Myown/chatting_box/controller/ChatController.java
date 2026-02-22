package com.Myown.chatting_box.controller;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;

import com.Myown.chatting_box.dto.ChatMessageDTO;
import com.Myown.chatting_box.entity.Message;
import com.Myown.chatting_box.entity.User;
import com.Myown.chatting_box.exception.UserBlockedException;
import com.Myown.chatting_box.repository.UserRepository;
import com.Myown.chatting_box.service.MessageService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class ChatController {

    private final MessageService messageService;
    private final SimpMessagingTemplate messagingTemplate;
    private final UserRepository userRepository;

    /* ================= SEND MESSAGE ================= */

    @MessageMapping("/send")
    public void send(@Payload ChatMessageDTO dto,
                     Authentication authentication) {

        if (authentication == null) return;

        String email = authentication.getName();

        User sender = userRepository
                .findByEmailAndDeletedFalse(email)
                .orElseThrow(() -> new RuntimeException("Sender not found"));

        try {

            Message saved = messageService.sendMessage(sender, dto);

            User receiver = userRepository
                    .findByIdAndDeletedFalse(saved.getReceiverId())
                    .orElseThrow(() -> new RuntimeException("Receiver not found"));

            // send to receiver
            messagingTemplate.convertAndSendToUser(
                    receiver.getEmail(),
                    "/queue/messages",
                    saved
            );

            // send to sender
            messagingTemplate.convertAndSendToUser(
                    sender.getEmail(),
                    "/queue/messages",
                    saved
            );

        } catch (UserBlockedException ex) {

            // 🔥 SEND ERROR ONLY TO SENDER
            messagingTemplate.convertAndSendToUser(
                    sender.getEmail(),
                    "/queue/error",
                    ex.getMessage()
            );
        }
    }
    
    /* ================= TYPING ================= */

    @MessageMapping("/typing")
    public void typing(@Payload Long receiverId,
                       Authentication authentication) {

        if (authentication == null || receiverId == null) return;

        String email = authentication.getName();

        User sender = userRepository
                .findByEmailAndDeletedFalse(email)
                .orElseThrow(() ->
                        new RuntimeException("Sender not found"));

        User receiver = userRepository
                .findByIdAndDeletedFalse(receiverId)
                .orElseThrow(() ->
                        new RuntimeException("Receiver not found"));

        messagingTemplate.convertAndSendToUser(
                receiver.getEmail(),
                "/queue/typing",
                sender.getUsername()
        );
    }
}
