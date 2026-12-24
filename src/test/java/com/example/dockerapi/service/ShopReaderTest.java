package com.example.dockerapi.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.example.dockerapi.dto.shop.BusinessHour;
import com.example.dockerapi.dto.shop.LatLng;
import com.example.dockerapi.dto.shop.SeatTypeResponse;
import com.example.dockerapi.dto.shop.ShopResponse;
import com.example.dockerapi.entity.BusinessHourRow;
import com.example.dockerapi.entity.SeatTypeRow;
import com.example.dockerapi.entity.ShopRow;
import com.example.dockerapi.mapper.ShopMapper;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

@ExtendWith(MockitoExtension.class)
class ShopReaderTest {

    @Mock
    private ShopMapper shopMapper;

    @InjectMocks
    private ShopReader shopReader;

    @Test
    @DisplayName("一覧：営業時間と座席が、それぞれの店舗に入る")
    void findAll() {
        when(shopMapper.findAll()).thenReturn(List.of(shopRow(1L, 35.6478, 139.7112), shopRow(2L, null, null)));
        when(shopMapper.findBusinessHours(List.of(1L, 2L))).thenReturn(List.of(
                new BusinessHourRow(1L, "mon", null, null, true),
                new BusinessHourRow(2L, "mon", LocalTime.of(17, 0), LocalTime.of(23, 0), false)));
        when(shopMapper.findSeatTypes(List.of(1L, 2L))).thenReturn(List.of(
                new SeatTypeRow(10L, 1L, "カウンター", 1, 6, 4)));

        List<ShopResponse> shops = shopReader.findAll();

        assertThat(shops).extracting(ShopResponse::id).containsExactly("A-001", "A-002");
        assertThat(shops.get(0).businessHours()).containsExactly(new BusinessHour("mon", "", true));
        assertThat(shops.get(0).seatTypes()).containsExactly(new SeatTypeResponse("10", "カウンター", 1, 6, 4));
        assertThat(shops.get(1).businessHours()).containsExactly(new BusinessHour("mon", "17:00~23:00", false));
        assertThat(shops.get(1).seatTypes()).isEmpty();
    }

    @Test
    @DisplayName("一覧：位置が未登録の店舗は location が null")
    void findAllWithoutLocation() {
        when(shopMapper.findAll()).thenReturn(List.of(shopRow(1L, 35.6478, 139.7112), shopRow(2L, null, null)));

        assertThat(shopReader.findAll()).extracting(ShopResponse::location)
                .containsExactly(new LatLng(35.6478, 139.7112), null);
    }

    @Test
    @DisplayName("一覧：店舗が0件なら空のリスト（営業時間などは調べない）")
    void findAllWithoutShops() {
        when(shopMapper.findAll()).thenReturn(List.of());

        assertThat(shopReader.findAll()).isEmpty();
        verify(shopMapper, never()).findBusinessHours(any());
    }

    private ShopRow shopRow(Long id, Double lat, Double lng) {
        return new ShopRow(id, "店舗" + id, "担当者" + id, "shop" + id + "@example.com", "", "", "", "", "", "", "",
                lat, lng, true, "registered", null, null, null, null);
    }

    @Test
    @DisplayName("詳細：IDの店舗を返す")
    void getById() {
        when(shopMapper.findById(1L)).thenReturn(shopRow(1L, 35.6478, 139.7112));

        assertThat(shopReader.getById(1L).id()).isEqualTo("A-001");
    }

    @Test
    @DisplayName("詳細：店舗がなければ 404")
    void getByIdNotFound() {
        when(shopMapper.findById(999L)).thenReturn(null);

        assertThatThrownBy(() -> shopReader.getById(999L))
                .hasMessage("店舗が見つかりません")
                .extracting("status").isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    @DisplayName("詳細：IDの形が違う時（null）も 404 になり、DB を調べない")
    void getByIdWithNull() {
        assertThatThrownBy(() -> shopReader.getById(null)).hasMessage("店舗が見つかりません");
        verifyNoInteractions(shopMapper);
    }

    @Test
    @DisplayName("周辺店舗：Mapper が返した近い順のまま返す")
    void findNearby() {
        when(shopMapper.findNearby(35.6467, 139.7101, 200))
                .thenReturn(List.of(shopRow(3L, 35.6468, 139.7102), shopRow(1L, 35.6478, 139.7112)));

        assertThat(shopReader.findNearby(35.6467, 139.7101, 200))
                .extracting(ShopResponse::id).containsExactly("A-003", "A-001");
    }
}
