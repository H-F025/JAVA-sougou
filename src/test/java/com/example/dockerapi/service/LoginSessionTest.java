package com.example.dockerapi.service;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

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
}
