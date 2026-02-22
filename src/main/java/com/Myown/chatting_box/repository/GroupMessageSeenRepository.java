package com.Myown.chatting_box.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.Myown.chatting_box.entity.GroupMessageSeen;

public interface GroupMessageSeenRepository
        extends JpaRepository<GroupMessageSeen, Long> {

    boolean existsByMessageIdAndUserId(Long messageId, Long userId);

    long countByMessageId(Long messageId);

    List<GroupMessageSeen> findByMessageId(Long messageId);
}
