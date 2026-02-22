package com.Myown.chatting_box.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.Myown.chatting_box.dto.ChatListDto;
import com.Myown.chatting_box.dto.ChatMessageDTO;
import com.Myown.chatting_box.entity.Message;
import com.Myown.chatting_box.entity.MessageStatus;
import com.Myown.chatting_box.entity.MessageType;
import com.Myown.chatting_box.entity.User;
import com.Myown.chatting_box.exception.UserBlockedException;
import com.Myown.chatting_box.repository.BlockedUserRepository;
import com.Myown.chatting_box.repository.MessageRepository;
import com.Myown.chatting_box.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final MessageRepository messageRepo;
    private final UserRepository userRepo;
    private final BlockedUserRepository blockedRepo;

    /* ================= SEND MESSAGE ================= */

    public Message sendMessage(User sender, ChatMessageDTO dto) {

        User receiver = userRepo.findById(dto.getReceiverId())
                .orElseThrow(() -> new RuntimeException("Receiver not found"));

        // 🔥 FULL BLOCK CHECK (WhatsApp behavior)
        boolean receiverBlockedSender =
                blockedRepo.existsByBlockerIdAndBlockedId(receiver.getId(), sender.getId());

        boolean senderBlockedReceiver =
                blockedRepo.existsByBlockerIdAndBlockedId(sender.getId(), receiver.getId());

        if (receiverBlockedSender) {
            throw new UserBlockedException("You are blocked by this user");
        }

        if (senderBlockedReceiver) {
            throw new UserBlockedException("You have blocked this user");
        }

        Message msg = new Message();
        msg.setSenderId(sender.getId());
        msg.setReceiverId(receiver.getId());
        msg.setMessage(dto.getMessage());
        msg.setTimestamp(LocalDateTime.now());
        msg.setStatus(MessageStatus.SENT);

        /* ================= MESSAGE TYPE ================= */

        if (dto.getType() != null) {
            try {
                msg.setType(MessageType.valueOf(dto.getType().toUpperCase()));
            } catch (IllegalArgumentException e) {
                msg.setType(MessageType.TEXT);
            }
        } else if (dto.getMessage() != null &&
                dto.getMessage().startsWith("/uploads/")) {
            msg.setType(MessageType.IMAGE);
        } else {
            msg.setType(MessageType.TEXT);
        }

        /* ================= REPLY VALIDATION ================= */

        if (dto.getReplyToId() != null) {

            Message replyMsg = messageRepo.findById(dto.getReplyToId())
                    .orElseThrow(() -> new RuntimeException("Reply message not found"));

            boolean valid =
                    (replyMsg.getSenderId().equals(sender.getId())
                            && replyMsg.getReceiverId().equals(receiver.getId()))
                    ||
                    (replyMsg.getSenderId().equals(receiver.getId())
                            && replyMsg.getReceiverId().equals(sender.getId()));

            if (!valid) {
                throw new RuntimeException("Invalid reply target");
            }

            msg.setReplyTo(replyMsg);
        }

        return messageRepo.save(msg);
    }

    /* ================= CHAT LIST ================= */

    public List<ChatListDto> getChatList(Long myId) {

        List<Message> latestMessages = messageRepo.findLatestMessages(myId);
        List<ChatListDto> chatList = new ArrayList<>();

        for (Message msg : latestMessages) {

            Long otherUserId =
                    msg.getSenderId().equals(myId)
                            ? msg.getReceiverId()
                            : msg.getSenderId();

            // 🔥 HIDE USERS I BLOCKED
            if (isBlocked(myId, otherUserId)) {
                continue;
            }

            User otherUser = userRepo.findByIdAndDeletedFalse(otherUserId)
                    .orElseThrow();

            Long unreadCount = messageRepo.countUnread(otherUserId, myId);

            ChatListDto dto = new ChatListDto(
                    otherUser.getId(),
                    otherUser.getUsername(),
                    otherUser.getProfileImage(),
                    otherUser.getEmail(),
                    otherUser.getMobile(),
                    msg.getType() == MessageType.IMAGE
                            ? "📷 Photo"
                            : msg.getMessage(),
                    msg.getTimestamp().toString(),
                    unreadCount,
                    otherUser.isOnline()
            );

            chatList.add(dto);
        }

        return chatList;
    }

    /* ================= HELPER METHOD ================= */

    public boolean isBlocked(Long userA, Long userB) {

        return blockedRepo.existsByBlockerIdAndBlockedId(userA, userB)
                || blockedRepo.existsByBlockerIdAndBlockedId(userB, userA);
    }
}
