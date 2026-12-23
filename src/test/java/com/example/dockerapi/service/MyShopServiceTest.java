package com.example.dockerapi.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.example.dockerapi.TestData;
import com.example.dockerapi.dto.shop.ShopResponse;
import com.example.dockerapi.dto.shop.MyShopUpdateRequest;
import com.example.dockerapi.mapper.ShopMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MyShopServiceTest {

    @Mock
    private LoginSession loginSession;
    @Mock
    private ShopReader shopReader;
    @Mock
    private ShopMapper shopMapper;

    @InjectMocks
    private MyShopService myShopService;

    private final ShopResponse shop = TestData.shop("A-001", "registered");

    @Test
    @DisplayName("取得：ログイン中の店舗の情報を返す")
    void getMyShop() {
        when(loginSession.requireShopId()).thenReturn(1L);
        when(shopReader.getById(1L)).thenReturn(shop);

        assertThat(myShopService.getMyShop()).isEqualTo(shop);
    }

    @Test
    @DisplayName("更新：ログイン中の店舗を更新して、更新後の情報を返す")
    void updateMyShop() {
        MyShopUpdateRequest request = new MyShopUpdateRequest(
                null, null, null, null, null, null, "恵比寿ビル 3F", null, null, null, null, null);
        when(loginSession.requireShopId()).thenReturn(1L);
        when(shopReader.getById(1L)).thenReturn(shop);

        assertThat(myShopService.updateMyShop(request)).isEqualTo(shop);

        verify(shopMapper).updateByShop(1L, request);
    }
}
