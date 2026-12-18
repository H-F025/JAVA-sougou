package com.example.dockerapi.controller;

import com.example.dockerapi.dto.shop.ShopResponse;
import com.example.dockerapi.service.AdminShopService;
import java.util.List;
import org.springframework.web.bind.annotation.*;

/** 管理者が行う店舗の登録・更新・審査 */
@RestController
@RequestMapping("/api/shops")
public class AdminShopController {

    private final AdminShopService adminShopService;

    public AdminShopController(AdminShopService adminShopService) {
        this.adminShopService = adminShopService;
    }

    /** A004 店舗一覧取得 */
    @GetMapping
    public List<ShopResponse> getShops() {
        return adminShopService.getShops();
    }

    /** A005 店舗詳細取得 */
    @GetMapping("/{id}")
    public ShopResponse getShop(@PathVariable("id") String id) {
        return adminShopService.getShop(id);
    }
}