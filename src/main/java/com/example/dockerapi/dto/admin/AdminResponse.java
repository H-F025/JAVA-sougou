package com.example.dockerapi.dto.admin;

import io.swagger.v3.oas.annotations.media.Schema;

/** 管理者の情報 */
public record AdminResponse(
        @Schema(description = "管理者ID", example = "1")
        Long adminId,

        @Schema(description = "管理者名", example = "管理者 太郎")
        String name
) {}
