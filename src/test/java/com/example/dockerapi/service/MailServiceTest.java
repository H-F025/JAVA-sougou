package com.example.dockerapi.service;

import static org.assertj.core.api.Assertions.*;

import com.example.dockerapi.dto.dev.DevMailResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class MailServiceTest {

    private final MailService mailService = new MailService();

    @Test
    @DisplayName("送ったメールが、新しい順に記録される")
    void send() {
        mailService.send("a@example.com", "1通目", "本文1");
        mailService.send("b@example.com", "2通目", "本文2");

        assertThat(mailService.findAll()).extracting(DevMailResponse::subject).containsExactly("2通目", "1通目");
    }

    @Test
    @DisplayName("宛先と本文が記録され、本文の最後に署名が付く")
    void sendWithSignature() {
        mailService.send("a@example.com", "件名", "本文");

        DevMailResponse mail = mailService.findAll().get(0);
        assertThat(mail.to()).isEqualTo("a@example.com");
        assertThat(mail.body()).startsWith("本文").endsWith("運営事務局");
    }

    @Test
    @DisplayName("100件を超えたら、古いものから消える")
    void keepsLatest100() {
        for (int i = 1; i <= 101; i++) {
            mailService.send("a@example.com", i + "通目", "本文");
        }

        assertThat(mailService.findAll()).hasSize(100)
                .extracting(DevMailResponse::subject).contains("101通目").doesNotContain("1通目");
    }
}