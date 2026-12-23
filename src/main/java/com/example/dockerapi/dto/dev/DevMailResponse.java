package com.example.dockerapi.dto.dev;

import java.time.OffsetDateTime;

/** 送信したメール（開発用） */
public record DevMailResponse(String id, String to, String subject, String body, OffsetDateTime sentAt) {}