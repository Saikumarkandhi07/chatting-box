package com.Myown.chatting_box.controller;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.Myown.chatting_box.entity.User;
import com.Myown.chatting_box.repository.UserRepository;
import com.Myown.chatting_box.service.BlockService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/block")
@RequiredArgsConstructor
public class BlockController {

    private final BlockService blockService;

    @PostMapping("/{userId}")
    public void blockUser(@PathVariable Long userId,
                          Authentication authentication) {

        User me = (User) authentication.getPrincipal();

        blockService.blockUser(me.getId(), userId);
    }

    @DeleteMapping("/{userId}")
    public void unblockUser(@PathVariable Long userId,
                            Authentication authentication) {

        User me = (User) authentication.getPrincipal();

        blockService.unblockUser(me.getId(), userId);
    }

    @GetMapping("/status/{userId}")
    public boolean isBlocked(@PathVariable Long userId,
                             Authentication authentication) {

        User me = (User) authentication.getPrincipal();

        return blockService.didIBlock(me.getId(), userId);
    }

    @GetMapping("/list")
    public List<User> getBlockedList(Authentication authentication) {

        User me = (User) authentication.getPrincipal();

        return blockService.getBlockedUsers(me.getId());
    }
}
