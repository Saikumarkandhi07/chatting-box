package com.Myown.chatting_box.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ViewerDTO {

    private Long id;
    private String displayName;
    private String profileImage;
}
