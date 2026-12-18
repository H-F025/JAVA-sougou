package com.example.dockerapi.dto.shop;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.OffsetDateTime;
import java.util.List;

/** 店舗情報。フロントの Shop 型と同じ形 */
public record ShopResponse(
        @Schema(description = "店舗ID", example = "A-001")
        String id,

        @Schema(description = "店舗名", example = "焼き鳥居酒屋 太郎")
        String name,

        @Schema(description = "担当者名", example = "山田 太郎")
        String managerName,

        @Schema(description = "メールアドレス", example = "yakitori@example.com")
        String email,

        @Schema(description = "電話番号", example = "03-1234-5678")
        String phone,

        @Schema(description = "ジャンル。未入力なら空文字", example = "居酒屋")
        String genre,

        @Schema(description = "写真（最大3枚）")
        List<String> photos,

        @Schema(description = "郵便番号", example = "150-0013")
        String postalCode,

        @Schema(description = "住所", example = "東京都渋谷区恵比寿1-2-3")
        String address,

        @Schema(description = "建物名", example = "恵比寿ビル 2F")
        String building,

        @Schema(description = "予約サイトURL", example = "https://example.com/yakitori")
        String reservationUrl,

        @Schema(description = "マップに掲載するなら true", example = "true")
        @JsonProperty("isPublished")
        Boolean isPublished,

        @Schema(description = "営業時間（7曜日分）")
        List<BusinessHour> businessHours,

        @Schema(description = "GoogleマップURL", example = "https://www.google.com/maps?q=35.6478,139.7112")
        String mapUrl,

        @Schema(description = "店舗の位置。未登録なら null")
        LatLng location,

        @Schema(description = "座席")
        List<SeatTypeResponse> seatTypes,

        @Schema(description = "空席の最終更新日時。未更新なら null")
        OffsetDateTime seatsUpdatedAt,

        @Schema(description = "登録状況（pending＝審査中、registered＝登録済み）", allowableValues = {"pending", "registered"}, example = "registered")
        String accountStatus,

        @Schema(description = "承認日時。審査中なら null")
        OffsetDateTime approvedAt,

        @Schema(description = "作成日時")
        OffsetDateTime createdAt,

        @Schema(description = "更新日時")
        OffsetDateTime updatedAt
) {}
