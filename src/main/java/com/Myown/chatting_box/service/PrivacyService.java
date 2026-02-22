package com.Myown.chatting_box.service;

import org.springframework.stereotype.Service;

import com.Myown.chatting_box.dto.PrivacySettingsDto;
import com.Myown.chatting_box.entity.User;
import com.Myown.chatting_box.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PrivacyService {

    private final UserRepository userRepository;

    /* ================= GET PRIVACY ================= */

    public PrivacySettingsDto getPrivacy(String email) {

        User user = userRepository.findByEmailAndDeletedFalse(email)
                .orElseThrow(() -> new RuntimeException("User not found or deleted"));

        return mapToDto(user);
    }

    /* ================= UPDATE PRIVACY ================= */

    public PrivacySettingsDto updatePrivacy(String email, PrivacySettingsDto dto) {

        User user = userRepository.findByEmailAndDeletedFalse(email)
                .orElseThrow(() -> new RuntimeException("User not found or deleted"));

        // ✅ Directly set enum values
        user.setLastSeenPrivacy(dto.getLastSeenPrivacy());
        user.setProfilePhotoPrivacy(dto.getProfilePhotoPrivacy());
        user.setAboutPrivacy(dto.getAboutPrivacy());
        user.setReadReceipts(dto.isReadReceipts());

        userRepository.save(user);

        return mapToDto(user);
    }

    /* ================= PRIVATE HELPERS ================= */

    private PrivacySettingsDto mapToDto(User user) {
        return PrivacySettingsDto.builder()
                .lastSeenPrivacy(user.getLastSeenPrivacy())
                .profilePhotoPrivacy(user.getProfilePhotoPrivacy())
                .aboutPrivacy(user.getAboutPrivacy())
                .readReceipts(user.isReadReceipts())
                .build();
    }
}
