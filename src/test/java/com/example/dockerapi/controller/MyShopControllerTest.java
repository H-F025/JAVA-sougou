package com.example.dockerapi.controller;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.example.dockerapi.TestData;
import com.example.dockerapi.exception.ApiException;
import com.example.dockerapi.service.MyShopService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(MyShopController.class)
class MyShopControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MyShopService myShopService;

    @Test
    @DisplayName("A013：200 と自分の店舗の情報が返る")
    void getMyShop() throws Exception {
        when(myShopService.getMyShop()).thenReturn(TestData.shop("A-001", "registered"));

        mockMvc.perform(get("/api/shop"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("A-001"));
    }

    @Test
    @DisplayName("A013：未ログインだと 401")
    void getMyShopWithoutLogin() throws Exception {
        when(myShopService.getMyShop())
                .thenThrow(new ApiException(HttpStatus.UNAUTHORIZED, "ログインしてください"));

        mockMvc.perform(get("/api/shop"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("ログインしてください"));
    }
}
