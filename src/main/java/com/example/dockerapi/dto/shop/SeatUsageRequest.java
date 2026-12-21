package com.example.dockerapi.dto.shop;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** 空席更新で受け取るデータ */
public record SeatUsageRequest(
        @Schema(description = "利用中の数", example = "3")
        @NotNull @Min(0)
        Integer inUse
) {}
