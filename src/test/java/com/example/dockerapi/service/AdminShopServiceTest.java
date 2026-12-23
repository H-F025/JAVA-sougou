package com.example.dockerapi.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.example.dockerapi.TestData;
import com.example.dockerapi.dto.shop.ShopResponse;
import com.example.dockerapi.exception.ApiException;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

@ExtendWith(MockitoExtension.class)
class AdminShopServiceTest {

    @Mock
    private LoginSession loginSession;
    @Mock
    private ShopReader shopReader;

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
}
