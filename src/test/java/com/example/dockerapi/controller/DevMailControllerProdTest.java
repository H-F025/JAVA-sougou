package com.example.dockerapi.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/** 本番環境（dev 以外）では使えない */
@WebMvcTest(DevMailController.class)
@ActiveProfiles("prod")
class DevMailControllerProdTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("A020：本番環境では 404")
    void getMails() throws Exception {
        mockMvc.perform(get("/api/dev/mails"))
                .andExpect(status().isNotFound());
    }
}
