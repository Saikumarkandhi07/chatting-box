package com.Myown.chatting_box.controller;

import java.io.IOException;
import java.nio.file.*;

import java.util.Map;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.Myown.chatting_box.entity.User;

@RestController
@RequestMapping("/api/messages")
public class MessageUploadController {

    private static final String UPLOAD_DIR = "uploads";

    @PostMapping("/upload")
    public ResponseEntity<?> uploadImage(
            @RequestParam("file") MultipartFile file,
            Authentication authentication
    ) throws IOException {

        User me = (User) authentication.getPrincipal();

        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body("Empty file");
        }

        // ✅ Allow only images
        String contentType = file.getContentType();
        if (contentType == null ||
            !(contentType.equals("image/jpeg")
            || contentType.equals("image/png")
            || contentType.equals("image/jpg"))) {

            return ResponseEntity.badRequest()
                    .body("Only JPG / PNG images allowed");
        }

        // ✅ 5MB max size
        if (file.getSize() > 5 * 1024 * 1024) {
            return ResponseEntity.badRequest()
                    .body("Image size must be less than 5MB");
        }

        // ✅ Ensure uploads directory exists
        Path uploadPath = Paths.get(UPLOAD_DIR);
        Files.createDirectories(uploadPath);

        // ✅ Unique filename
        String filename =
                UUID.randomUUID() + "_" + file.getOriginalFilename();

        Path filePath = uploadPath.resolve(filename);

        Files.copy(
                file.getInputStream(),
                filePath,
                StandardCopyOption.REPLACE_EXISTING
        );

        return ResponseEntity.ok(
                Map.of(
                        "imageUrl", "/uploads/" + filename,
                        "uploadedBy", me.getId()
                )
        );
    }
}
