package com.example.dockerapi.dto.shop;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** 店舗ログインで受け取るデータ */
public record ShopLoginRequest(
        @NotBlank(message = "メールアドレスを入力してください")
        @Size(max = 100, message = "メールアドレスは100文字以内で入力してください")
        String email,

        @NotBlank(message = "パスワードを入力してください")
        @Size(max = 100, message = "パスワードは100文字以内で入力してください")
        String password
) {}