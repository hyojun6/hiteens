package com.graduationproject.hiteens.concern.dto;

import lombok.*;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReceiveConcernResponse {
    private Long roomId;
    private Long concernId;
    private String title;
    private String content;
    private Long userId;
    private String userName;
}
