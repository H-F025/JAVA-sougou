package com.example.dockerapi.controller;

import com.example.dockerapi.dto.shop.SeatTypesSaveRequest;
import com.example.dockerapi.dto.shop.SeatUsageRequest;
import com.example.dockerapi.dto.shop.ShopResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@Tag(name = "店舗：座席", description = "座席の登録と空席の更新")
@RestController
@RequestMapping("/api/shop/seat")
public class ShopSeatController {

    @Operation(summary = "A016 座席情報保存API", description = "店舗ログイン必須。座席をまとめて保存する")
    @ApiResponse(responseCode = "200", description = "成功")
    @ApiResponse(responseCode = "400", description = "入力エラー", content = @Content)
    @ApiResponse(responseCode = "401", description = "未ログイン", content = @Content)
    @ApiResponse(responseCode = "500", description = "サーバーエラー", content = @Content)
    @PutMapping
    public ShopResponse saveSeatTypes(@Valid @RequestBody SeatTypesSaveRequest request) {
        throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED, "未実装");
    }

    @Operation(summary = "A017 空席更新API", description = "店舗ログイン必須。inUse は 0〜席数まで")
    @ApiResponse(responseCode = "200", description = "成功")
    @ApiResponse(responseCode = "400", description = "入力エラー", content = @Content)
    @ApiResponse(responseCode = "401", description = "未ログイン", content = @Content)
    @ApiResponse(responseCode = "404", description = "座席が見つからない", content = @Content)
    @ApiResponse(responseCode = "500", description = "サーバーエラー", content = @Content)
    @PatchMapping("/{seatId}")
    public ShopResponse updateSeatUsage(
            @Parameter(description = "座席ID", example = "1") @PathVariable String seatId,
            @Valid @RequestBody SeatUsageRequest request) {
        throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED, "未実装");
    }
}
