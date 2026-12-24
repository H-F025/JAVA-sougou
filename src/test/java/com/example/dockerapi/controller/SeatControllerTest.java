package com.example.dockerapi.controller;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.example.dockerapi.TestData;
import com.example.dockerapi.dto.shop.SeatTypeRequest;
import com.example.dockerapi.service.SeatService;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(SeatController.class)
class SeatControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SeatService seatService;

    @Test
    @DisplayName("A016：200 と更新後の店舗が返る")
    void saveSeatTypes() throws Exception {
        when(seatService.saveSeatTypes(List.of(new SeatTypeRequest("1", "カウンター", 1, 8, 4))))
                .thenReturn(TestData.shop("A-001", "registered"));

        mockMvc.perform(put("/api/shop/seat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"seatTypes": [{"id": "1", "name": "カウンター", "capacity": 1, "total": 8, "inUse": 4}]}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("A-001"));
    }

    @Test
    @DisplayName("A016：席数が100だと 400")
    void saveSeatTypesWithTooManySeats() throws Exception {
        mockMvc.perform(put("/api/shop/seat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"seatTypes": [{"id": "1", "name": "カウンター", "capacity": 1, "total": 100, "inUse": 4}]}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("席数は1〜99で入力してください"));
    }

    @Test
    @DisplayName("A017：200 と更新後の店舗が返る")
    void updateSeatUsage() throws Exception {
        when(seatService.updateSeatUsage("1", 5)).thenReturn(TestData.shop("A-001", "registered"));

        mockMvc.perform(patch("/api/shop/seat/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"inUse": 5}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("A-001"));
    }

    @Test
    @DisplayName("A017：利用中の数がマイナスだと 400")
    void updateSeatUsageWithMinus() throws Exception {
        mockMvc.perform(patch("/api/shop/seat/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"inUse": -1}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("利用中の数は0以上で入力してください"));
    }
}
