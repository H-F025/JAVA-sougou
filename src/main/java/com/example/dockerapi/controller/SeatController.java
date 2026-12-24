package com.example.dockerapi.controller;

import com.example.dockerapi.dto.shop.SeatTypesSaveRequest;
import com.example.dockerapi.dto.shop.ShopResponse;
import com.example.dockerapi.service.SeatService;
import com.example.dockerapi.dto.shop.SeatUsageRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/** 座席の登録と空席の更新 */
@RestController
@RequestMapping("/api/shop/seat")
public class SeatController {

    private final SeatService seatService;

    public SeatController(SeatService seatService) {
        this.seatService = seatService;
    }

    /** A016 座席情報保存 */
    @PutMapping
    public ShopResponse saveSeatTypes(@Valid @RequestBody SeatTypesSaveRequest request) {
        return seatService.saveSeatTypes(request.seatTypes());
    }

    /** A017 空席更新 */
    @PatchMapping("/{seatId}")
    public ShopResponse updateSeatUsage(
            @PathVariable("seatId") String seatId, @Valid @RequestBody SeatUsageRequest request) {
        return seatService.updateSeatUsage(seatId, request.inUse());
    }
}
