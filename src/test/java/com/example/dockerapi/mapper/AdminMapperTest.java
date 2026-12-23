package com.example.dockerapi.mapper;

import static org.assertj.core.api.Assertions.*;

import com.example.dockerapi.entity.Admin;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

@MapperTest
class AdminMapperTest {

    @Autowired
    private AdminMapper adminMapper;

    @Test
    @DisplayName("メールアドレスで管理者を探す")
    void findByEmail() {
        Admin admin = adminMapper.findByEmail("admin@example.com");

        assertThat(admin.id()).isEqualTo(1L);
        assertThat(admin.name()).isEqualTo("田中");
        assertThat(admin.passwordHash()).startsWith("$2a$");
    }

    @Test
    @DisplayName("登録のないメールアドレスは null")
    void findByEmailNotFound() {
        assertThat(adminMapper.findByEmail("none@example.com")).isNull();
    }

    @Test
    @DisplayName("ID で管理者を探す。いなければ null")
    void findById() {
        assertThat(adminMapper.findById(1L).name()).isEqualTo("田中");
        assertThat(adminMapper.findById(999L)).isNull();
    }

    @Test
    @DisplayName("全員のメールアドレスを取得する")
    void findAllEmails() {
        assertThat(adminMapper.findAllEmails()).containsExactly("admin@example.com");
    }
}
