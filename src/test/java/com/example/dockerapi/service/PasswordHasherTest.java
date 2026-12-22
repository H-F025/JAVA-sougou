package com.example.dockerapi.service;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

public class PasswordHasherTest {

  private final PasswordHasher passwordHasher = new PasswordHasher();

  @Test
  @DisplayName("ハッシュ化した値と、元のパスワードが合う")
  void matchesOriginalPassword() {
    String hash = passwordHasher.hash("admin1234");

        assertThat(hash).isNotEqualTo("admin1234");
        assertThat(passwordHasher.matches("admin1234", hash)).isTrue();
        assertThat(passwordHasher.matches("wrong", hash)).isFalse();
    }

    @Test
    @DisplayName("72バイトを超えるパスワードは 400")
    void rejectsTooLongPassword() {
        // ひらがなは1文字3バイトなので、25文字で75バイト
        assertThatThrownBy(() -> passwordHasher.hash("あ".repeat(25)))
                .hasMessage("パスワードが長すぎます（半角72文字まで）")
                .extracting("status").isEqualTo(HttpStatus.BAD_REQUEST);
  }
}
