package com.example.dockerapi.dto.shop;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/** 座席情報をまとめて保存する時に受け取るデータ。空の配列でもよい */
public record SeatTypesSaveRequest(
        @NotNull(message = "座席を送ってください")
        @Valid
        List<SeatTypeRequest> seatTypes
) {}
