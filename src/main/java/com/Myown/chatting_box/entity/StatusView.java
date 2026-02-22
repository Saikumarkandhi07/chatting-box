package com.Myown.chatting_box.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
    name = "status_view",
    uniqueConstraints = @UniqueConstraint(
        columnNames = {"status_id", "viewer_id"}
    )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StatusView {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "status_id", nullable = false)
    private Long statusId;

    @Column(name = "viewer_id", nullable = false)
    private Long viewerId;

    private LocalDateTime viewedAt;
}
