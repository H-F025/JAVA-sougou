package com.example.dockerapi.service;

import com.example.dockerapi.dto.shop.ShopResponse;

import java.security.SecureRandom;
import java.util.List;
import org.springframework.stereotype.Service;
import com.example.dockerapi.util.ShopIds;
import com.example.dockerapi.dto.shop.ShopCreateRequest;
import com.example.dockerapi.dto.shop.ShopCreateResponse;
import com.example.dockerapi.entity.NewShop;
import org.springframework.transaction.annotation.Transactional;

/** 管理者が行う店舗の登録・更新・審査 */
@Service
public class AdminShopService {

    /** 仮パスワードに使う文字（0とO、1とlなど、見間違えやすい文字は除く） */
    private static final String PASSWORD_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789";
    private static final int TEMP_PASSWORD_LENGTH = 10;

    private final LoginSession loginSession;
    private final ShopReader shopReader;
    private final ShopRegistrar shopRegistrar;
    private final ShopMailer shopMailer;
    private final SecureRandom random = new SecureRandom();

    public AdminShopService(
            LoginSession loginSession, ShopReader shopReader, ShopRegistrar shopRegistrar, ShopMailer shopMailer) {
        this.loginSession = loginSession;
        this.shopReader = shopReader;
        this.shopRegistrar = shopRegistrar;
        this.shopMailer = shopMailer;
    }

    public List<ShopResponse> getShops() {
        loginSession.requireAdminId();
        return shopReader.findAll();
    }

    public ShopResponse getShop(String shopId) {
        loginSession.requireAdminId();
        return shopReader.getById(ShopIds.toDb(shopId));
    }

    @Transactional
    public ShopCreateResponse createShop(ShopCreateRequest request) {
        loginSession.requireAdminId();
        String tempPassword = createTempPassword();
        Long id = shopRegistrar.register(
                new NewShop(request.name(), request.phone(), request.address(), "registered"),
                request.managerName(), request.email(), tempPassword);
        ShopResponse shop = shopReader.getById(id);
        shopMailer.sendAccountCreated(shop, tempPassword);
        return new ShopCreateResponse(shop, tempPassword);
    }

    private String createTempPassword() {
        StringBuilder password = new StringBuilder();
        for (int i = 0; i < TEMP_PASSWORD_LENGTH; i++) {
            password.append(PASSWORD_CHARS.charAt(random.nextInt(PASSWORD_CHARS.length())));
        }
        return password.toString();
    }
}