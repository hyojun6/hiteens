package com.graduationproject.hiteens.concern.dto;

import com.graduationproject.hiteens.concern.entity.ConcernRegistration;
import lombok.*;
import java.time.LocalDateTime;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConcernResponse {

    private Long registrationId;
    private Long userId;
    private String title;
    private String content;
    private LocalDateTime createdAt;

    public static ConcernResponse from(ConcernRegistration registration) {
        return ConcernResponse.builder()
                .registrationId(registration.getRegistrationId())
                .userId(registration.getUser().getUserId())
                .title(registration.getTitle())
                .content(registration.getContent())
                .createdAt(registration.getCreatedAt())
                .build();
    }
}
