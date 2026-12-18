package com.example.dockerapi.dto.common;

import io.swagger.v3.oas.annotations.media.Schema;

/** エラーの時に返すデータ */
public record ErrorResponse(
        @Schema(description = "エラー内容", example = "エラー内容")
        String message
) {}
