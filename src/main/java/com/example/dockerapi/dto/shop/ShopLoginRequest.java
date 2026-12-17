package com.example.dockerapi.dto.shop;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** 店舗ログインで受け取るデータ */
public record ShopLoginRequest(
        @Schema(description = "メールアドレス", example = "yakitori@example.com")
        @NotBlank @Size(max = 100)
        String email,

        @Schema(description = "パスワード", example = "password123")
        @NotBlank @Size(max = 100)
        String password
) {}
