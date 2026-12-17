package com.example.dockerapi.dto.shop;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

/** 緯度・経度 */
public record LatLng(
        @Schema(description = "緯度", example = "35.6478")
        @NotNull @DecimalMin("-90") @DecimalMax("90")
        Double lat,

        @Schema(description = "経度", example = "139.7112")
        @NotNull @DecimalMin("-180") @DecimalMax("180")
        Double lng
) {}
