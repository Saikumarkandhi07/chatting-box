package com.Myown.chatting_box.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.Myown.chatting_box.entity.BlockedUser;

public interface BlockedUserRepository extends JpaRepository<BlockedUser, Long> {

    boolean existsByBlockerIdAndBlockedId(Long blockerId, Long blockedId);

    // Users I blocked
    List<BlockedUser> findByBlockerId(Long blockerId);
    
    // Users who blocked me
    List<BlockedUser> findByBlockedId(Long blockedId);

    void deleteByBlockerIdAndBlockedId(Long blockerId, Long blockedId);
}
