package com.example.dockerapi.dto.shop;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** 1曜日分の営業時間 */
public record BusinessHour(
        @Schema(description = "曜日", example = "mon")
        @NotNull @Pattern(regexp = "^(mon|tue|wed|thu|fri|sat|sun)$")
        String day,

        @Schema(description = "営業時間。定休日以外は必須", example = "17:00~23:00")
        @Size(max = 20)
        String hours,

        @Schema(description = "定休日なら true", example = "false")
        @NotNull @JsonProperty("isHoliday")
        Boolean isHoliday
) {}
