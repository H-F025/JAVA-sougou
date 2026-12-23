package com.example.dockerapi.service;

import com.example.dockerapi.dto.shop.ShopResponse;
import com.example.dockerapi.dto.shop.ShopSignUpRequest;
import com.example.dockerapi.entity.NewShop;
import com.example.dockerapi.mapper.ShopManagerMapper;
import com.example.dockerapi.dto.shop.ShopLoginRequest;
import com.example.dockerapi.dto.shop.ShopLoginResponse;
import com.example.dockerapi.entity.ShopManagerLogin;
import com.example.dockerapi.exception.ApiException;
import com.example.dockerapi.util.ShopIds;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 店舗の新規登録・ログイン・パスワード変更 */
@Service
public class ShopAccountService {

    private final ShopRegistrar shopRegistrar;
    private final ShopReader shopReader;
    private final ShopManagerMapper shopManagerMapper;
    private final PasswordHasher passwordHasher;
    private final LoginSession loginSession;

    public ShopAccountService(
        ShopRegistrar shopRegistrar, ShopReader shopReader,
        ShopManagerMapper shopManagerMapper, PasswordHasher passwordHasher, LoginSession loginSession) {
        this.shopRegistrar = shopRegistrar;
        this.shopReader = shopReader;
        this.shopManagerMapper = shopManagerMapper;
        this.passwordHasher = passwordHasher;
        this.loginSession = loginSession;
    }

    @Transactional
    public ShopResponse signUp(ShopSignUpRequest request) {
        Long id = shopRegistrar.register(
                new NewShop(request.name(), "", "", "pending"),
                request.managerName(), request.email(), request.password());
        return shopReader.getById(id);
    }

    public ShopLoginResponse login(ShopLoginRequest request) {
        ShopManagerLogin manager = shopManagerMapper.findLoginByEmail(request.email());
        if (manager == null || !passwordHasher.matches(request.password(), manager.passwordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "メールアドレスまたはパスワードが正しくありません");
        }
        if (manager.accountStatus().equals("pending")) {
            throw new ApiException(HttpStatus.FORBIDDEN,
                    "現在審査中のため、まだログインできません。審査完了後にお知らせします");
        }
        loginSession.loginShop(manager.id());
        return new ShopLoginResponse(ShopIds.toApi(manager.shopId()));
    }

    public void logout() {
        loginSession.requireShopId();
        loginSession.logoutShop();
    }
}
