package com.example.dockerapi.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.example.dockerapi.entity.NewShop;
import com.example.dockerapi.mapper.ShopManagerMapper;
import com.example.dockerapi.mapper.ShopMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

@ExtendWith(MockitoExtension.class)
class ShopRegistrarTest {

    @Mock
    private ShopMapper shopMapper;
    @Mock
    private ShopManagerMapper shopManagerMapper;
    @Mock
    private PasswordHasher passwordHasher;

    @InjectMocks
    private ShopRegistrar shopRegistrar;

    private final NewShop newShop = new NewShop("テスト食堂", "03-0000-0000", "東京都青梅市1-1", "registered");

    @Test
    @DisplayName("登録：店舗 → 担当者 → 営業時間の順に保存し、パスワードはハッシュ化する")
    void register() {
        when(passwordHasher.hash("password123")).thenReturn("hash");
        // DB が id を付けるのと同じ動きにする
        doAnswer(invocation -> {
            invocation.<NewShop>getArgument(0).setId(4L);
            return null;
        }).when(shopMapper).insert(newShop);

        Long id = shopRegistrar.register(newShop, "試験 花子", "test@example.com", "password123");

        assertThat(id).isEqualTo(4L);
        InOrder inOrder = inOrder(shopMapper, shopManagerMapper);
        inOrder.verify(shopMapper).insert(newShop);
        inOrder.verify(shopManagerMapper).insertPrimary(4L, "試験 花子", "test@example.com", "hash");
        inOrder.verify(shopMapper).insertDefaultBusinessHours(4L);
    }

    @Test
    @DisplayName("メールアドレスが登録済み：500 になり、何も保存しない")
    void registerWithDuplicateEmail() {
        when(shopManagerMapper.existsByEmail("test@example.com")).thenReturn(true);

        assertThatThrownBy(() -> shopRegistrar.register(newShop, "試験 花子", "test@example.com", "password123"))
                .hasMessage("このメールアドレスはすでに登録されています")
                .extracting("status").isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        verifyNoInteractions(shopMapper);
    }
}
