package com.Myown.chatting_box.dto;

import com.Myown.chatting_box.entity.PrivacyType;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PrivacySettingsDto {

    private PrivacyType lastSeenPrivacy;
    private PrivacyType profilePhotoPrivacy;
    private PrivacyType aboutPrivacy;
    private boolean readReceipts;
}
