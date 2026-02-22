package com.Myown.chatting_box.service;

import org.springframework.stereotype.Service;

import com.Myown.chatting_box.dto.ProfileDto;
import com.Myown.chatting_box.entity.User;
import com.Myown.chatting_box.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final UserRepository userRepository;

    // ================= GET PROFILE =================
    public ProfileDto getMyProfile(String email) {

        User user = userRepository
                .findByEmailAndDeletedFalse(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found or deleted"));

        return mapToDto(user);
    }

    // ================= UPDATE PROFILE =================
    public ProfileDto updateProfile(String email, ProfileDto dto) {

        User user = userRepository
                .findByEmailAndDeletedFalse(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found or deleted"));

        user.setDisplayName(dto.getDisplayName());
        user.setAbout(dto.getAbout());

        userRepository.save(user);

        return mapToDto(user);
    }

    // ================= UPDATE PROFILE IMAGE =================
    public String updateProfileImage(String email, String imageUrl) {

        User user = userRepository
                .findByEmailAndDeletedFalse(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found or deleted"));

        user.setProfileImage(imageUrl);
        userRepository.save(user);

        return imageUrl;
    }

    // ================= DTO MAPPER =================
    private ProfileDto mapToDto(User user) {
        ProfileDto dto = new ProfileDto();
        dto.setId(user.getId());
        dto.setEmail(user.getEmail());
        dto.setUsername(user.getUsername());
        dto.setDisplayName(user.getDisplayName());
        dto.setAbout(user.getAbout());
        dto.setProfileImage(user.getProfileImage());
        return dto;
    }
}
