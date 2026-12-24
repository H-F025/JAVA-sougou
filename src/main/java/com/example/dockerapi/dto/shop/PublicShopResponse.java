package com.example.dockerapi.dto.shop;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.OffsetDateTime;
import java.util.List;

/** 顧客に見せる店舗情報（担当者名・メールアドレスは含めない） */
public record PublicShopResponse(
        String id,
        String name,
        String phone,
        String genre,
        List<String> photos,
        String postalCode,
        String address,
        String building,
        String reservationUrl,
        @JsonProperty("isPublished") Boolean isPublished,
        List<BusinessHour> businessHours,
        String mapUrl,
        LatLng location,
        List<SeatTypeResponse> seatTypes,
        OffsetDateTime seatsUpdatedAt,
        String accountStatus,
        OffsetDateTime approvedAt,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {

        public static PublicShopResponse from(ShopResponse shop) {
        return new PublicShopResponse(
                shop.id(), shop.name(), shop.phone(), shop.genre(), shop.photos(), shop.postalCode(),
                shop.address(), shop.building(), shop.reservationUrl(), shop.isPublished(),
                shop.businessHours(), shop.mapUrl(), shop.location(), shop.seatTypes(),
                shop.seatsUpdatedAt(), shop.accountStatus(), shop.approvedAt(),
                shop.createdAt(), shop.updatedAt());
        }
}