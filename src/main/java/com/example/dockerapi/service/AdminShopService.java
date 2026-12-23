package com.example.dockerapi.service;

import com.example.dockerapi.dto.shop.ShopResponse;
import java.util.List;
import org.springframework.stereotype.Service;
import com.example.dockerapi.util.ShopIds;

/** 管理者が行う店舗の登録・更新・審査 */
@Service
public class AdminShopService {

    private final LoginSession loginSession;
    private final ShopReader shopReader;

    public AdminShopService(LoginSession loginSession, ShopReader shopReader) {
        this.loginSession = loginSession;
        this.shopReader = shopReader;
    }

    public List<ShopResponse> getShops() {
        loginSession.requireAdminId();
        return shopReader.findAll();
    }

    public ShopResponse getShop(String shopId) {
        loginSession.requireAdminId();
        return shopReader.getById(ShopIds.toDb(shopId));
    }
}