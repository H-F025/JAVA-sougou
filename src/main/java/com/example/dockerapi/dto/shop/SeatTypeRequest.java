package com.example.dockerapi.dto.shop;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** 座席1種類分の入力。新しい座席の id は、DB にない値でよい */
public record SeatTypeRequest(
        String id,

        @NotBlank(message = "座席名を入力してください")
        @Size(max = 50, message = "座席名は50文字以内で入力してください")
        String name,

        @NotNull(message = "1席あたりの人数を入力してください")
        @Min(value = 1, message = "1席あたりの人数は1以上で入力してください")
        Integer capacity,

        @NotNull(message = "席数を入力してください")
        @Min(value = 1, message = "席数は1〜99で入力してください")
        @Max(value = 99, message = "席数は1〜99で入力してください")
        Integer total,

        @NotNull(message = "利用中の数を入力してください")
        @Min(value = 0, message = "利用中の数は0以上で入力してください")
        Integer inUse
) {}
