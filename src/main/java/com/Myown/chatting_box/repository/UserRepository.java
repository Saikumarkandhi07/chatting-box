package com.Myown.chatting_box.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.Myown.chatting_box.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {

    // 🔐 Login & JWT validation (BLOCK deleted users)
    Optional<User> findByEmailAndDeletedFalse(String email);

    // ❌ Prevent re-registration with same email
    boolean existsByEmail(String email);

    // ⚠️ Admin / internal use ONLY
    Optional<User> findByEmail(String email);

    // 👥 User list (ONLY verified + active users)
    List<User> findByVerifiedTrueAndDeletedFalse();

    // 📩 Messaging / group safety
    Optional<User> findByIdAndDeletedFalse(Long id);
}
