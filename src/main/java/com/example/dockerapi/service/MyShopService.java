package com.example.dockerapi.service;

import com.example.dockerapi.dto.shop.ShopResponse;
import com.example.dockerapi.dto.shop.MyShopUpdateRequest;
import com.example.dockerapi.mapper.ShopMapper;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

/** ログイン中の店舗の情報 */
@Service
public class MyShopService {

    private final LoginSession loginSession;
    private final ShopReader shopReader;
    private final ShopMapper shopMapper;

    public MyShopService(LoginSession loginSession, ShopReader shopReader, ShopMapper shopMapper) {
        this.loginSession = loginSession;
        this.shopReader = shopReader;
        this.shopMapper = shopMapper;
    }

    public ShopResponse getMyShop() {
        return shopReader.getById(loginSession.requireShopId());
    }

    @Transactional
    public ShopResponse updateMyShop(MyShopUpdateRequest request) {
        Long shopId = loginSession.requireShopId();
        shopMapper.updateByShop(shopId, request);
        return shopReader.getById(shopId);
    }
}
