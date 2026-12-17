package com.example.dockerapi.dto.shop;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** 月間売上の保存で受け取るデータ */
public record SalesSaveRequest(
        @Schema(description = "売上（円）", example = "1500000")
        @NotNull @Min(0) @Max(999999999)
        Integer amount
) {}
