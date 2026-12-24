package com.example.dockerapi.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import com.example.dockerapi.TestData;
import com.example.dockerapi.dto.shop.ShopResponse;
import com.example.dockerapi.dto.shop.ShopSignUpRequest;
import com.example.dockerapi.entity.NewShop;
import com.example.dockerapi.dto.shop.ShopLoginRequest;
import com.example.dockerapi.dto.shop.ShopLoginResponse;
import com.example.dockerapi.entity.ShopManagerLogin;
import com.example.dockerapi.mapper.ShopManagerMapper;
import com.example.dockerapi.exception.ApiException;

import org.springframework.http.HttpStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ShopAccountServiceTest {

    @Mock
    private ShopRegistrar shopRegistrar;
    @Mock
    private ShopReader shopReader;
    @Mock
    private ShopManagerMapper shopManagerMapper;
    @Mock
    private PasswordHasher passwordHasher;
    @Mock
    private LoginSession loginSession;

    @InjectMocks
    private ShopAccountService shopAccountService;

    @Test
    @DisplayName("新規登録：「審査中」で登録")
    void signUp() {
        ShopResponse shop = TestData.shop("A-004", "pending");
        ArgumentCaptor<NewShop> newShop = ArgumentCaptor.forClass(NewShop.class);
        when(shopRegistrar.register(newShop.capture(), eq("青梅 次郎"), eq("cafe@example.com"), eq("password123")))
                .thenReturn(4L);
        when(shopReader.getById(4L)).thenReturn(shop);

        ShopResponse response = shopAccountService.signUp(
                new ShopSignUpRequest("新規カフェ", "cafe@example.com", "青梅 次郎", "password123"));

        assertThat(response).isEqualTo(shop);
        assertThat(newShop.getValue().getName()).isEqualTo("新規カフェ");
        assertThat(newShop.getValue().getAccountStatus()).isEqualTo("pending");
    }

    @Test
    @DisplayName("ログイン成功：店舗IDを返し、担当者をログイン中にする")
    void login() {
        when(shopManagerMapper.findLoginByEmail("yakitori@example.com"))
                .thenReturn(new ShopManagerLogin(10L, 1L, "hash", "registered"));
        when(passwordHasher.matches("password123", "hash")).thenReturn(true);

        ShopLoginResponse response =
                shopAccountService.login(new ShopLoginRequest("yakitori@example.com", "password123"));

        assertThat(response.shopId()).isEqualTo("A-001");
        verify(loginSession).loginShop(10L);
    }

    @Test
    @DisplayName("審査中の店舗：パスワードが合っていても 403 になり、ログイン中にしない")
    void loginWhilePending() {
        when(shopManagerMapper.findLoginByEmail("cafe@example.com"))
                .thenReturn(new ShopManagerLogin(10L, 4L, "hash", "pending"));
        when(passwordHasher.matches("password123", "hash")).thenReturn(true);

        assertThatThrownBy(() -> shopAccountService.login(new ShopLoginRequest("cafe@example.com", "password123")))
                .hasMessageContaining("現在審査中")
                .extracting("status").isEqualTo(HttpStatus.FORBIDDEN);
        verifyNoInteractions(loginSession);
    }

    @Test
    @DisplayName("審査中の店舗でパスワード違い：審査中とは教えず 401")
    void loginWithWrongPassword() {
        when(shopManagerMapper.findLoginByEmail("cafe@example.com"))
                .thenReturn(new ShopManagerLogin(10L, 4L, "hash", "pending"));
        when(passwordHasher.matches("wrong", "hash")).thenReturn(false);

        assertThatThrownBy(() -> shopAccountService.login(new ShopLoginRequest("cafe@example.com", "wrong")))
                .hasMessage("メールアドレスまたはパスワードが正しくありません")
                .extracting("status").isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    @DisplayName("ログアウト：店舗のログイン状態を消す")
    void logout() {
        shopAccountService.logout();

        verify(loginSession).logoutShop();
    }

    @Test
    @DisplayName("未ログインでログアウト：401 になる")
    void logoutWithoutLogin() {
        when(loginSession.requireShopId())
                .thenThrow(new ApiException(HttpStatus.UNAUTHORIZED, "ログインしてください"));

        assertThatThrownBy(() -> shopAccountService.logout()).hasMessage("ログインしてください");
        verify(loginSession, never()).logoutShop();
    }
}
