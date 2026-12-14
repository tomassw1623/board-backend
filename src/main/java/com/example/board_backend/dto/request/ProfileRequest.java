package com.example.board_backend.dto.request;

import jakarta.validation.constraints.*;

public record ProfileRequest(
        @NotBlank @Size(min = 2, max = 20, message = "닉네임은 2~20자여야 합니다.") String nickname,
        @NotBlank(message = "현재 비밀번호를 입력해주세요.") String currentPassword,
        @Size(min = 8, max = 64, message = "새 비밀번호는 8~64자여야 합니다.") String newPassword
) {}
