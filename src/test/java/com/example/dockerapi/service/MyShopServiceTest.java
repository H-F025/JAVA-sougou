package com.example.dockerapi.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.example.dockerapi.TestData;
import com.example.dockerapi.dto.shop.ShopResponse;
import com.example.dockerapi.dto.shop.MyShopUpdateRequest;
import com.example.dockerapi.mapper.ShopMapper;
import com.example.dockerapi.dto.shop.BusinessHour;
import com.example.dockerapi.entity.BusinessHourRow;
import java.time.LocalTime;
import java.util.List;
import org.springframework.http.HttpStatus;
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
        verify(shopMapper, never()).updateBusinessHour(any());
    }

    @Test
    @DisplayName("営業時間：開店と閉店に分けて保存し、定休日は両方 null にする")
    void updateBusinessHours() {
        when(loginSession.requireShopId()).thenReturn(1L);

        myShopService.updateMyShop(hoursRequest(week("17:00~24:00")));

        verify(shopMapper).updateBusinessHour(new BusinessHourRow(1L, "mon", null, null, true));
        verify(shopMapper).updateBusinessHour(
                new BusinessHourRow(1L, "sun", LocalTime.of(17, 0), LocalTime.MIDNIGHT, false));
        verify(shopMapper, times(7)).updateBusinessHour(any());
    }

    @Test
    @DisplayName("営業時間：定休日以外で時間が空だと 400")
    void updateBusinessHoursWithoutHours() {
        when(loginSession.requireShopId()).thenReturn(1L);

        assertThatThrownBy(() -> myShopService.updateMyShop(hoursRequest(week(""))))
                .hasMessage("営業時間は 17:00~23:00 の形で入力してください")
                .extracting("status").isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    @DisplayName("営業時間：同じ曜日が重なっていると 400")
    void updateBusinessHoursWithSameDay() {
        when(loginSession.requireShopId()).thenReturn(1L);
        List<BusinessHour> hours = List.of("mon", "mon", "wed", "thu", "fri", "sat", "sun").stream()
                .map(day -> new BusinessHour(day, "17:00~23:00", false))
                .toList();

        assertThatThrownBy(() -> myShopService.updateMyShop(hoursRequest(hours)))
                .hasMessage("営業時間は7曜日分を送ってください")
                .extracting("status").isEqualTo(HttpStatus.BAD_REQUEST);
        verify(shopMapper, never()).updateBusinessHour(any());
    }

    /** 営業時間だけを入れて、ほかは null（変えない）にする */
    private MyShopUpdateRequest hoursRequest(List<BusinessHour> hours) {
        return new MyShopUpdateRequest(
                null, null, null, null, null, null, null, null, null, hours, null, null);
    }

    /** 月曜は定休日、ほかの6日は同じ営業時間 */
    private List<BusinessHour> week(String hours) {
        return List.of("mon", "tue", "wed", "thu", "fri", "sat", "sun").stream()
                .map(day -> day.equals("mon") ? new BusinessHour(day, "", true) : new BusinessHour(day, hours, false))
                .toList();
    }
}
