package com.example.dockerapi.dto.shop;

import io.swagger.v3.oas.annotations.media.Schema;

/** 店舗登録の結果 */
public record ShopCreateResponse(
        @Schema(description = "登録した店舗")
        ShopResponse shop,

        @Schema(description = "仮パスワード。この時だけ返す", example = "Ab3dE6gH")
        String tempPassword
) {}
