package com.example.dockerapi.controller;

import com.example.dockerapi.dto.dev.DevMailResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Tag(name = "開発用", description = "送信したメールの確認（本番では使えない）")
@Profile("dev")
@RestController
@RequestMapping("/api/dev")
public class DevController {

    @Operation(summary = "A020 送信メール一覧取得API", description = "開発環境のみ")
    @ApiResponse(responseCode = "200", description = "成功")
    @ApiResponse(responseCode = "404", description = "本番環境", content = @Content)
    @ApiResponse(responseCode = "500", description = "サーバーエラー", content = @Content)
    @GetMapping("/mails")
    public List<DevMailResponse> getMails() {
        throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED, "未実装");
    }
}
