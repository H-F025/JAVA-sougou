package com.example.dockerapi.service;

import com.example.dockerapi.dto.dev.DevMailResponse;
import java.time.OffsetDateTime;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

/**
 * メールの送信。今は実際には送らず、記録だけする。
 * 本当に送る時は、send の中身だけを書き換える。
 */
@Service
public class MailService {

    /** 記録しておく件数 */
    private static final int MAX_MAILS = 100;

    private static final String SIGNATURE = "\n\n――――――――\n飲食店リアルタイム空席確認アプリ 運営事務局";

    private final Deque<DevMailResponse> mails = new ArrayDeque<>();

    public synchronized void send(String to, String subject, String body) {
        mails.addFirst(new DevMailResponse(
                UUID.randomUUID().toString(), to, subject, body + SIGNATURE, OffsetDateTime.now()));
        if (mails.size() > MAX_MAILS) {
            mails.removeLast();
        }
    }

    /** 送信したメール（新しい順） */
    public synchronized List<DevMailResponse> findAll() {
        return List.copyOf(mails);
    }
}