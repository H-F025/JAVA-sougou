package com.example.dockerapi.dto.shop;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/** 1曜日分の営業時間。hours は「17:00~23:00」の形 */
public record BusinessHour(
        @NotNull(message = "曜日を入力してください")
        @Pattern(regexp = "^(mon|tue|wed|thu|fri|sat|sun)$", message = "曜日が正しくありません")
        String day,

        String hours,

        @NotNull(message = "定休日かどうかを入力してください")
        @JsonProperty("isHoliday")
        Boolean isHoliday
) {}