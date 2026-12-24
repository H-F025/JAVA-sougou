package com.example.dockerapi.dto.shop;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** 空席更新で受け取るデータ */
public record SeatUsageRequest(
        @NotNull(message = "利用中の数を入力してください")
        @Min(value = 0, message = "利用中の数は0以上で入力してください")
        Integer inUse
) {}
