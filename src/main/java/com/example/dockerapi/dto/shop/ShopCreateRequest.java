package com.example.dockerapi.dto.shop;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** 管理者が店舗を登録する時に受け取るデータ */
public record ShopCreateRequest(
        @NotBlank(message = "店舗名を入力してください")
        @Size(max = 50, message = "店舗名は50文字以内で入力してください")
        String name,

        @NotBlank(message = "担当者名を入力してください")
        @Size(max = 50, message = "担当者名は50文字以内で入力してください")
        String managerName,

        @NotBlank(message = "メールアドレスを入力してください")
        @Email(message = "メールアドレスの形式が正しくありません")
        @Size(max = 100, message = "メールアドレスは100文字以内で入力してください")
        String email,

        @NotBlank(message = "電話番号を入力してください")
        @Pattern(regexp = "^[0-9-]*$", message = "電話番号は数字とハイフンで入力してください")
        @Size(max = 20, message = "電話番号は20文字以内で入力してください")
        String phone,

        @NotBlank(message = "住所を入力してください")
        @Size(max = 100, message = "住所は100文字以内で入力してください")
        String address
) {}
