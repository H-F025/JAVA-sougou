package com.example.dockerapi.controller;

import com.example.dockerapi.dto.shop.PublicShopResponse;
import com.example.dockerapi.service.PublicShopService;
import java.util.List;
import org.springframework.web.bind.annotation.*;

/** 顧客画面で使う API（ログイン不要） */
@RestController
@RequestMapping("/api/public/shops")
public class PublicShopController {

    private final PublicShopService publicShopService;

    public PublicShopController(PublicShopService publicShopService) {
        this.publicShopService = publicShopService;
    }

    /** A018 周辺店舗取得。radius を省略すると 200m */
    @GetMapping
    public List<PublicShopResponse> getNearbyShops(
            @RequestParam("lat") double lat,
            @RequestParam("lng") double lng,
            @RequestParam(name = "radius", defaultValue = "200") int radius) {
        return publicShopService.getNearbyShops(lat, lng, radius);
    }
}