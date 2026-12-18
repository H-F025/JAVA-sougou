package com.example.dockerapi.dto.shop;

import io.swagger.v3.oas.annotations.media.Schema;

/** 店舗ログインの結果 */
public record ShopLoginResponse(
        @Schema(description = "店舗ID", example = "A-001")
        String shopId
) {}
