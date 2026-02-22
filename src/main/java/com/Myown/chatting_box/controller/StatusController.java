package com.Myown.chatting_box.controller;

import java.io.IOException;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.web.multipart.MultipartFile;

import com.Myown.chatting_box.dto.ReplyRequest;
import com.Myown.chatting_box.dto.StatusResponseDTO;
import com.Myown.chatting_box.entity.Status;
import com.Myown.chatting_box.service.StatusService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/status")
@RequiredArgsConstructor
public class StatusController {

    private final StatusService statusService;

    /* ================= UPLOAD STATUS ================= */

    @PostMapping
    public ResponseEntity<?> uploadStatus(
            @RequestParam Long userId,
            @RequestParam(required = false) String content,
            @RequestParam(required = false) MultipartFile image
    ) throws IOException {

        Status status = statusService.createStatus(userId, content, image);
        return ResponseEntity.ok(status);
    }

    /* ================= GET ACTIVE STATUS ================= */

    @GetMapping
    public ResponseEntity<List<StatusResponseDTO>> getStatuses(
            @RequestParam Long userId   
    ) {
        return ResponseEntity.ok(
                statusService.getActiveStatuses(userId)
        );
    }

    /* ================= MARK AS VIEWED ================= */

    @PostMapping("/view/{statusId}")
    public ResponseEntity<?> viewStatus(
            @PathVariable Long statusId,
            @RequestParam Long viewerId
    ) {

        statusService.markAsViewed(statusId, viewerId);
        return ResponseEntity.ok("Viewed");
    }

    /* ================= DELETE STATUS ================= */

    @DeleteMapping("/{statusId}")
    public ResponseEntity<?> deleteStatus(
            @PathVariable Long statusId,
            @RequestParam Long userId
    ) {

        statusService.deleteStatus(statusId, userId);
        return ResponseEntity.ok("Deleted Successfully");
    }

    /* ================= REPLY TO STATUS ================= */

    @PostMapping("/{statusId}/reply")
    public ResponseEntity<?> replyToStatus(
            @PathVariable Long statusId,
            @RequestBody ReplyRequest request
    ) {
        statusService.replyToStatus(
                statusId,
                request.getMessage(),
                request.getSenderId()
        );
        return ResponseEntity.ok("Reply sent");
    }
}

