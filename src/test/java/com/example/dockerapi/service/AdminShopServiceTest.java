package com.example.dockerapi.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import com.example.dockerapi.TestData;
import com.example.dockerapi.dto.shop.ShopResponse;
import com.example.dockerapi.exception.ApiException;
import com.example.dockerapi.dto.shop.ShopCreateRequest;
import com.example.dockerapi.dto.shop.ShopCreateResponse;
import com.example.dockerapi.entity.NewShop;
import com.example.dockerapi.dto.shop.ShopUpdateRequest;
import com.example.dockerapi.mapper.ShopManagerMapper;
import com.example.dockerapi.mapper.ShopMapper;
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
    @Mock
    private ShopMapper shopMapper;
    @Mock
    private ShopManagerMapper shopManagerMapper;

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

    @Test
    @DisplayName("更新 : 店舗と代表者の両方を更新する")
    void updateShop() {
        ShopUpdateRequest request = new ShopUpdateRequest(null, "鈴木 二郎", "new@example.com", null, null);
        when(shopReader.getById(1L)).thenReturn(shop);

        assertThat(adminShopService.updateShop("A-001", request)).isEqualTo(shop);

        verify(shopMapper).updateByAdmin(1L, request);
        verify(shopManagerMapper).updatePrimary(1L, "鈴木 二郎", "new@example.com");
    }

    @Test
    @DisplayName("更新 : 他の担当者と同じメールアドレスなら 500 になり、更新しない")
    void updateShopWithDuplicateEmail() {
        ShopUpdateRequest request = new ShopUpdateRequest(null, null, "use@example.com", null, null);
        when(shopManagerMapper.existsByEmailExceptPrimary("use@example.com", 1L)).thenReturn(true);

        assertThatThrownBy(() -> adminShopService.updateShop("A-001", request))
                .hasMessage("このメールアドレスはすでに登録されています")
                .extracting("status").isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        verifyNoInteractions(shopMapper);
    }

    @Test
    @DisplayName("更新 : 店舗がなければ 404 になり、更新しない")
    void updateShopNotFound() {
        ShopUpdateRequest request = new ShopUpdateRequest("新しい名前", null, null, null, null);
        when(shopReader.getById(999L)).thenThrow(new ApiException(HttpStatus.NOT_FOUND, "店舗が見つかりません"));

        assertThatThrownBy(() -> adminShopService.updateShop("A-999", request)).hasMessage("店舗が見つかりません");
        verifyNoInteractions(shopMapper, shopManagerMapper);
    }

    @Test
    @DisplayName("承認 : 承認して、店舗へメールを送る")
    void approveShop() {
        when(shopReader.getById(1L)).thenReturn(shop);
        when(shopMapper.approve(1L)).thenReturn(1);

        assertThat(adminShopService.approveShop("A-001")).isEqualTo(shop);
        verify(shopMailer).sendApproved(shop);
    }

    @Test
    @DisplayName("承認 : 承認済み(更新が0件)なら 500 になり、メールを送らない")
    void approveShopAlreadyApproved() {
        when(shopMapper.approve(1L)).thenReturn(0);

        assertThatThrownBy(() -> adminShopService.approveShop("A-001"))
                .hasMessage("この店舗はすでに承認済みです")
                .extracting("status").isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        verifyNoInteractions(shopMailer);
    }

    @Test
    @DisplayName("削除：店舗を削除する")
    void deleteShop() {
        when(shopMapper.delete(1L)).thenReturn(1);

        adminShopService.deleteShop("A-001");

        verify(shopMapper).delete(1L);
    }

    @Test
    @DisplayName("削除：店舗がない（削除が0件）なら 404")
    void deleteShopNotFound() {
        when(shopMapper.delete(999L)).thenReturn(0);

        assertThatThrownBy(() -> adminShopService.deleteShop("A-999"))
                .hasMessage("店舗が見つかりません")
                .extracting("status").isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    @DisplayName("削除：IDの形が違う時も 404 になり、削除しない")
    void deleteShopWithWrongId() {
        assertThatThrownBy(() -> adminShopService.deleteShop("abc")).hasMessage("店舗が見つかりません");
        verify(shopMapper, never()).delete(any());
    }
}
