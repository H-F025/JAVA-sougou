package com.example.dockerapi.dto.shop;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** 店舗が新規登録する時に受け取るデータ */
public record ShopSignUpRequest(
        @Schema(description = "店舗名", example = "焼き鳥居酒屋 太郎")
        @NotBlank @Size(max = 50)
        String name,

        @Schema(description = "メールアドレス", example = "yakitori@example.com")
        @NotBlank @Email @Size(max = 100)
        String email,

        @Schema(description = "担当者名", example = "山田 太郎")
        @NotBlank @Size(max = 50)
        String managerName,

        @Schema(description = "パスワード（8〜100文字）", example = "password123")
        @NotBlank @Size(min = 8, max = 100)
        String password
) {}
