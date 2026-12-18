package com.example.dockerapi.entity;

import java.time.OffsetDateTime;

/** shops と代表の担当者をつなげた1件 */
public record ShopRow(
        Long id,
        String name,
        String managerName,
        String email,
        String phone,
        String genre,
        String postalCode,
        String address,
        String building,
        String reservationUrl,
        String mapUrl,
        Double lat,
        Double lng,
        Boolean isPublished,
        String accountStatus,
        OffsetDateTime approvedAt,
        OffsetDateTime seatsUpdatedAt,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {}