package com.example.dockerapi.service;

import com.example.dockerapi.dto.shop.ShopResponse;
import com.example.dockerapi.dto.shop.ShopSignUpRequest;
import com.example.dockerapi.entity.NewShop;
import com.example.dockerapi.mapper.AdminMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 店舗の新規登録・ログイン・パスワード変更 */
@Service
public class ShopAccountService {

    private final ShopRegistrar shopRegistrar;
    private final ShopReader shopReader;
    private final ShopMailer shopMailer;
    private final AdminMapper adminMapper;

    public ShopAccountService(
            ShopRegistrar shopRegistrar, ShopReader shopReader, ShopMailer shopMailer, AdminMapper adminMapper) {
        this.shopRegistrar = shopRegistrar;
        this.shopReader = shopReader;
        this.shopMailer = shopMailer;
        this.adminMapper = adminMapper;
    }

    @Transactional
    public ShopResponse signUp(ShopSignUpRequest request) {
        Long id = shopRegistrar.register(
                new NewShop(request.name(), "", "", "pending"),
                request.managerName(), request.email(), request.password());
        ShopResponse shop = shopReader.getById(id);
        adminMapper.findAllEmails().forEach(adminEmail -> shopMailer.sendReviewRequest(shop, adminEmail));
        return shop;
    }
}
