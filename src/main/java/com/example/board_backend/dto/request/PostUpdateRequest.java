package com.example.board_backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record PostUpdateRequest(
        @NotBlank(message = "제목을 입력해주세요.")
        @Size(max = 255, message = "제목은 255자 이하여야 합니다.")
        String title,

        @NotBlank(message = "내용을 입력해주세요.")
        @Size(max = 10000, message = "내용은 10,000자 이하여야 합니다.")
        String content,
        @Pattern(regexp = "자유|질문|정보", message = "분류를 확인해주세요.")
        String category,
        String image,
        Boolean removeImage
) {
    public PostUpdateRequest(String title, String content) {
        this(title, content, null, null, false);
    }
}