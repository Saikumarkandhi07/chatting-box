package com.Myown.chatting_box.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.Myown.chatting_box.entity.Status;

public interface StatusRepository extends JpaRepository<Status, Long> {

    // Active statuses (for API)
    List<Status> findByExpiresAtAfter(LocalDateTime now);

    // Expired statuses (for scheduler)
    List<Status> findByExpiresAtBefore(LocalDateTime now);

    // Optional direct delete (if needed)
    void deleteByExpiresAtBefore(LocalDateTime now);
    
    Optional<Status> findByIdAndUserId(Long id, Long userId);
    
    
}
