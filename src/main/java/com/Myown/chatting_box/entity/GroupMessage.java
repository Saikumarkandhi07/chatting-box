package com.Myown.chatting_box.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Setter
@Getter
@Table(name = "group_messages")
public class GroupMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long groupId;
    private Long senderId;
    private String senderName;
    
    @Column(length = 1000)
    private String message;

    @Enumerated(EnumType.STRING)
    private MessageStatus status; // SENT, DELIVERED, SEEN

    private LocalDateTime timestamp;
    
    private boolean deleted = false; 
    
    @Enumerated(EnumType.STRING)
    private MessageType type;
    
    @ManyToOne
    @JoinColumn(name = "reply_to_id")
    private GroupMessage replyTo;
    
}
