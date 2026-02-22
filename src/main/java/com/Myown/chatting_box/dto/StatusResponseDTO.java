package com.Myown.chatting_box.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
public class StatusResponseDTO {

    private Long id;
    private Long userId;

    private String displayName;
    private String profileImage;

    private String imageUrl;
    private String content; 
    private LocalDateTime createdAt;

    private List<ViewerDTO> viewers; 
}
