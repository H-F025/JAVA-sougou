package com.example.dockerapi.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
<<<<<<< HEAD
import static org.mockito.ArgumentMatchers.startsWith;
=======
>>>>>>> feat/a009-shop-delete
import static org.mockito.Mockito.*;

import com.example.dockerapi.TestData;
import com.example.dockerapi.dto.shop.ShopResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class ShopMailerTest {

    private final MailService mailService = mock(MailService.class);
    private final ShopMailer shopMailer = new ShopMailer(mailService, "http://localhost:5173");
    private final ShopResponse shop = TestData.shop("A-001", "registered");
    private final ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);

    @Test
    @DisplayName("アカウント発行メール：店舗宛てに、ログインIDと仮パスワードを送る")
    void sendAccountCreated() {
        shopMailer.sendAccountCreated(shop, "Temp123456");

        verify(mailService).send(eq("yakitori@example.com"), contains("店舗アカウント発行のお知らせ"), body.capture());
        assertThat(body.getValue())
                .contains("山田 太郎 様")
                .contains("ログイン画面：http://localhost:5173/shop/login")
                .contains("ログインID：yakitori@example.com")
                .contains("仮パスワード：Temp123456");
    }

    @Test
    @DisplayName("審査完了メール：店舗宛てに、ログイン画面とログインIDを送る")
    void sendApproved() {
        shopMailer.sendApproved(shop);

        verify(mailService).send(eq("yakitori@example.com"), contains("審査完了のお知らせ"), body.capture());
        assertThat(body.getValue())
                .contains("ログイン画面：http://localhost:5173/shop/login")
                .contains("ログインID：yakitori@example.com");
    }

    @Test
    @DisplayName("審査依頼メール：管理者宛てに、店舗の情報と審査画面を送る")
    void sendReviewRequest() {
        shopMailer.sendReviewRequest(shop, "admin@example.com");

        verify(mailService).send(eq("admin@example.com"), startsWith("【審査依頼】焼き鳥居酒屋 太郎"), body.capture());
        assertThat(body.getValue())
                .contains("店舗ID：A-001")
                .contains("審査画面：http://localhost:5173/admin/shops/A-001");
    }
}
