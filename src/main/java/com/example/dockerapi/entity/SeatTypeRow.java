package com.example.dockerapi.entity;

/** seat_types テーブルの1件 */
public record SeatTypeRow(Long id, Long shopId, String name, Integer capacity, Integer total, Integer inUse) {}