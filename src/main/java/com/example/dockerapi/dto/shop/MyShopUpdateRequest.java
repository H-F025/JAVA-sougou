package com.example.dockerapi.dto.shop;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;

/** 店舗が自分の情報を更新する時に受け取るデータ（変更する項目だけ） */
public record MyShopUpdateRequest(
        @Schema(description = "店舗名", example = "焼き鳥居酒屋 太郎")
        @Size(min = 1, max = 50)
        String name,

        @Schema(description = "電話番号", example = "03-1234-5678")
        @Size(max = 20)
        @Pattern(regexp = "^[0-9-]*$")
        String phone,

        @Schema(description = "ジャンル", example = "居酒屋")
        @Pattern(regexp = "^(居酒屋|和食|洋食|イタリアン|ラーメン|焼肉|カフェ|その他)?$")
        String genre,

        @Schema(description = "写真（最大3枚）")
        @Size(max = 3)
        List<String> photos,

        @Schema(description = "郵便番号", example = "150-0013")
        @Pattern(regexp = "^([0-9]{3}-[0-9]{4})?$")
        String postalCode,

        @Schema(description = "住所", example = "東京都渋谷区恵比寿1-2-3")
        @Size(max = 100)
        String address,

        @Schema(description = "建物名", example = "恵比寿ビル 2F")
        @Size(max = 100)
        String building,

        @Schema(description = "予約サイトURL", example = "https://example.com/yakitori")
        @Size(max = 2048)
        @Pattern(regexp = "^(https?://.*)?$")
        String reservationUrl,

        @Schema(description = "マップに掲載するなら true", example = "true")
        @JsonProperty("isPublished")
        Boolean isPublished,

        @Schema(description = "営業時間（7曜日分）")
        @Valid @Size(min = 7, max = 7)
        List<BusinessHour> businessHours,

        @Schema(description = "GoogleマップURL", example = "https://www.google.com/maps?q=35.6478,139.7112")
        @Size(max = 2048)
        String mapUrl,

        @Schema(description = "店舗の位置")
        @Valid
        LatLng location
) {}
