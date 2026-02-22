package com.Myown.chatting_box.websocket;

import java.security.Principal;
import java.time.LocalDateTime;

import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import com.Myown.chatting_box.entity.User;
import com.Myown.chatting_box.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class WebSocketPresenceListener {

    private final SimpMessagingTemplate messagingTemplate;
    private final UserRepository userRepository;  // 🔥 ADD THIS

    /* ================= USER CONNECT ================= */
    @EventListener
    public void handleConnect(SessionConnectEvent event) {

        StompHeaderAccessor accessor =
                StompHeaderAccessor.wrap(event.getMessage());

        Principal principal = accessor.getUser();
        if (principal == null) return;

        Authentication auth = (Authentication) principal;

        String email = auth.getName();  // 🔥 FIX HERE

        User user = userRepository
                .findByEmailAndDeletedFalse(email)
                .orElse(null);

        if (user == null) return;

        user.setOnline(true);
        user.setLastSeen(null);
        userRepository.save(user);

        broadcastStatus(user);

        System.out.println("🟢 ONLINE → " + user.getEmail());
    }

    /* ================= USER DISCONNECT ================= */
    @EventListener
    public void handleDisconnect(SessionDisconnectEvent event) {

        StompHeaderAccessor accessor =
                StompHeaderAccessor.wrap(event.getMessage());

        Principal principal = accessor.getUser();
        if (principal == null) return;

        Authentication auth = (Authentication) principal;

        String email = auth.getName();  // 🔥 FIX HERE

        User user = userRepository
                .findByEmailAndDeletedFalse(email)
                .orElse(null);

        if (user == null) return;

        user.setOnline(false);
        user.setLastSeen(LocalDateTime.now());
        userRepository.save(user);

        broadcastStatus(user);

        System.out.println("🔴 OFFLINE → " + user.getEmail());
    }

    /* ================= BROADCAST ================= */
    private void broadcastStatus(User user) {

        messagingTemplate.convertAndSend(
                "/topic/user-status",
                new UserStatusPayload(
                        user.getId(),
                        user.isOnline(),
                        user.getLastSeen()
                )
        );
    }
}
