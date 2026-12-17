package com.example.dockerapi.controller;

import com.example.dockerapi.dto.shop.PublicShopResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Tag(name = "顧客", description = "顧客画面で使うAPI（ログイン不要）")
@RestController
@RequestMapping("/api/public/shops")
public class PublicShopController {

    @Operation(summary = "A018 周辺店舗取得API", description = "掲載中の店舗だけを返す")
    @ApiResponse(responseCode = "200", description = "成功")
    @ApiResponse(responseCode = "400", description = "入力エラー", content = @Content)
    @ApiResponse(responseCode = "500", description = "サーバーエラー", content = @Content)
    @GetMapping
    public List<PublicShopResponse> getNearbyShops(
            @Parameter(description = "現在地の緯度", example = "35.6467")
            @RequestParam @DecimalMin("-90") @DecimalMax("90") Double lat,
            @Parameter(description = "現在地の経度", example = "139.7100")
            @RequestParam @DecimalMin("-180") @DecimalMax("180") Double lng,
            @Parameter(description = "検索する半径（m）", example = "200")
            @RequestParam(defaultValue = "200") @Min(1) @Max(1000) Integer radius) {
        throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED, "未実装");
    }
}
