package com.example.dockerapi.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.example.dockerapi.TestData;
import com.example.dockerapi.dto.shop.ShopResponse;
import com.example.dockerapi.dto.shop.ShopSignUpRequest;
import com.example.dockerapi.entity.NewShop;
import com.example.dockerapi.mapper.AdminMapper;
import java.util.List;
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
    private ShopMailer shopMailer;
    @Mock
    private AdminMapper adminMapper;

    @InjectMocks
    private ShopAccountService shopAccountService;

    @Test
    @DisplayName("新規登録：「審査中」で登録し、管理者全員に審査依頼メールを送る")
    void signUp() {
        ShopResponse shop = TestData.shop("A-004", "pending");
        ArgumentCaptor<NewShop> newShop = ArgumentCaptor.forClass(NewShop.class);
        when(shopRegistrar.register(newShop.capture(), eq("青梅 次郎"), eq("cafe@example.com"), eq("password123")))
                .thenReturn(4L);
        when(shopReader.getById(4L)).thenReturn(shop);
        when(adminMapper.findAllEmails()).thenReturn(List.of("admin1@example.com", "admin2@example.com"));

        ShopResponse response = shopAccountService.signUp(
                new ShopSignUpRequest("新規カフェ", "cafe@example.com", "青梅 次郎", "password123"));

        assertThat(response).isEqualTo(shop);
        assertThat(newShop.getValue().getName()).isEqualTo("新規カフェ");
        assertThat(newShop.getValue().getAccountStatus()).isEqualTo("pending");
        verify(shopMailer).sendReviewRequest(shop, "admin1@example.com");
        verify(shopMailer).sendReviewRequest(shop, "admin2@example.com");
    }
}
