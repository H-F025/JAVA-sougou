package com.example.dockerapi.controller;

import com.example.dockerapi.dto.shop.MyShopUpdateRequest;
import com.example.dockerapi.dto.shop.PasswordChangeRequest;
import com.example.dockerapi.dto.shop.ShopLoginRequest;
import com.example.dockerapi.dto.shop.ShopLoginResponse;
import com.example.dockerapi.dto.shop.ShopResponse;
import com.example.dockerapi.dto.shop.ShopSignUpRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@Tag(name = "店舗：アカウント", description = "店舗の新規登録・ログイン・店舗情報")
@RestController
@RequestMapping("/api/shop")
public class ShopAccountController {

    @Operation(summary = "A010 店舗新規登録API", description = "審査中の状態で登録する")
    @ApiResponse(responseCode = "201", description = "作成成功")
    @ApiResponse(responseCode = "400", description = "入力エラー", content = @Content)
    @ApiResponse(responseCode = "409", description = "メールアドレスが登録済み", content = @Content)
    @ApiResponse(responseCode = "500", description = "サーバーエラー", content = @Content)
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping("/new")
    public ShopResponse signUp(@Valid @RequestBody ShopSignUpRequest request) {
        throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED, "未実装");
    }

    @Operation(summary = "A011 店舗ログインAPI")
    @ApiResponse(responseCode = "200", description = "成功")
    @ApiResponse(responseCode = "400", description = "入力エラー", content = @Content)
    @ApiResponse(responseCode = "401", description = "メールアドレスまたはパスワードが違う", content = @Content)
    @ApiResponse(responseCode = "403", description = "審査中のためログインできない", content = @Content)
    @ApiResponse(responseCode = "500", description = "サーバーエラー", content = @Content)
    @PostMapping("/login")
    public ShopLoginResponse login(@Valid @RequestBody ShopLoginRequest request) {
        throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED, "未実装");
    }

    @Operation(summary = "A012 店舗ログアウトAPI", description = "店舗ログイン必須")
    @ApiResponse(responseCode = "200", description = "成功")
    @ApiResponse(responseCode = "401", description = "未ログイン", content = @Content)
    @ApiResponse(responseCode = "500", description = "サーバーエラー", content = @Content)
    @PostMapping("/logout")
    public void logout() {
        throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED, "未実装");
    }

    @Operation(summary = "A013 自店舗情報取得API", description = "店舗ログイン必須")
    @ApiResponse(responseCode = "200", description = "成功")
    @ApiResponse(responseCode = "401", description = "未ログイン", content = @Content)
    @ApiResponse(responseCode = "500", description = "サーバーエラー", content = @Content)
    @GetMapping
    public ShopResponse getMyShop() {
        throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED, "未実装");
    }

    @Operation(summary = "A014 自店舗情報更新API", description = "店舗ログイン必須。変更する項目だけ送る")
    @ApiResponse(responseCode = "200", description = "成功")
    @ApiResponse(responseCode = "400", description = "入力エラー", content = @Content)
    @ApiResponse(responseCode = "401", description = "未ログイン", content = @Content)
    @ApiResponse(responseCode = "413", description = "画像のサイズが大きすぎる", content = @Content)
    @ApiResponse(responseCode = "500", description = "サーバーエラー", content = @Content)
    @PatchMapping
    public ShopResponse updateMyShop(@Valid @RequestBody MyShopUpdateRequest request) {
        throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED, "未実装");
    }

    @Operation(summary = "A015 パスワード変更API", description = "店舗ログイン必須")
    @ApiResponse(responseCode = "200", description = "成功")
    @ApiResponse(responseCode = "400", description = "入力エラー、または現在のパスワードが違う", content = @Content)
    @ApiResponse(responseCode = "401", description = "未ログイン", content = @Content)
    @ApiResponse(responseCode = "500", description = "サーバーエラー", content = @Content)
    @PatchMapping("/password")
    public void changePassword(@Valid @RequestBody PasswordChangeRequest request) {
        throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED, "未実装");
    }
}
