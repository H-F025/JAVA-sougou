package com.example.dockerapi.dto.shop;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;

/** 店舗が自分の情報を更新する時に受け取るデータ（変更する項目だけ） */
public record MyShopUpdateRequest(
        @Size(min = 1, max = 50, message = "店舗名は1〜50文字で入力してください")
        String name,

        @Pattern(regexp = "^[0-9-]*$", message = "電話番号は数字とハイフンで入力してください")
        @Size(max = 20, message = "電話番号は20文字以内で入力してください")
        String phone,

        @Pattern(regexp = "^(居酒屋|和食|洋食|イタリアン|ラーメン|焼肉|カフェ|その他)?$", message = "ジャンルが正しくありません")
        String genre,

        @Size(max = 3, message = "写真は3枚まで登録できます")
        List<String> photos,

        @Pattern(regexp = "^([0-9]{3}-[0-9]{4})?$", message = "郵便番号は 150-0013 の形で入力してください")
        String postalCode,

        @Size(max = 100, message = "住所は100文字以内で入力してください")
        String address,

        @Size(max = 100, message = "建物名は100文字以内で入力してください")
        String building,

        @Pattern(regexp = "^(https?://.*)?$", message = "予約サイトURLは http から始めてください")
        @Size(max = 2048, message = "予約サイトURLが長すぎます")
        String reservationUrl,

        @JsonProperty("isPublished")
        Boolean isPublished,

        @Valid
        @Size(min = 7, max = 7, message = "営業時間は7曜日分を送ってください")
        List<BusinessHour> businessHours,

        @Size(max = 2048, message = "GoogleマップURLが長すぎます")
        String mapUrl,

        @Valid
        LatLng location
) {}
