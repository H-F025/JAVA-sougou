package com.example.dockerapi.dto.shop;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** 管理者が店舗を更新する時に受け取るデータ（変更する項目だけ） */
public record ShopUpdateRequest(
        @Size(min = 1, max = 50, message = "店舗名は1〜50文字で入力してください")
        String name,

        @Size(min = 1, max = 50, message = "担当者名は1〜50文字で入力してください")
        String managerName,

        @Email(message = "メールアドレスの形式が正しくありません")
        @Size(min = 1, max = 100, message = "メールアドレスは1〜100文字で入力してください")
        String email,

        @Pattern(regexp = "^[0-9-]+$", message = "電話番号は数字とハイフンで入力してください")
        @Size(max = 20, message = "電話番号は20文字以内で入力してください")
        String phone,

        @Size(min = 1, max = 100, message = "住所は1〜100文字で入力してください")
        String address
) {}