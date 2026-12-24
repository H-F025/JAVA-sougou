package com.example.dockerapi.controller;

import com.example.dockerapi.dto.shop.ShopResponse;
import com.example.dockerapi.service.MyShopService;
import com.example.dockerapi.dto.shop.MyShopUpdateRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/** ログイン中の店舗の情報 */
@RestController
@RequestMapping("/api/shop")
public class MyShopController {

    private final MyShopService myShopService;

    public MyShopController(MyShopService myShopService) {
        this.myShopService = myShopService;
    }

    /** A013 自店舗情報取得 */
    @GetMapping
    public ShopResponse getMyShop() {
        return myShopService.getMyShop();
    }

    /** A014 自店舗情報更新 */
    @PatchMapping
    public ShopResponse updateMyShop(@Valid @RequestBody MyShopUpdateRequest request) {
        return myShopService.updateMyShop(request);
    }
}
