package com.example.dockerapi.dto.shop;

import io.swagger.v3.oas.annotations.media.Schema;

/** 座席1種類分 */
public record SeatTypeResponse(
        @Schema(description = "座席ID", example = "1")
        String id,

        @Schema(description = "座席名", example = "カウンター")
        String name,

        @Schema(description = "1席あたりの人数", example = "1")
        Integer capacity,

        @Schema(description = "席数", example = "6")
        Integer total,

        @Schema(description = "利用中の数", example = "4")
        Integer inUse
) {}
