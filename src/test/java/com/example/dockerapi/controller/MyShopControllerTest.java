package com.example.dockerapi.controller;

import static org.mockito.ArgumentMatchers.any;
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
import org.springframework.http.MediaType;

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

    @Test
    @DisplayName("A014：200 と更新後の店舗が返る")
    void updateMyShop() throws Exception {
        when(myShopService.updateMyShop(any())).thenReturn(TestData.shop("A-001", "registered"));

        mockMvc.perform(patch("/api/shop")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"building": "恵比寿ビル 3F"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("A-001"));
    }

    @Test
    @DisplayName("A014：郵便番号にハイフンがないと 400")
    void updateMyShopWithWrongPostalCode() throws Exception {
        mockMvc.perform(patch("/api/shop")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"postalCode": "1500013"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("郵便番号は 150-0013 の形で入力してください"));
    }
}
