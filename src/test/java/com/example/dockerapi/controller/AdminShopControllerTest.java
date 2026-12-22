package com.example.dockerapi.controller;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.example.dockerapi.TestData;
import com.example.dockerapi.service.AdminShopService;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AdminShopController.class)
class AdminShopControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AdminShopService adminShopService;

    @Test
    @DisplayName("A004：200 と店舗の一覧が返る")
    void getShops() throws Exception {
        when(adminShopService.getShops()).thenReturn(List.of(TestData.shop("A-001", "registered")));

        mockMvc.perform(get("/api/shops"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value("A-001"))
                .andExpect(jsonPath("$[0].managerName").value("山田 太郎"))
                .andExpect(jsonPath("$[0].isPublished").value(true));
    }

    @Test
    @DisplayName("A005：200 と店舗の情報が返る")
    void getShop() throws Exception {
        when(adminShopService.getShop("A-001")).thenReturn(TestData.shop("A-001", "registered"));

        mockMvc.perform(get("/api/shops/A-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("A-001"));
    }
}
