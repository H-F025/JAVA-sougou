package com.example.dockerapi.service;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.http.HttpStatus;

public class LoginSessionTest {

  private final MockHttpServletRequest request = new MockHttpServletRequest();
  private final LoginSession loginSession = new LoginSession(request);

    @Test
    @DisplayName("管理者ログイン: 管理者IDが入り、セッションのIDが変わる")
    void loginAdmin() {
      String oldSessionId = request.getSession().getId();

      loginSession.loginAdmin(1L);

      assertThat(request.getSession().getAttribute("adminId")).isEqualTo(1L);
      assertThat(request.getSession().getId()).isNotEqualTo(oldSessionId);
    }

    @Test
    @DisplayName("管理者ログイン中：管理者IDを返す")
    void requireAdminId() {
        loginSession.loginAdmin(1L);

        assertThat(loginSession.requireAdminId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("管理者が未ログイン：401")
    void requireAdminIdWithoutLogin() {
        assertThatThrownBy(loginSession::requireAdminId)
                .hasMessage("ログインしてください")
                .extracting("status").isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    @DisplayName("管理者ログアウト：ログアウトしたあとは 401")
    void logoutAdmin() {
        loginSession.loginAdmin(1L);

        loginSession.logoutAdmin();

        assertThatThrownBy(loginSession::requireAdminId).hasMessage("ログインしてください");
    }

    @Test
    @DisplayName("店舗ログイン：管理者のログインを残したまま、担当者IDが入る")
    void loginShop() {
        loginSession.loginAdmin(1L);

        loginSession.loginShop(10L);

        assertThat(request.getSession().getAttribute("managerId")).isEqualTo(10L);
        assertThat(loginSession.requireAdminId()).isEqualTo(1L);
    }
}
