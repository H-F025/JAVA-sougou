package com.example.dockerapi.controller;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.example.dockerapi.dto.dev.DevMailResponse;
import com.example.dockerapi.service.MailService;
import java.time.OffsetDateTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/** 開発環境（dev）では使える */
@WebMvcTest(DevMailController.class)
@ActiveProfiles("dev")
class DevMailControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MailService mailService;

    @Test
    @DisplayName("A020：200 と送信メールの一覧が返る")
    void getMails() throws Exception {
        when(mailService.findAll()).thenReturn(List.of(
                new DevMailResponse("1", "a@example.com", "件名", "本文", OffsetDateTime.now())));

        mockMvc.perform(get("/api/dev/mails"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].to").value("a@example.com"))
                .andExpect(jsonPath("$[0].subject").value("件名"));
    }
}
