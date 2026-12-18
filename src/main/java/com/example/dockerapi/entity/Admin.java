package com.example.dockerapi.entity;

/** admins テーブルの1件 */
public record Admin(Long id, String name, String passwordHash) {}
