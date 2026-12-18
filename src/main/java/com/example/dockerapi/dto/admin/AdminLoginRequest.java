package com.example.dockerapi.dto.admin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** 管理者ログインで受け取るデータ */
public record AdminLoginRequest(
        @NotBlank(message = "メールアドレスを入力してください")
        @Size(max = 100, message = "メールアドレスは100文字以内で入力してください")
        String email,

        @NotBlank(message = "パスワードを入力してください")
        @Size(max = 100, message = "パスワードは100文字以内で入力してください")
        String password
) {}
