package com.example.dockerapi.entity;

/** 店舗ログインの確認に使うデータ */
public record ShopManagerLogin(Long id, Long shopId, String passwordHash, String accountStatus) {}
