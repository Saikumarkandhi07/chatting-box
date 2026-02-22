package com.Myown.chatting_box.service;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import com.Myown.chatting_box.repository.BlockedUserRepository;
import com.Myown.chatting_box.repository.MessageRepository;
import com.Myown.chatting_box.entity.BlockedUser;
import com.Myown.chatting_box.entity.Message;
import com.Myown.chatting_box.entity.MessageStatus;
import com.Myown.chatting_box.entity.MessageType;

import java.util.HashSet;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.Myown.chatting_box.dto.StatusResponseDTO;
import com.Myown.chatting_box.dto.ViewerDTO;
import com.Myown.chatting_box.entity.Status;
import com.Myown.chatting_box.entity.StatusView;
import com.Myown.chatting_box.entity.User;
import com.Myown.chatting_box.repository.StatusRepository;
import com.Myown.chatting_box.repository.StatusViewRepository;
import com.Myown.chatting_box.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class StatusService {

    private final StatusRepository statusRepository;
    private final StatusViewRepository statusViewRepository;
    private final UserRepository userRepository;
    private final BlockedUserRepository blockedUserRepository;
    private final MessageRepository messageRepository;

    private final String uploadDir = "uploads/status/";

    /* ================= CREATE STATUS ================= */

    public Status createStatus(Long userId, String content, MultipartFile image)
            throws IOException {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        String imageUrl = null;

        if (image != null && !image.isEmpty()) {
            imageUrl = saveImage(image);
        }

        Status status = new Status();
        status.setUser(user); // 🔥 FIXED
        status.setContent(content);
        status.setCreatedAt(LocalDateTime.now());
        status.setExpiresAt(LocalDateTime.now().plusHours(24));
        status.setImageUrl(imageUrl);

        return statusRepository.save(status);
    }

    /* ================= GET ACTIVE STATUS ================= */

    public List<StatusResponseDTO> getActiveStatuses(Long currentUserId) {

        List<Status> statuses =
                statusRepository.findByExpiresAtAfter(LocalDateTime.now());

        // Users I blocked
        List<BlockedUser> blockedByMe =
                blockedUserRepository.findByBlockerId(currentUserId);

        // Users who blocked me
        List<BlockedUser> blockedMe =
                blockedUserRepository.findByBlockedId(currentUserId);

        Set<Long> blockedUserIds = new HashSet<>();

        blockedByMe.forEach(b ->
                blockedUserIds.add(b.getBlockedId())
        );

        blockedMe.forEach(b ->
                blockedUserIds.add(b.getBlockerId())
        );

        return statuses.stream()
                .filter(status ->
                        !blockedUserIds.contains(status.getUser().getId())
                )
                .map(status -> {

                    List<ViewerDTO> viewers =
                            statusViewRepository
                                    .findViewersByStatusId(status.getId());

                    return new StatusResponseDTO(
                            status.getId(),
                            status.getUser().getId(),
                            status.getUser().getDisplayName(),
                            status.getUser().getProfileImage(),
                            status.getImageUrl(),
                            status.getContent(),
                            status.getCreatedAt(),
                            viewers
                    );
                })
                .toList();
    }


    /* ================= MARK VIEWED ================= */

    @Transactional
    public void markAsViewed(Long statusId, Long viewerId) {

        Status status = statusRepository.findById(statusId)
                .orElseThrow(() -> new RuntimeException("Status not found"));

        // Do not count owner
        if (status.getUser().getId().equals(viewerId)) {
            return;
        }

        try {
            if (!statusViewRepository
                    .existsByStatusIdAndViewerId(statusId, viewerId)) {

                StatusView view = new StatusView();
                view.setStatusId(statusId);
                view.setViewerId(viewerId);
                view.setViewedAt(LocalDateTime.now());

                statusViewRepository.save(view);
            }
        } catch (Exception ignored) {
            // Duplicate entry → ignore
        }
    }

    /* ================= SAVE IMAGE ================= */

    private String saveImage(MultipartFile file) throws IOException {

        Path uploadPath = Paths.get(uploadDir);

        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        String fileName = UUID.randomUUID() + "_"
                + file.getOriginalFilename();

        Files.copy(file.getInputStream(),
                uploadPath.resolve(fileName),
                StandardCopyOption.REPLACE_EXISTING);

        return "/uploads/status/" + fileName;
    }
    
    @Transactional
    public void deleteStatus(Long statusId, Long userId) {

        Status status = statusRepository
                .findByIdAndUserId(statusId, userId)
                .orElseThrow(() -> new RuntimeException("Status not found or not yours"));

        statusViewRepository.deleteByStatusId(statusId);
        statusRepository.delete(status);
    }
    
    
    /* ================= REPLY TO STATUS ================= */

    @Transactional
    public void replyToStatus(Long statusId, String message, Long senderId) {

        Status status = statusRepository.findById(statusId)
                .orElseThrow(() -> new RuntimeException("Status not found"));

        Long receiverId = status.getUser().getId();

        // Block check
        boolean isBlocked =
                blockedUserRepository.existsByBlockerIdAndBlockedId(senderId, receiverId) ||
                blockedUserRepository.existsByBlockerIdAndBlockedId(receiverId, senderId);

        if (isBlocked) {
            throw new RuntimeException("Cannot reply. User is blocked.");
        }

        Message chatMessage = new Message();
        chatMessage.setSenderId(senderId);
        chatMessage.setReceiverId(receiverId);
        chatMessage.setMessage(message);
        chatMessage.setTimestamp(LocalDateTime.now());
        chatMessage.setStatus(MessageStatus.SENT);
        chatMessage.setType(MessageType.STATUS_REPLY);

        // 🔥 Important — fill status fields
        chatMessage.setStatusId(status.getId());
        chatMessage.setStatusImage(status.getImageUrl());
        chatMessage.setStatusText(status.getContent());

        messageRepository.save(chatMessage);
    }
}
