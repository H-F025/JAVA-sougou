package com.example.dockerapi.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.example.dockerapi.TestData;
import com.example.dockerapi.service.AdminShopService;
import com.example.dockerapi.dto.shop.ShopCreateResponse;
import com.example.dockerapi.dto.shop.ShopUpdateRequest;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;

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

    @Test
    @DisplayName("A006：201 と店舗・仮パスワードが返る")
    void createShop() throws Exception {
        when(adminShopService.createShop(any()))
                .thenReturn(new ShopCreateResponse(TestData.shop("A-004", "registered"), "Temp123456"));

        mockMvc.perform(post("/api/shops")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "テスト食堂", "managerName": "試験 花子", "email": "test@example.com",
                                    "phone": "03-0000-0000", "address": "東京都青梅市1-1"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.shop.id").value("A-004"))
                .andExpect(jsonPath("$.tempPassword").value("Temp123456"));
    }

    @Test
    @DisplayName("A006：電話番号に文字が入っていると 400")
    void createShopWithWrongPhone() throws Exception {
        mockMvc.perform(post("/api/shops")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "テスト食堂", "managerName": "試験 花子", "email": "test@example.com",
                                    "phone": "abc", "address": "東京都青梅市1-1"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("電話番号は数字とハイフンで入力してください"));
        verifyNoInteractions(adminShopService);
    }

    @Test
    @DisplayName("A007：送った項目だけが入り、送らなかった項目は null になる")
    void updateShop() throws Exception {
        when(adminShopService.updateShop("A-001", new ShopUpdateRequest(null, "鈴木 二郎", null, null, null)))
                .thenReturn(TestData.shop("A-001", "registered"));

        mockMvc.perform(patch("/api/shops/A-001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"managerName": "鈴木 二郎"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("A-001"));
    }

    @Test
    @DisplayName("A007：店舗名が空文字だと 400")
    void updateShopWithEmptyName() throws Exception {
        mockMvc.perform(patch("/api/shops/A-001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": ""}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("店舗名は1〜50文字で入力してください"));
    }

    @Test
    @DisplayName("A008 : 200 と承認後の店舗が減る")
    void approveShop() throws Exception {
        when(adminShopService.approveShop("A-002")).thenReturn(TestData.shop("A-002", "registered"));

        mockMvc.perform(post("/api/shops/A-002/approve"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountStatus").value("registered"));
    }

    @Test
    @DisplayName("A009：200 が返る")
    void deleteShop() throws Exception {
        mockMvc.perform(delete("/api/shops/A-001"))
                .andExpect(status().isOk());
        verify(adminShopService).deleteShop("A-001");
    }
}
