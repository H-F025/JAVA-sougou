package com.example.dockerapi.dto.dev;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.OffsetDateTime;

/** 送信したメール（開発用） */
public record DevMailResponse(
        @Schema(description = "メールID", example = "1")
        String id,

        @Schema(description = "宛先", example = "yakitori@example.com")
        String to,

        @Schema(description = "件名", example = "審査完了のお知らせ")
        String subject,

        @Schema(description = "本文", example = "審査が完了しました")
        String body,

        @Schema(description = "送信日時")
        OffsetDateTime sentAt
) {}
