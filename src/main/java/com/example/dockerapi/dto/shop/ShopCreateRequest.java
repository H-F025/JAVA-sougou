package com.example.dockerapi.dto.shop;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** 管理者が店舗を登録する時に受け取るデータ */
public record ShopCreateRequest(
        @Schema(description = "店舗名", example = "焼き鳥居酒屋 太郎")
        @NotBlank @Size(max = 50)
        String name,

        @Schema(description = "担当者名", example = "山田 太郎")
        @NotBlank @Size(max = 50)
        String managerName,

        @Schema(description = "メールアドレス", example = "yakitori@example.com")
        @NotBlank @Email @Size(max = 100)
        String email,

        @Schema(description = "電話番号", example = "03-1234-5678")
        @NotBlank @Size(max = 20)
        @Pattern(regexp = "^[0-9-]+$")
        String phone,

        @Schema(description = "住所", example = "東京都渋谷区恵比寿1-2-3")
        @NotBlank @Size(max = 100)
        String address
) {}
