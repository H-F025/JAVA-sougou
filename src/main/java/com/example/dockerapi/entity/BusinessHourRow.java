package com.example.dockerapi.entity;

import java.time.LocalTime;

/** business_hours テーブルの1件 */
public record BusinessHourRow(Long shopId, String day, LocalTime openTime, LocalTime closeTime, Boolean isHoliday) {}