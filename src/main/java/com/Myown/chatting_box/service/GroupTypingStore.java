package com.Myown.chatting_box.service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

@Component
public class GroupTypingStore {

    private final Map<Long, String> typingMap = new ConcurrentHashMap<>();

    public void setTyping(Long groupId, String username) {
        typingMap.put(groupId, username);
    }

    public String getTyping(Long groupId) {
        return typingMap.get(groupId);
    }

    public void clearTyping(Long groupId) {
        typingMap.remove(groupId);
    }
}