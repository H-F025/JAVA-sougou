package com.example.dockerapi.controller;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.example.dockerapi.TestData;
import com.example.dockerapi.dto.shop.PublicShopResponse;
import com.example.dockerapi.service.PublicShopService;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(PublicShopController.class)
class PublicShopControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PublicShopService publicShopService;

    @Test
    @DisplayName("A018：radius を省略すると 200m で探し、担当者名とメールアドレスは返さない")
    void getNearbyShops() throws Exception {
        when(publicShopService.getNearbyShops(35.6467, 139.7101, 200))
                .thenReturn(List.of(PublicShopResponse.from(TestData.shop("A-001", "registered"))));

        mockMvc.perform(get("/api/public/shops").param("lat", "35.6467").param("lng", "139.7101"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("A-001"))
                .andExpect(jsonPath("$[0].managerName").doesNotExist())
                .andExpect(jsonPath("$[0].email").doesNotExist());
    }

    @Test
    @DisplayName("A018：緯度がないと 400")
    void getNearbyShopsWithoutLat() throws Exception {
        mockMvc.perform(get("/api/public/shops").param("lng", "139.7101"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("入力内容が正しくありません"));
    }
}
