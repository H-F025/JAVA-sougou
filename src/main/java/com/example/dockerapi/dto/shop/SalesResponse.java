package com.example.dockerapi.dto.shop;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.OffsetDateTime;

/** 1か月分の売上 */
public record SalesResponse(
        @Schema(description = "対象の月", example = "2026-11")
        String month,

        @Schema(description = "売上（円）", example = "1500000")
        Integer amount,

        @Schema(description = "更新日時")
        OffsetDateTime updatedAt
) {}
