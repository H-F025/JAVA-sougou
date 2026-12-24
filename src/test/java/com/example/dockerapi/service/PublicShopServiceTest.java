package com.example.dockerapi.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.example.dockerapi.TestData;
import com.example.dockerapi.dto.shop.PublicShopResponse;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

@ExtendWith(MockitoExtension.class)
class PublicShopServiceTest {

    @Mock
    private ShopReader shopReader;

    @InjectMocks
    private PublicShopService publicShopService;

    @Test
    @DisplayName("近くの店舗を、取得した順のまま返す")
    void getNearbyShops() {
        when(shopReader.findNearby(35.6467, 139.7101, 200)).thenReturn(List.of(
                TestData.shop("A-003", "registered"), TestData.shop("A-001", "registered")));

        assertThat(publicShopService.getNearbyShops(35.6467, 139.7101, 200))
                .extracting(PublicShopResponse::id).containsExactly("A-003", "A-001");
    }

    @ParameterizedTest
    @ValueSource(doubles = {90.1, -90.1, Double.NaN})
    @DisplayName("緯度が範囲の外だと 400")
    void rejectsWrongLat(double lat) {
        assertThatThrownBy(() -> publicShopService.getNearbyShops(lat, 139.7101, 200))
                .hasMessage("現在地の緯度・経度が正しくありません")
                .extracting("status").isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @ParameterizedTest
    @ValueSource(doubles = {180.1, -180.1, Double.NaN})
    @DisplayName("経度が範囲の外だと 400")
    void rejectsWrongLng(double lng) {
        assertThatThrownBy(() -> publicShopService.getNearbyShops(35.6467, lng, 200))
                .hasMessage("現在地の緯度・経度が正しくありません");
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1001})
    @DisplayName("半径が1〜1000m の外だと 400")
    void rejectsWrongRadius(int radius) {
        assertThatThrownBy(() -> publicShopService.getNearbyShops(35.6467, 139.7101, radius))
                .hasMessage("半径は1〜1000mで指定してください")
                .extracting("status").isEqualTo(HttpStatus.BAD_REQUEST);
    }
}
