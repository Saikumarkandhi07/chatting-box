package com.Myown.chatting_box.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.Myown.chatting_box.dto.AccountInfoDto;
import com.Myown.chatting_box.dto.ChangePasswordDto;
import com.Myown.chatting_box.dto.ProfileDto;
import com.Myown.chatting_box.entity.User;
import com.Myown.chatting_box.service.AccountService;
import com.Myown.chatting_box.service.ProfileService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/account")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;
    private final ProfileService profileService;

    /* ================= CHANGE PASSWORD ================= */
    @PutMapping("/change-password")
    public String changePassword(
            Authentication authentication,
            @RequestBody ChangePasswordDto dto) {

        User me = (User) authentication.getPrincipal();

        accountService.changePassword(
                me.getEmail(),
                dto.getOldPassword(),
                dto.getNewPassword()
        );

        return "Password changed successfully";
    }

    /* ================= ACCOUNT INFO ================= */
    @GetMapping("/me")
    public AccountInfoDto getAccountInfo(Authentication authentication) {

        User me = (User) authentication.getPrincipal();

        ProfileDto profile = profileService.getMyProfile(me.getEmail());

        AccountInfoDto dto = new AccountInfoDto();
        dto.setId(me.getId());
        dto.setEmail(me.getEmail());
        dto.setPhone(me.getMobile());
        dto.setName(profile.getDisplayName());
        dto.setProfileImage(profile.getProfileImage());

        return dto;
    }

    /* ================= GET 2FA STATUS ================= */
    @GetMapping("/2fa/status")
    public boolean getTwoFactorStatus(Authentication authentication) {

        User me = (User) authentication.getPrincipal();
        return me.isTwoFactorEnabled();
    }

    /* ================= UPDATE 2FA STATUS ================= */
    @PutMapping("/2fa")
    public void updateTwoFactorStatus(
            Authentication authentication,
            @RequestParam boolean enabled) {

        User me = (User) authentication.getPrincipal();

        accountService.updateTwoFactor(me.getId(), enabled);
    }
}
