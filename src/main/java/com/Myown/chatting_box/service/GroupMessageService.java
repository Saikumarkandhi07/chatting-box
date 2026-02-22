package com.Myown.chatting_box.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.Myown.chatting_box.dto.GroupMessageDto;
import com.Myown.chatting_box.dto.UserDto;
import com.Myown.chatting_box.entity.GroupMessage;
import com.Myown.chatting_box.entity.GroupMessageSeen;
import com.Myown.chatting_box.entity.MessageType;
import com.Myown.chatting_box.entity.User;
import com.Myown.chatting_box.repository.GroupMessageRepository;
import com.Myown.chatting_box.repository.GroupMessageSeenRepository;
import com.Myown.chatting_box.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GroupMessageService {

    private final GroupMessageRepository repo;
    private final UserRepository userRepo;
    private final GroupMessageSeenRepository seenRepository;

    /* ================= FETCH GROUP MESSAGES ================= */

    public List<GroupMessageDto> getGroupMessageDtos(Long groupId) {

        return repo.findByGroupIdOrderByTimestampAsc(groupId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    /* ================= SEND GROUP MESSAGE ================= */

    public GroupMessage sendMessage(
            Long groupId,
            String message,
            Long replyToId,
            String type,
            User me
    ) {

        if (me.isDeleted()) {
            throw new RuntimeException("Account deleted");
        }

        GroupMessage msg = new GroupMessage();
        msg.setGroupId(groupId);
        msg.setSenderId(me.getId());
        msg.setSenderName(me.getUsername());
        msg.setMessage(message);
        msg.setTimestamp(LocalDateTime.now());

        // 🔥 Message type
        if (type != null) {
            msg.setType(MessageType.valueOf(type));
        } else {
            msg.setType(MessageType.TEXT);
        }

        if (replyToId != null) {
            GroupMessage replyMsg = repo.findById(replyToId)
                    .orElseThrow(() ->
                            new RuntimeException("Reply message not found"));
            msg.setReplyTo(replyMsg);
        }

        return repo.save(msg);
    }

    /* ================= DELETE GROUP MESSAGE ================= */

    public GroupMessage deleteMessage(Long messageId, User me) {

        if (me.isDeleted()) {
            throw new RuntimeException("Account deleted");
        }

        GroupMessage msg = repo.findById(messageId)
                .orElseThrow(() ->
                        new RuntimeException("Message not found"));

        if (!msg.getSenderId().equals(me.getId())) {
            throw new RuntimeException("Not allowed");
        }

        msg.setDeleted(true);
        msg.setMessage("This message was deleted");

        return repo.save(msg);
    }

    /* ================= 👁️ MARK GROUP MESSAGES SEEN ================= */

    public void markGroupMessagesSeen(Long groupId, Long userId) {

        userRepo.findByIdAndDeletedFalse(userId)
                .orElseThrow(() ->
                        new RuntimeException("Account deleted"));

        List<GroupMessage> messages =
                repo.findByGroupId(groupId);

        for (GroupMessage msg : messages) {

            if (msg.getSenderId().equals(userId)) continue;

            boolean alreadySeen =
                    seenRepository
                            .existsByMessageIdAndUserId(
                                    msg.getId(), userId
                            );

            if (!alreadySeen) {
                GroupMessageSeen seen = new GroupMessageSeen();
                seen.setMessageId(msg.getId());
                seen.setUserId(userId);
                seen.setSeenAt(LocalDateTime.now());
                seenRepository.save(seen);
            }
        }
    }

    /* ================= 👁️ SEEN COUNT ================= */

    public long getSeenCount(Long messageId) {
        return seenRepository.countByMessageId(messageId);
    }

    /* ================= 👁️ SEEN-BY USERS ================= */

    public List<UserDto> getSeenByUsers(Long messageId) {

        return seenRepository.findByMessageId(messageId)
                .stream()
                .map(seen ->
                        userRepo
                                .findByIdAndDeletedFalse(seen.getUserId())
                                .map(UserDto::new)
                                .orElse(null)
                )
                .filter(dto -> dto != null)
                .toList();
    }

    /* ================= ENTITY → DTO ================= */

    private GroupMessageDto toDto(GroupMessage msg) {

        GroupMessageDto dto = new GroupMessageDto();

        dto.setId(msg.getId());
        dto.setMessage(msg.getMessage());
        dto.setSenderId(msg.getSenderId());
        dto.setSenderName(msg.getSenderName());
        dto.setTimestamp(msg.getTimestamp());
        dto.setDeleted(msg.isDeleted());
        dto.setSeenCount(getSeenCount(msg.getId()));
        dto.setType(msg.getType());

        if (msg.getReplyTo() != null) {
            dto.setReplyToId(msg.getReplyTo().getId());
            dto.setReplyToMessage(msg.getReplyTo().getMessage());
            dto.setReplyToSender(msg.getReplyTo().getSenderName());
        }

        return dto;
    }
}
