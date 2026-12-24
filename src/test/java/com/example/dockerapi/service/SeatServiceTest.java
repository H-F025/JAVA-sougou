package com.example.dockerapi.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.example.dockerapi.TestData;
import com.example.dockerapi.dto.shop.SeatTypeRequest;
import com.example.dockerapi.dto.shop.ShopResponse;
import com.example.dockerapi.entity.SeatTypeRow;
import com.example.dockerapi.mapper.SeatTypeMapper;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SeatServiceTest {

    @Mock
    private LoginSession loginSession;
    @Mock
    private SeatTypeMapper seatTypeMapper;
    @Mock
    private ShopReader shopReader;

    @InjectMocks
    private SeatService seatService;

    private final ShopResponse shop = TestData.shop("A-001", "registered");

    @Test
    @DisplayName("保存：ある座席は更新、新しい座席は追加、送られなかった座席は削除する")
    void saveSeatTypes() {
        when(loginSession.requireShopId()).thenReturn(1L);
        when(seatTypeMapper.findIds(1L)).thenReturn(List.of(1L, 2L));
        when(shopReader.getById(1L)).thenReturn(shop);

        ShopResponse response = seatService.saveSeatTypes(List.of(
                new SeatTypeRequest("1", "カウンター", 1, 8, 4),
                new SeatTypeRequest("new", "テラス", 2, 3, 0)));

        assertThat(response).isEqualTo(shop);
        verify(seatTypeMapper).update(new SeatTypeRow(1L, 1L, "カウンター", 1, 8, 4));
        verify(seatTypeMapper).insert(new SeatTypeRow(null, 1L, "テラス", 2, 3, 0));
        verify(seatTypeMapper).delete(2L, 1L);
        verify(seatTypeMapper).touchSeatsUpdatedAt(1L);
    }

    @Test
    @DisplayName("保存：ほかの店舗の座席IDを送っても、更新せずに新しく追加する")
    void saveSeatTypesWithOtherShopId() {
        when(loginSession.requireShopId()).thenReturn(1L);
        when(seatTypeMapper.findIds(1L)).thenReturn(List.of());

        seatService.saveSeatTypes(List.of(new SeatTypeRequest("4", "カウンター", 1, 10, 7)));

        verify(seatTypeMapper, never()).update(any());
        verify(seatTypeMapper).insert(any());
    }

    @Test
    @DisplayName("保存：利用中の数が席数より多い時は、席数に合わせる")
    void saveSeatTypesWithTooManyInUse() {
        when(loginSession.requireShopId()).thenReturn(1L);
        when(seatTypeMapper.findIds(1L)).thenReturn(List.of());

        seatService.saveSeatTypes(List.of(new SeatTypeRequest("new", "テラス", 2, 3, 5)));

        verify(seatTypeMapper).insert(new SeatTypeRow(null, 1L, "テラス", 2, 3, 3));
    }
}
