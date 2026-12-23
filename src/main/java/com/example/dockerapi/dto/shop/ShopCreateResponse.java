package com.example.dockerapi.dto.shop;

/** 店舗登録の結果。仮パスワードはこの時だけ返す */
public record ShopCreateResponse(ShopResponse shop, String tempPassword) {}
