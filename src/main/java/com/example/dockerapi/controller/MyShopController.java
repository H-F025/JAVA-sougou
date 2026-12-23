package com.example.dockerapi.controller;

import com.example.dockerapi.dto.shop.ShopResponse;
import com.example.dockerapi.service.MyShopService;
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
}
