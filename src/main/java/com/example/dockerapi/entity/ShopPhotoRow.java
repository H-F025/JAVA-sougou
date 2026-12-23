package com.example.dockerapi.entity;

/** shop_photos テーブルの1件。imageUrl には保存したファイル名が入る */
public record ShopPhotoRow(Long shopId, String imageUrl) {}
