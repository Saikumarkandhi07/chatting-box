package com.Myown.chatting_box.controller;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.Myown.chatting_box.dto.ProfileDto;
import com.Myown.chatting_box.entity.User;
import com.Myown.chatting_box.service.ProfileService;
import com.Myown.chatting_box.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;
    private final UserRepository userRepository;

    /* ================= GET MY PROFILE ================= */
    @GetMapping("/me")
    public ResponseEntity<ProfileDto> getMyProfile(Authentication authentication) {

        User me = (User) authentication.getPrincipal();

        return ResponseEntity.ok(
                profileService.getMyProfile(me.getEmail())
        );
    }

    /* ================= UPDATE PROFILE ================= */
    @PutMapping("/update")
    public ResponseEntity<ProfileDto> updateProfile(
            Authentication authentication,
            @RequestBody ProfileDto dto) {

        User me = (User) authentication.getPrincipal();

        return ResponseEntity.ok(
                profileService.updateProfile(me.getEmail(), dto)
        );
    }

    /* ================= UPLOAD PROFILE IMAGE ================= */
    @PostMapping("/upload")
    public ResponseEntity<String> uploadProfileImage(
            Authentication authentication,
            @RequestParam("file") MultipartFile file) throws Exception {

        User me = (User) authentication.getPrincipal();

        if (file.isEmpty()) {
            throw new RuntimeException("File is empty");
        }

        // ✅ Allow only images
        String contentType = file.getContentType();
        if (contentType == null ||
            !(contentType.equals("image/jpeg")
            || contentType.equals("image/png")
            || contentType.equals("image/jpg"))) {

            throw new RuntimeException("Only JPG / PNG images allowed");
        }

        // ✅ 2MB max size
        if (file.getSize() > 2 * 1024 * 1024) {
            throw new RuntimeException("Image size must be < 2MB");
        }

        // ✅ OUTSIDE CLASSPATH
        Path uploadDir = Paths.get("uploads");
        Files.createDirectories(uploadDir);

        String fileName =
                System.currentTimeMillis() + "_" + file.getOriginalFilename();

        Path filePath = uploadDir.resolve(fileName);

        Files.copy(
            file.getInputStream(),
            filePath,
            StandardCopyOption.REPLACE_EXISTING
        );

        String imageUrl = "/uploads/" + fileName;

        me.setProfileImage(imageUrl);
        userRepository.save(me);

        return ResponseEntity.ok(imageUrl);
    }
}
