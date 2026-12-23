package com.example.dockerapi.service;

import com.example.dockerapi.dto.shop.ShopResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** 店舗に関するメールの件名と本文 */
@Component
public class ShopMailer {

    private static final String APP_NAME = "飲食店リアルタイム空席確認アプリ";

    private final MailService mailService;
    private final String frontendUrl;

    public ShopMailer(MailService mailService, @Value("${app.frontend-url}") String frontendUrl) {
        this.mailService = mailService;
        this.frontendUrl = frontendUrl;
    }

    /** 管理者が店舗を登録した → 店舗へ仮パスワードつきの案内 */
    public void sendAccountCreated(ShopResponse shop, String tempPassword) {
        mailService.send(shop.email(), "【" + APP_NAME + "】店舗アカウント発行のお知らせ", """
                %s 様

                %s の店舗アカウントを発行しました。
                以下のURLからログインし、店舗情報・座席情報の登録をお願いします。

                ログイン画面：%s/shop/login
                ログインID：%s
                仮パスワード：%s""".formatted(
                shop.managerName(), shop.name(), frontendUrl, shop.email(), tempPassword));
    }
}
