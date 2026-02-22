package com.Myown.chatting_box.controller;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.Myown.chatting_box.dto.UserPublicDto;
import com.Myown.chatting_box.dto.UserStatusDto;
import com.Myown.chatting_box.entity.User;
import com.Myown.chatting_box.service.UserService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/users")
@CrossOrigin
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /* ================= GET LOGGED-IN USER ================= */
    @GetMapping("/me")
    public User getMe(Authentication authentication) {

        User viewer = (User) authentication.getPrincipal();
        return viewer;
    }

    /* ================= GET ALL USERS (EXCEPT ME) ================= */
    @GetMapping
    public List<UserPublicDto> getUsers(Authentication authentication) {

        User viewer = (User) authentication.getPrincipal();

        return userService.getAllVerifiedUsers()
                .stream()
                .filter(u -> !u.getId().equals(viewer.getId()))
                .map(target -> applyPrivacy(target, viewer))
                .toList();
    }

    /* ================= GET USER STATUS ================= */
    @GetMapping("/{id}/status")
    public UserStatusDto getUserStatus(@PathVariable Long id,
                                       Authentication authentication) {

        User viewer = (User) authentication.getPrincipal();
        User target = userService.getUserById(id);

        boolean canSeeLastSeen = switch (target.getLastSeenPrivacy()) {
            case EVERYONE -> true;
            case MY_CONTACTS -> haveChattedBefore(target, viewer);
            case NOBODY -> false;
        };

        return new UserStatusDto(
                canSeeLastSeen ? target.isOnline() : false,
                canSeeLastSeen ? target.getLastSeen() : null
        );
    }

    /* ================= PRIVACY HELPER ================= */

    private boolean haveChattedBefore(User user1, User user2) {
        // You can later connect this to messageRepo
        return true;
    }

    private UserPublicDto applyPrivacy(User target, User viewer) {

        boolean canSeeLastSeen = switch (target.getLastSeenPrivacy()) {
            case EVERYONE -> true;
            case MY_CONTACTS -> haveChattedBefore(target, viewer);
            case NOBODY -> false;
        };

        boolean canSeeAbout = switch (target.getAboutPrivacy()) {
            case EVERYONE -> true;
            case MY_CONTACTS -> haveChattedBefore(target, viewer);
            case NOBODY -> false;
        };

        boolean canSeeProfilePhoto = switch (target.getProfilePhotoPrivacy()) {
            case EVERYONE -> true;
            case MY_CONTACTS -> haveChattedBefore(target, viewer);
            case NOBODY -> false;
        };

        return UserPublicDto.builder()
                .id(target.getId())
                .username(target.getUsername())
                .displayName(target.getDisplayName())
                .about(canSeeAbout ? target.getAbout() : null)
                .profileImage(canSeeProfilePhoto ? target.getProfileImage() : null)
                .online(canSeeLastSeen ? target.isOnline() : false)
                .lastSeen(canSeeLastSeen ? target.getLastSeen() : null)
                .build();
    }
}
