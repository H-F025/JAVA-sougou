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

    /** 審査が完了した → 店舗へログインの案内 */
    public void sendApproved(ShopResponse shop) {
        mailService.send(shop.email(), "【" + APP_NAME + "】審査完了のお知らせ", """
                %s 様

                %s の店舗アカウントの審査が完了しました。
                以下のURLからログインし、店舗情報・座席情報の登録をお願いします。

                ログイン画面：%s/shop/login
                ログインID：%s（パスワードはご登録時のもの）""".formatted(
                shop.managerName(), shop.name(), frontendUrl, shop.email()));
    }

    /** 店舗が新規登録した → 管理者へ審査依頼 */
    public void sendReviewRequest(ShopResponse shop, String adminEmail) {
        mailService.send(adminEmail, "【審査依頼】" + shop.name() + " から店舗アカウントの登録申請がありました", """
                以下の店舗から登録申請がありました。内容を確認し、審査をお願いします。

                店舗ID：%s
                店舗名：%s
                担当者：%s
                メール：%s

                審査画面：%s/admin/shops/%s""".formatted(
                shop.id(), shop.name(), shop.managerName(), shop.email(), frontendUrl, shop.id()));
    }
}
