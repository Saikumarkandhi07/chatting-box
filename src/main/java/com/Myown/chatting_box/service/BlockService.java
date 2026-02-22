package com.Myown.chatting_box.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; 

import com.Myown.chatting_box.entity.BlockedUser;
import com.Myown.chatting_box.entity.User;
import com.Myown.chatting_box.repository.BlockedUserRepository;
import com.Myown.chatting_box.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional  
public class BlockService {

    private final BlockedUserRepository blockedRepo;
    private final UserRepository userRepo;

    public void blockUser(Long myId, Long userId) {

        if (blockedRepo.existsByBlockerIdAndBlockedId(myId, userId)) {
            return;
        }

        BlockedUser blocked = BlockedUser.builder()
                .blockerId(myId)
                .blockedId(userId)
                .build();

        blockedRepo.save(blocked);
    }

    public void unblockUser(Long myId, Long userId) {
        blockedRepo.deleteByBlockerIdAndBlockedId(myId, userId);
    }

    public boolean isBlocked(Long senderId, Long receiverId) {
        return blockedRepo.existsByBlockerIdAndBlockedId(receiverId, senderId);
    }

    public boolean didIBlock(Long myId, Long otherId) {
        return blockedRepo.existsByBlockerIdAndBlockedId(myId, otherId);
    }

    public List<User> getBlockedUsers(Long myId) {

        List<BlockedUser> blockedList = blockedRepo.findByBlockerId(myId);

        return blockedList.stream()
                .map(b -> userRepo.findById(b.getBlockedId()).orElse(null))
                .collect(Collectors.toList());
    }
}
