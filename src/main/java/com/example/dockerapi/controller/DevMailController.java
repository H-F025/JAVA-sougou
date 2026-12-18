package com.example.dockerapi.controller;

import com.example.dockerapi.dto.dev.DevMailResponse;
import com.example.dockerapi.service.MailService;
import java.util.List;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;

/** 送信したメールの確認（開発環境だけ） */
@Profile("dev")
@RestController
@RequestMapping("/api/dev")
public class DevMailController {

    private final MailService mailService;

    public DevMailController(MailService mailService) {
        this.mailService = mailService;
    }

    /** A020 送信メール一覧取得 */
    @GetMapping("/mails")
    public List<DevMailResponse> getMails() {
        return mailService.findAll();
    }
}
