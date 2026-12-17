package com.example.dockerapi.dto.admin;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** 管理者ログインで受け取るデータ */
public record AdminLoginRequest(
        @Schema(description = "メールアドレス", example = "admin@example.com")
        @NotBlank @Size(max = 100)
        String email,

        @Schema(description = "パスワード", example = "password123")
        @NotBlank @Size(max = 100)
        String password
) {}
