package com.example.dockerapi.mapper;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;

import com.example.dockerapi.entity.ShopManagerLogin;

@MapperTest
class ShopManagerMapperTest {

  @Autowired
  private ShopManagerMapper shopManagerMapper;

  @Test
  @DisplayName("メールアドレスが登録済みか分かる")
  void existsByEmail() {
    assertThat(shopManagerMapper.existsByEmail("yakitori@example.com")).isTrue();
    assertThat(shopManagerMapper.existsByEmail("none@example.com")).isFalse();
  }

  @Test
  @DisplayName("同じメールアドレスは、DB の UNIQUE で登録できない")
  void insertPrimaryWithDuplicateEmail() {
    assertThatThrownBy(() -> shopManagerMapper.insertPrimary(1L, "試験 花子", "yakitori@example.com", "hash"))
        .isInstanceOf(DuplicateKeyException.class);
  }

  @Autowired
  private ShopMapper shopMapper;

  @Test
  @DisplayName("自分のメールアドレスは重複とみなさず、他の店舗のものは重複とみなす")
  void existsByEmailExceptPrimary() {
    assertThat(shopManagerMapper.existsByEmailExceptPrimary("yakitori@example.com", 1L)).isFalse();
    assertThat(shopManagerMapper.existsByEmailExceptPrimary("yakitori@example.com", 3L)).isTrue();
  }

  @Test
  @DisplayName("代表者の更新 : 送った項目だけが変わり、他の店舗は変わらない")
  void updatePrimary() {
    shopManagerMapper.updatePrimary(1L, "鈴木 二郎", null);

    assertThat(shopMapper.findById(1L).managerName()).isEqualTo("鈴木 二郎");
    assertThat(shopMapper.findById(1L).email()).isEqualTo("yakitori@example.com");
    assertThat(shopMapper.findById(3L).managerName()).isEqualTo("鈴木 一郎");
  }

    @Test
    @DisplayName("ログイン情報：店舗の状態も一緒に取得する。いなければ null")
    void findLoginByEmail() {
        ShopManagerLogin manager = shopManagerMapper.findLoginByEmail("zirou@example.com");

        assertThat(manager.shopId()).isEqualTo(2L);
        assertThat(manager.passwordHash()).startsWith("$2a$");
        assertThat(manager.accountStatus()).isEqualTo("pending");
        assertThat(shopManagerMapper.findLoginByEmail("none@example.com")).isNull();
    }

    @Test
    @DisplayName("担当者の店舗ID を取得する。いなければ null")
    void findShopId() {
        assertThat(shopManagerMapper.findShopId(3L)).isEqualTo(3L);
        assertThat(shopManagerMapper.findShopId(999L)).isNull();
    }
}
