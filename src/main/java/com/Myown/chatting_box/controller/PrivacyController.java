package com.Myown.chatting_box.controller;

import java.security.Principal;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import lombok.RequiredArgsConstructor;

import com.Myown.chatting_box.dto.PrivacySettingsDto;
import com.Myown.chatting_box.entity.User;
import com.Myown.chatting_box.service.PrivacyService;

@RestController
@RequestMapping("/api/privacy")
@RequiredArgsConstructor
@CrossOrigin
public class PrivacyController {

    private final PrivacyService privacyService;

    @GetMapping
    public PrivacySettingsDto getPrivacy(Authentication authentication) {

        User me = (User) authentication.getPrincipal();

        return privacyService.getPrivacy(me.getEmail());
    }

    @PutMapping
    public PrivacySettingsDto updatePrivacy(
            @RequestBody PrivacySettingsDto dto,
            Authentication authentication) {

        User me = (User) authentication.getPrincipal();

        return privacyService.updatePrivacy(me.getEmail(), dto);
    }
}