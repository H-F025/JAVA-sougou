package com.example.dockerapi.service;

import com.example.dockerapi.dto.shop.ShopResponse;
import com.example.dockerapi.dto.shop.ShopSignUpRequest;
import com.example.dockerapi.entity.NewShop;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 店舗の新規登録・ログイン・パスワード変更 */
@Service
public class ShopAccountService {

    private final ShopRegistrar shopRegistrar;
    private final ShopReader shopReader;

    public ShopAccountService(ShopRegistrar shopRegistrar, ShopReader shopReader) {
        this.shopRegistrar = shopRegistrar;
        this.shopReader = shopReader;
    }

    @Transactional
    public ShopResponse signUp(ShopSignUpRequest request) {
        Long id = shopRegistrar.register(
                new NewShop(request.name(), "", "", "pending"),
                request.managerName(), request.email(), request.password());
        return shopReader.getById(id);
    }
}