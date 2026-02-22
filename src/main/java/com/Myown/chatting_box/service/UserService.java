package com.Myown.chatting_box.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.Myown.chatting_box.entity.User;
import com.Myown.chatting_box.repository.UserRepository;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepo;

    // ================= GET LOGGED-IN USER =================
    // 🔐 Blocks deleted users completely
    public User getUserByEmail(String email) {
        return userRepo.findByEmailAndDeletedFalse(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found or account deleted"));
    }

    // ================= GET ALL VERIFIED + ACTIVE USERS =================
    
    // 👥 Used for user list / start chat
    public List<User> getAllVerifiedUsers() {
        return userRepo.findByVerifiedTrueAndDeletedFalse();
    }
    
    public User getUserById(Long id) {
        return userRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
