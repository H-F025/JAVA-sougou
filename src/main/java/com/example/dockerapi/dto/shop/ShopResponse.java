package com.example.dockerapi.dto.shop;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.OffsetDateTime;
import java.util.List;

/** 店舗情報。フロントの Shop 型と同じ形 */
public record ShopResponse(
        String id,
        String name,
        String managerName,
        String email,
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
) {}
