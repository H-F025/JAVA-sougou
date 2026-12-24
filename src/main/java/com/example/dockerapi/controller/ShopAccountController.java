package com.example.dockerapi.controller;

import com.example.dockerapi.dto.shop.ShopResponse;
import com.example.dockerapi.dto.shop.ShopSignUpRequest;
import com.example.dockerapi.service.ShopAccountService;
import com.example.dockerapi.dto.shop.ShopLoginRequest;
import com.example.dockerapi.dto.shop.ShopLoginResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/** 店舗の新規登録・ログイン・パスワード変更 */
@RestController
@RequestMapping("/api/shop")
public class ShopAccountController {

    private final ShopAccountService shopAccountService;

    public ShopAccountController(ShopAccountService shopAccountService) {
        this.shopAccountService = shopAccountService;
    }

    /** A010 店舗新規登録 */
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping("/new")
    public ShopResponse signUp(@Valid @RequestBody ShopSignUpRequest request) {
        return shopAccountService.signUp(request);
    }

    /** A011 店舗ログイン */
    @PostMapping("/login")
    public ShopLoginResponse login(@Valid @RequestBody ShopLoginRequest request) {
        return shopAccountService.login(request);
    }

    /** A012 店舗ログアウト */
    @PostMapping("/logout")
    public void logout() {
        shopAccountService.logout();
    }
}
