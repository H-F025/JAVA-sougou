package com.example.dockerapi.controller;

import com.example.dockerapi.dto.admin.AdminLoginRequest;
import com.example.dockerapi.dto.admin.AdminResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@Tag(name = "管理者", description = "管理者のログイン・情報取得")
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Operation(summary = "A001 管理者ログインAPI")
    @ApiResponse(responseCode = "200", description = "成功")
    @ApiResponse(responseCode = "400", description = "入力エラー", content = @Content)
    @ApiResponse(responseCode = "401", description = "メールアドレスまたはパスワードが違う", content = @Content)
    @ApiResponse(responseCode = "500", description = "サーバーエラー", content = @Content)
    @PostMapping("/login")
    public AdminResponse login(@Valid @RequestBody AdminLoginRequest request) {
        throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED, "未実装");
    }

    @Operation(summary = "A002 管理者ログアウトAPI", description = "管理者ログイン必須")
    @ApiResponse(responseCode = "200", description = "成功")
    @ApiResponse(responseCode = "401", description = "未ログイン", content = @Content)
    @ApiResponse(responseCode = "500", description = "サーバーエラー", content = @Content)
    @PostMapping("/logout")
    public void logout() {
        throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED, "未実装");
    }

    @Operation(summary = "A003 管理者情報取得API", description = "管理者ログイン必須")
    @ApiResponse(responseCode = "200", description = "成功")
    @ApiResponse(responseCode = "401", description = "未ログイン", content = @Content)
    @ApiResponse(responseCode = "500", description = "サーバーエラー", content = @Content)
    @GetMapping
    public AdminResponse getAdmin() {
        throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED, "未実装");
    }
}
