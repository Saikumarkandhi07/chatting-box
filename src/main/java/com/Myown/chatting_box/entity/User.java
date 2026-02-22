package com.Myown.chatting_box.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(
    name = "users",
    uniqueConstraints = @UniqueConstraint(columnNames = "email")
)
@Setter
@Getter
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // =========================
    // Auth related
    // =========================
    private String username;

    @Column(nullable = false, unique = true)
    private String email;

    private String mobile;
    private String password;

    private boolean verified;
    private String verificationCode;
    private LocalDateTime otpExpiry;

    // =========================
    // Profile related
    // =========================
    private String displayName;

    @Column(length = 200)
    private String about;

    private String profileImage;

    private LocalDateTime lastSeen;

    @Column(nullable = false)
    private boolean online = false;

    // =========================
    // 🔐 PRIVACY SETTINGS
    // =========================

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PrivacyType lastSeenPrivacy = PrivacyType.EVERYONE;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PrivacyType profilePhotoPrivacy = PrivacyType.EVERYONE;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PrivacyType aboutPrivacy = PrivacyType.EVERYONE;

    @Column(nullable = false)
    private boolean readReceipts = true;

    // =========================
    // Two-Step Verification
    // =========================
    @Column(nullable = false)
    private boolean twoFactorEnabled = false;

    // Soft delete
    @Column(nullable = false)
    private boolean deleted = false;
}
