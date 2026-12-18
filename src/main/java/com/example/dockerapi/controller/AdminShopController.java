package com.example.dockerapi.controller;

import com.example.dockerapi.dto.shop.ShopCreateRequest;
import com.example.dockerapi.dto.shop.ShopCreateResponse;
import com.example.dockerapi.dto.shop.ShopResponse;
import com.example.dockerapi.dto.shop.ShopUpdateRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Tag(name = "管理者：店舗管理", description = "管理者が行う店舗の登録・更新・審査")
@RestController
@RequestMapping("/api/shops")
public class AdminShopController {

    @Operation(summary = "A004 店舗一覧取得API", description = "管理者ログイン必須")
    @ApiResponse(responseCode = "200", description = "成功")
    @ApiResponse(responseCode = "401", description = "未ログイン", content = @Content)
    @ApiResponse(responseCode = "500", description = "サーバーエラー", content = @Content)
    @GetMapping
    public List<ShopResponse> getShops() {
        throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED, "未実装");
    }

    @Operation(summary = "A005 店舗詳細取得API", description = "管理者ログイン必須")
    @ApiResponse(responseCode = "200", description = "成功")
    @ApiResponse(responseCode = "401", description = "未ログイン", content = @Content)
    @ApiResponse(responseCode = "404", description = "店舗が見つからない", content = @Content)
    @ApiResponse(responseCode = "500", description = "サーバーエラー", content = @Content)
    @GetMapping("/{id}")
    public ShopResponse getShop(
            @Parameter(description = "店舗ID", example = "A-001") @PathVariable String id) {
        throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED, "未実装");
    }

    @Operation(summary = "A006 店舗登録API", description = "管理者ログイン必須。仮パスワードはこの時だけ返す")
    @ApiResponse(responseCode = "201", description = "作成成功")
    @ApiResponse(responseCode = "400", description = "入力エラー", content = @Content)
    @ApiResponse(responseCode = "401", description = "未ログイン", content = @Content)
    @ApiResponse(responseCode = "409", description = "メールアドレスが登録済み", content = @Content)
    @ApiResponse(responseCode = "500", description = "サーバーエラー", content = @Content)
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public ShopCreateResponse createShop(@Valid @RequestBody ShopCreateRequest request) {
        throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED, "未実装");
    }

    @Operation(summary = "A007 店舗更新API", description = "管理者ログイン必須。変更する項目だけ送る")
    @ApiResponse(responseCode = "200", description = "成功")
    @ApiResponse(responseCode = "400", description = "入力エラー", content = @Content)
    @ApiResponse(responseCode = "401", description = "未ログイン", content = @Content)
    @ApiResponse(responseCode = "404", description = "店舗が見つからない", content = @Content)
    @ApiResponse(responseCode = "409", description = "メールアドレスが登録済み", content = @Content)
    @ApiResponse(responseCode = "500", description = "サーバーエラー", content = @Content)
    @PatchMapping("/{id}")
    public ShopResponse updateShop(
            @Parameter(description = "店舗ID", example = "A-001") @PathVariable String id,
            @Valid @RequestBody ShopUpdateRequest request) {
        throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED, "未実装");
    }

    @Operation(summary = "A008 審査承認API", description = "管理者ログイン必須")
    @ApiResponse(responseCode = "200", description = "成功")
    @ApiResponse(responseCode = "401", description = "未ログイン", content = @Content)
    @ApiResponse(responseCode = "404", description = "店舗が見つからない", content = @Content)
    @ApiResponse(responseCode = "409", description = "承認済み", content = @Content)
    @ApiResponse(responseCode = "500", description = "サーバーエラー", content = @Content)
    @PostMapping("/{id}/approve")
    public ShopResponse approveShop(
            @Parameter(description = "店舗ID", example = "A-001") @PathVariable String id) {
        throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED, "未実装");
    }

    @Operation(summary = "A009 店舗削除API", description = "管理者ログイン必須")
    @ApiResponse(responseCode = "200", description = "成功")
    @ApiResponse(responseCode = "401", description = "未ログイン", content = @Content)
    @ApiResponse(responseCode = "404", description = "店舗が見つからない", content = @Content)
    @ApiResponse(responseCode = "500", description = "サーバーエラー", content = @Content)
    @DeleteMapping("/{id}")
    public void deleteShop(
            @Parameter(description = "店舗ID", example = "A-001") @PathVariable String id) {
        throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED, "未実装");
    }
}
