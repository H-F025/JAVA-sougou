package com.example.dockerapi.dto.shop;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** 座席1種類分の入力 */
public record SeatTypeRequest(
        @Schema(description = "座席ID。新しい座席はDBにないIDでOK", example = "1")
        String id,

        @Schema(description = "座席名", example = "カウンター")
        @NotBlank @Size(max = 50)
        String name,

        @Schema(description = "1席あたりの人数", example = "1")
        @NotNull @Min(1)
        Integer capacity,

        @Schema(description = "席数", example = "6")
        @NotNull @Min(1) @Max(99)
        Integer total,

        @Schema(description = "利用中の数", example = "4")
        @NotNull @Min(0)
        Integer inUse
) {}
