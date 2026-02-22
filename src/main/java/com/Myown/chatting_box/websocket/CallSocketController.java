package com.Myown.chatting_box.websocket;

import java.security.Principal;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import com.Myown.chatting_box.dto.CallEvent;
import com.Myown.chatting_box.entity.User;
import com.Myown.chatting_box.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class CallSocketController {

    private final SimpMessagingTemplate messagingTemplate;
    private final UserRepository userRepository;

    // 📞 AUDIO CALL SIGNALING
    @MessageMapping("/call")
    public void handleCall(CallEvent event, Principal principal) {

        if (principal == null) return;

        // 🔐 Caller identity (logged-in user)
        String callerEmail = principal.getName();

        System.out.println("📞 Call from: " + callerEmail);

        // 🔎 Find receiver email using receiverId
        User receiver = userRepository
                .findByIdAndDeletedFalse(event.receiverId())
                .orElseThrow(() -> new RuntimeException("Receiver not found"));

        // ✅ Send to receiver's email (IMPORTANT)
        messagingTemplate.convertAndSendToUser(
                receiver.getEmail(),
                "/queue/call",
                event
        );
    }
}
