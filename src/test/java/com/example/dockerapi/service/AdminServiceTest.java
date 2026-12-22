package com.example.dockerapi.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.http.HttpStatus;


import com.example.dockerapi.dto.admin.AdminLoginRequest;
import com.example.dockerapi.dto.admin.AdminResponse;
import com.example.dockerapi.entity.Admin;
import com.example.dockerapi.mapper.AdminMapper;
import com.example.dockerapi.exception.ApiException;
import com.example.dockerapi.exception.ApiException;

@ExtendWith(MockitoExtension.class)
class AdminServiceTest {

  @Mock
  private AdminMapper adminMapper;
  @Mock
  private PasswordHasher passwordHasher;
  @Mock
  private LoginSession loginSession;

  @InjectMocks
  private AdminService adminService;

  @Test
  @DisplayName("ログイン成功: 管理者の情報を返し、ログイン中にする")
  void login() {
    when(adminMapper.findByEmail("admin@example.com")).thenReturn(new Admin(1L, "田中", "hash"));
    when(passwordHasher.matches("admin1234", "hash")).thenReturn(true);

    AdminResponse response = adminService.login(new AdminLoginRequest("admin@example.com", "admin1234"));

    assertThat(response).isEqualTo(new AdminResponse("1", "田中"));
    verify(loginSession).loginAdmin(1L);
  }

    @Test
    @DisplayName("パスワード違い: 401 になり、ログイン中にしない")
    void loginWithWrongPassword() {
      when(adminMapper.findByEmail("admin@example.com")).thenReturn(new Admin(1L, "田中","hash"));
      when(passwordHasher.matches("wrong", "hash")).thenReturn(false);

      assertThatThrownBy(() -> adminService.login(new AdminLoginRequest("admin@example.com", "wrong")))
          .hasMessage("メールアドレスまたはパスワードが正しくありません")
          .extracting("status").isEqualTo(HttpStatus.UNAUTHORIZED);
      verify(loginSession, never()).loginAdmin(any());
    }

    @Test
    @DisplayName("登録のないメールアドレス：パスワード違いと同じ 401")
    void loginWithUnknownEmail() {
        when(adminMapper.findByEmail("none@example.com")).thenReturn(null);

        assertThatThrownBy(() -> adminService.login(new AdminLoginRequest("none@example.com", "admin1234")))
                .hasMessage("メールアドレスまたはパスワードが正しくありません")
                .extracting("status").isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    @DisplayName("ログアウト：ログイン状態を消す")
    void logout() {
        adminService.logout();

        verify(loginSession).logoutAdmin();
    }

    @Test
    @DisplayName("未ログインでログアウト：401 になる")
    void logoutWithoutLogin() {
        when(loginSession.requireAdminId())
                .thenThrow(new ApiException(HttpStatus.UNAUTHORIZED, "ログインしてください"));

        assertThatThrownBy(() -> adminService.logout()).hasMessage("ログインしてください");
        verify(loginSession, never()).logoutAdmin();
    }

    @Test
    @DisplayName("情報取得：ログイン中の管理者の情報を返す")
    void getAdmin() {
        when(loginSession.requireAdminId()).thenReturn(1L);
        when(adminMapper.findById(1L)).thenReturn(new Admin(1L, "田中", "hash"));

        assertThat(adminService.getAdmin()).isEqualTo(new AdminResponse("1", "田中"));
    }

    @Test
    @DisplayName("情報取得：管理者が DB にいなければ 401")
    void getAdminNotFound() {
        when(loginSession.requireAdminId()).thenReturn(1L);
        when(adminMapper.findById(1L)).thenReturn(null);

        assertThatThrownBy(() -> adminService.getAdmin())
                .hasMessage("ログインしてください")
                .extracting("status").isEqualTo(HttpStatus.UNAUTHORIZED);
    }
}