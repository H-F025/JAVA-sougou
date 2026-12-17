package com.example.dockerapi.dto.shop;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/** 座席情報をまとめて保存する時に受け取るデータ */
public record SeatTypesSaveRequest(
        @Schema(description = "座席の一覧。空の配列でもOK")
        @NotNull @Valid
        List<SeatTypeRequest> seatTypes
) {}
