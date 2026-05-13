package com.graduationproject.hiteens.chat.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MessageRequest {

    @NotBlank(message = "메시지 내용은 필수입니다.")
    private String content;
}
