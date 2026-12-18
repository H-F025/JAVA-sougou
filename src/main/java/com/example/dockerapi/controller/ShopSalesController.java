package com.example.dockerapi.controller;

import com.example.dockerapi.dto.shop.SalesResponse;
import com.example.dockerapi.dto.shop.SalesSaveRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Tag(name = "店舗：月間売上", description = "月次レポートに使う月間売上の入力")
@RestController
@RequestMapping("/api/shop/sales")
public class ShopSalesController {

    @Operation(summary = "A019 月間売上一覧取得API", description = "店舗ログイン必須。新しい月から順に返す")
    @ApiResponse(responseCode = "200", description = "成功")
    @ApiResponse(responseCode = "401", description = "未ログイン", content = @Content)
    @ApiResponse(responseCode = "500", description = "サーバーエラー", content = @Content)
    @GetMapping
    public List<SalesResponse> getSales() {
        throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED, "未実装");
    }

    @Operation(summary = "A021 月間売上保存API", description = "店舗ログイン必須。登録済みの月は上書きする")
    @ApiResponse(responseCode = "200", description = "成功")
    @ApiResponse(responseCode = "400", description = "入力エラー", content = @Content)
    @ApiResponse(responseCode = "401", description = "未ログイン", content = @Content)
    @ApiResponse(responseCode = "500", description = "サーバーエラー", content = @Content)
    @PutMapping("/{month}")
    public SalesResponse saveSales(
            @Parameter(description = "対象の月（YYYY-MM）", example = "2026-11")
            @PathVariable @Pattern(regexp = "^[0-9]{4}-(0[1-9]|1[0-2])$") String month,
            @Valid @RequestBody SalesSaveRequest request) {
        throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED, "未実装");
    }
}
