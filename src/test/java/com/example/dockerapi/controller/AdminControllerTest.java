package com.example.dockerapi.controller;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;

import com.example.dockerapi.dto.admin.AdminLoginRequest;
import com.example.dockerapi.dto.admin.AdminResponse;
import com.example.dockerapi.service.AdminService;

@WebMvcTest(AdminController.class)
class AdminControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AdminService adminService;

    @Test
    @DisplayName("A001：200 と管理者の情報が返る")
    void login() throws Exception {
        when(adminService.login(new AdminLoginRequest("admin@example.com", "admin1234")))
                .thenReturn(new AdminResponse("1", "田中"));

        mockMvc.perform(post("/api/admin/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "admin@example.com", "password": "admin1234"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.adminId").value("1"))
                .andExpect(jsonPath("$.name").value("田中"));
    }

    @Test
    @DisplayName("A001：メールアドレスが空だと 400 になり、Service を呼ばない")
    void loginWithoutEmail() throws Exception {
        mockMvc.perform(post("/api/admin/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "", "password": "admin1234"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("メールアドレスを入力してください"));
        verifyNoInteractions(adminService);
    }

    @Test
    @DisplayName("A002：200 が返る")
    void logout() throws Exception {
        mockMvc.perform(post("/api/admin/logout"))
                .andExpect(status().isOk());
        verify(adminService).logout();
    }

    @Test
    @DisplayName("A003：200 と管理者の情報が返る")
    void getAdmin() throws Exception {
        when(adminService.getAdmin()).thenReturn(new AdminResponse("1", "田中"));

        mockMvc.perform(get("/api/admin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.adminId").value("1"))
                .andExpect(jsonPath("$.name").value("田中"));
    }
}
