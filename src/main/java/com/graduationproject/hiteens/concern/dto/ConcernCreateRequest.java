package com.graduationproject.hiteens.concern.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ConcernCreateRequest {

    @NotBlank(message = "고민 제목은 필수입니다.")
    private String title;

    @NotBlank(message = "고민 내용은 필수입니다.")
    private String content;
}
