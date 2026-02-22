package com.Myown.chatting_box.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import com.Myown.chatting_box.dto.ChatListDto;
import com.Myown.chatting_box.entity.Message;
import com.Myown.chatting_box.entity.User;
import com.Myown.chatting_box.repository.MessageRepository;
import com.Myown.chatting_box.repository.UserRepository;
import com.Myown.chatting_box.service.MessageService;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    @Autowired
    private MessageRepository repo;

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private MessageService messageService;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    /* ================= LOAD CHAT HISTORY ================= */
    @GetMapping("/{otherUserId}")
    public List<Message> getChat(@PathVariable Long otherUserId,
                                 Authentication auth) {

        User me = (User) auth.getPrincipal();

        userRepo.findByIdAndDeletedFalse(otherUserId)
                .orElseThrow(() -> new RuntimeException("User not found or deleted"));

        return repo.getChat(me.getId(), otherUserId);
    }

    /* ================= MARK SEEN ================= */
    @PutMapping("/seen/{senderId}")
    @Transactional
    public void markSeen(@PathVariable Long senderId,
                         Authentication auth) {

        User me = (User) auth.getPrincipal();

        User sender = userRepo.findByIdAndDeletedFalse(senderId).orElse(null);
        if (sender == null) return;

        repo.markSeen(senderId, me.getId());

        messagingTemplate.convertAndSendToUser(
                sender.getEmail(),
                "/queue/seen",
                me.getId()
        );
    }

    /* ================= DELETE MESSAGE ================= */
    @DeleteMapping("/{messageId}")
    @Transactional
    public void deleteMessage(@PathVariable Long messageId,
                              Authentication auth) {

        User me = (User) auth.getPrincipal();

        Message msg = repo.findById(messageId)
                .orElseThrow(() -> new RuntimeException("Message not found"));

        if (!me.getId().equals(msg.getSenderId())) {
            throw new RuntimeException("Not allowed");
        }

        repo.deleteForEveryone(messageId);

        // Notify sender
        messagingTemplate.convertAndSendToUser(
                me.getEmail(),
                "/queue/delete",
                messageId
        );

        // Notify receiver
        if (msg.getReceiverId() != null) {
            userRepo.findByIdAndDeletedFalse(msg.getReceiverId())
                    .ifPresent(receiver ->
                        messagingTemplate.convertAndSendToUser(
                                receiver.getEmail(),
                                "/queue/delete",
                                messageId
                        )
                    );
        }
    }

    /* ================= CHAT LIST ================= */
    @GetMapping("/chat-list")
    public List<ChatListDto> getChatList(Authentication auth) {

        User me = (User) auth.getPrincipal();

        return messageService.getChatList(me.getId());
    }
}
