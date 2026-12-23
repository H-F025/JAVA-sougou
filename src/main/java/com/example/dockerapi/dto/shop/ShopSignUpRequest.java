package com.example.dockerapi.dto.shop;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** 店舗が新規登録する時に受け取るデータ */
public record ShopSignUpRequest(
        @NotBlank(message = "店舗名を入力してください")
        @Size(max = 50, message = "店舗名は50文字以内で入力してください")
        String name,

        @NotBlank(message = "メールアドレスを入力してください")
        @Email(message = "メールアドレスの形式が正しくありません")
        @Size(max = 100, message = "メールアドレスは100文字以内で入力してください")
        String email,

        @NotBlank(message = "担当者名を入力してください")
        @Size(max = 50, message = "担当者名は50文字以内で入力してください")
        String managerName,

        @NotBlank(message = "パスワードを入力してください")
        @Size(min = 8, max = 100, message = "パスワードは8〜100文字で入力してください")
        String password
) {}