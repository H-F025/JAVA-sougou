package com.example.dockerapi.service;

import com.example.dockerapi.dto.shop.ShopResponse;
import org.springframework.stereotype.Service;

/** ログイン中の店舗の情報 */
@Service
public class MyShopService {

    private final LoginSession loginSession;
    private final ShopReader shopReader;

    public MyShopService(LoginSession loginSession, ShopReader shopReader) {
        this.loginSession = loginSession;
        this.shopReader = shopReader;
    }

    public ShopResponse getMyShop() {
        return shopReader.getById(loginSession.requireShopId());
    }
}
