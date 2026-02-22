package com.Myown.chatting_box.controller;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.Myown.chatting_box.dto.GroupMessageDto;
import com.Myown.chatting_box.dto.UserDto;
import com.Myown.chatting_box.entity.GroupMessage;
import com.Myown.chatting_box.entity.User;
import com.Myown.chatting_box.repository.UserRepository;
import com.Myown.chatting_box.service.GroupMessageService;
import com.Myown.chatting_box.service.GroupTypingStore;

@RestController
@RequestMapping("/api/groups")
@CrossOrigin
public class GroupMessageController {

    @Autowired
    private GroupMessageService service;

    @Autowired
    private GroupTypingStore store;

    @Autowired
    private UserRepository userRepo;

    /* ================= LOAD GROUP MESSAGES ================= */

    @GetMapping("/{groupId}/messages")
    public List<GroupMessageDto> getMessages(
            @PathVariable Long groupId,
            Authentication authentication) {

        User me = getActiveUser(authentication);
        return service.getGroupMessageDtos(groupId);
    }

    /* ================= SEND GROUP MESSAGE ================= */

    @PostMapping("/{groupId}/messages")
    public GroupMessage sendMessage(
            @PathVariable Long groupId,
            @RequestBody Map<String, Object> body,
            Authentication authentication
    ) {

        User me = getActiveUser(authentication);

        String message = (String) body.get("message");

        Object replyObj = body.get("replyToId");
        Long replyToId = null;

        if (replyObj != null) {
            replyToId = Long.valueOf(String.valueOf(replyObj));
        }

        String type = null;
        if (body.get("type") != null) {
            type = String.valueOf(body.get("type"));
        }

        return service.sendMessage(groupId, message, replyToId, type, me);
    }

    /* ================= TYPING ================= */

    @PostMapping("/{groupId}/typing")
    public void typing(
            @PathVariable Long groupId,
            Authentication authentication) {

        User me = getActiveUser(authentication);

        store.setTyping(groupId, me.getUsername());

        new Timer().schedule(new TimerTask() {
            @Override
            public void run() {
                store.clearTyping(groupId);
            }
        }, 2000);
    }

    @GetMapping("/{groupId}/typing")
    public Map<String, String> getTyping(
            @PathVariable Long groupId,
            Authentication authentication) {

        getActiveUser(authentication);

        String username = store.getTyping(groupId);
        return Collections.singletonMap("username", username);
    }

    /* ================= DELETE GROUP MESSAGE ================= */

    @DeleteMapping("/messages/{messageId}")
    public GroupMessage deleteMessage(
            @PathVariable Long messageId,
            Authentication authentication) {

        User me = getActiveUser(authentication);
        return service.deleteMessage(messageId, me);
    }

    /* ================= 👁️ MARK SEEN ================= */

    @PostMapping("/{groupId}/seen")
    public void markGroupSeen(
            @PathVariable Long groupId,
            Authentication authentication) {

        User me = getActiveUser(authentication);
        service.markGroupMessagesSeen(groupId, me.getId());
    }

    /* ================= 👁️ SEEN COUNT ================= */

    @GetMapping("/messages/{messageId}/seen-count")
    public long getSeenCount(
            @PathVariable Long messageId,
            Authentication authentication) {

        getActiveUser(authentication);
        return service.getSeenCount(messageId);
    }

    /* ================= 👁️ SEEN BY ================= */

    @GetMapping("/messages/{messageId}/seen-by")
    public List<UserDto> getSeenBy(
            @PathVariable Long messageId,
            Authentication authentication) {

        getActiveUser(authentication);
        return service.getSeenByUsers(messageId);
    }

    /* ================= HELPER ================= */

    private User getActiveUser(Authentication authentication) {

        if (authentication == null || authentication.getPrincipal() == null) {
            throw new RuntimeException("Unauthorized");
        }

        User me = (User) authentication.getPrincipal();

        if (me.isDeleted()) {
            throw new RuntimeException("Account deleted");
        }

        return me;
    }
}
