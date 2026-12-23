package com.example.dockerapi.dto.shop;

/** 座席1種類分 */
public record SeatTypeResponse(String id, String name, Integer capacity, Integer total, Integer inUse) {}