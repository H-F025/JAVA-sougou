package com.example.dockerapi.controller;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.example.dockerapi.TestData;
import com.example.dockerapi.dto.shop.ShopSignUpRequest;
import com.example.dockerapi.service.ShopAccountService;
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
}
