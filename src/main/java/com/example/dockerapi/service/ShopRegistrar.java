package com.example.dockerapi.service;

import com.example.dockerapi.entity.NewShop;
import com.example.dockerapi.exception.ApiException;
import com.example.dockerapi.mapper.ShopManagerMapper;
import com.example.dockerapi.mapper.ShopMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

/** 店舗・代表の担当者・営業時間をまとめて登録する */
@Component
public class ShopRegistrar {

    private final ShopMapper shopMapper;
    private final ShopManagerMapper shopManagerMapper;
    private final PasswordHasher passwordHasher;

    public ShopRegistrar(
            ShopMapper shopMapper, ShopManagerMapper shopManagerMapper, PasswordHasher passwordHasher) {
        this.shopMapper = shopMapper;
        this.shopManagerMapper = shopManagerMapper;
        this.passwordHasher = passwordHasher;
    }

    /** 登録した店舗の ID（DB）を返す */
    public Long register(NewShop shop, String managerName, String email, String password) {
        if (shopManagerMapper.existsByEmail(email)) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "このメールアドレスはすでに登録されています");
        }
        shopMapper.insert(shop);
        shopManagerMapper.insertPrimary(shop.getId(), managerName, email, passwordHasher.hash(password));
        shopMapper.insertDefaultBusinessHours(shop.getId());
        return shop.getId();
    }
}
