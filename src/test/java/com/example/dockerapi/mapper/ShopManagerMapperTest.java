package com.example.dockerapi.mapper;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;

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
}
