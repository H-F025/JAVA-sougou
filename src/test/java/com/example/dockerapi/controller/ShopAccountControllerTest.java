package com.example.dockerapi.controller;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.example.dockerapi.TestData;
import com.example.dockerapi.dto.shop.ShopSignUpRequest;
import com.example.dockerapi.service.ShopAccountService;
import com.example.dockerapi.dto.shop.ShopLoginRequest;
import com.example.dockerapi.dto.shop.ShopLoginResponse;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ShopAccountController.class)
class ShopAccountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ShopAccountService shopAccountService;

    @Test
    @DisplayName("A010：201 と審査中の店舗が返る")
    void signUp() throws Exception {
        when(shopAccountService.signUp(
                new ShopSignUpRequest("新規カフェ", "cafe@example.com", "青梅 次郎", "password123")))
                .thenReturn(TestData.shop("A-004", "pending"));

        mockMvc.perform(post("/api/shop/new")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "新規カフェ", "email": "cafe@example.com",
                                  "managerName": "青梅 次郎", "password": "password123"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accountStatus").value("pending"));
    }

    @Test
    @DisplayName("A010：パスワードが7文字だと 400")
    void signUpWithShortPassword() throws Exception {
        mockMvc.perform(post("/api/shop/new")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "新規カフェ", "email": "cafe@example.com",
                                  "managerName": "青梅 次郎", "password": "1234567"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("パスワードは8〜100文字で入力してください"));
    }

    @Test
    @DisplayName("A011：200 と店舗IDが返る")
    void login() throws Exception {
        when(shopAccountService.login(new ShopLoginRequest("yakitori@example.com", "password123")))
                .thenReturn(new ShopLoginResponse("A-001"));

        mockMvc.perform(post("/api/shop/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "yakitori@example.com", "password": "password123"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shopId").value("A-001"));
    }

    @Test
    @DisplayName("A011：パスワードが空だと 400")
    void loginWithoutPassword() throws Exception {
        mockMvc.perform(post("/api/shop/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "yakitori@example.com", "password": ""}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("パスワードを入力してください"));
    }

    @Test
    @DisplayName("A012：200 が返る")
    void logout() throws Exception {
        mockMvc.perform(post("/api/shop/logout"))
                .andExpect(status().isOk());
        verify(shopAccountService).logout();
    }
}
