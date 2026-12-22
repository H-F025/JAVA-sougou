package com.example.dockerapi.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.example.dockerapi.TestData;
import com.example.dockerapi.dto.shop.ShopResponse;
import com.example.dockerapi.exception.ApiException;
import com.example.dockerapi.dto.shop.ShopCreateRequest;
import com.example.dockerapi.dto.shop.ShopCreateResponse;
import com.example.dockerapi.entity.NewShop;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.mockito.ArgumentCaptor;

@ExtendWith(MockitoExtension.class)
class AdminShopServiceTest {

    @Mock
    private LoginSession loginSession;
    @Mock
    private ShopReader shopReader;
    @Mock
    private ShopRegistrar shopRegistrar;
    @Mock
    private ShopMailer shopMailer;

    @InjectMocks
    private AdminShopService adminShopService;

    private final ShopResponse shop = TestData.shop("A-001", "registered");

    @Test
    @DisplayName("一覧：全店舗を返す")
    void getShops() {
        when(shopReader.findAll()).thenReturn(List.of(shop));

        assertThat(adminShopService.getShops()).containsExactly(shop);
    }

    @Test
    @DisplayName("一覧：未ログインなら 401 になり、店舗を取得しない")
    void getShopsWithoutLogin() {
        when(loginSession.requireAdminId())
                .thenThrow(new ApiException(HttpStatus.UNAUTHORIZED, "ログインしてください"));

        assertThatThrownBy(() -> adminShopService.getShops()).hasMessage("ログインしてください");
        verifyNoInteractions(shopReader);
    }

    @Test
    @DisplayName("詳細：A-001 を DB の ID の 1 に変えて取得する")
    void getShop() {
        when(shopReader.getById(1L)).thenReturn(shop);

        assertThat(adminShopService.getShop("A-001")).isEqualTo(shop);
    }

    @Test
    @DisplayName("登録：「登録済み」で登録し、同じ仮パスワードを保存・返却・メールに使う")
    void createShop() {
        ArgumentCaptor<NewShop> newShop = ArgumentCaptor.forClass(NewShop.class);
        ArgumentCaptor<String> password = ArgumentCaptor.forClass(String.class);
        when(shopRegistrar.register(newShop.capture(), eq("試験 花子"), eq("test@example.com"), password.capture()))
                .thenReturn(1L);
        when(shopReader.getById(1L)).thenReturn(shop);

        ShopCreateResponse response = adminShopService.createShop(new ShopCreateRequest(
                "テスト食堂", "試験 花子", "test@example.com", "03-0000-0000", "東京都青梅市1-1"));

        assertThat(newShop.getValue().getAccountStatus()).isEqualTo("registered");
        assertThat(response.shop()).isEqualTo(shop);
        assertThat(response.tempPassword()).hasSize(10).isEqualTo(password.getValue());
        verify(shopMailer).sendAccountCreated(shop, response.tempPassword());
    }
}
