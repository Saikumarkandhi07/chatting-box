package com.Myown.chatting_box.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(
    name = "group_message_seen",
    uniqueConstraints = @UniqueConstraint(
        columnNames = { "message_id", "user_id" }
    )
)
public class GroupMessageSeen {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "message_id", nullable = false)
    private Long messageId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    private LocalDateTime seenAt;
}

