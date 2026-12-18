package com.example.dockerapi.dto.shop;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** パスワード変更で受け取るデータ */
public record PasswordChangeRequest(
        @Schema(description = "現在のパスワード", example = "password123")
        @NotBlank
        String currentPassword,

        @Schema(description = "新しいパスワード（8〜100文字）", example = "newPassword456")
        @NotBlank @Size(min = 8, max = 100)
        String newPassword
) {}
