package com.example.dockerapi.service;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

/** ログイン状態の保存と確認 */
@Component
public class LoginSession {

    private static final String ADMIN_ID = "adminId";

    private final HttpServletRequest request;

    public LoginSession(HttpServletRequest request) {
        this.request = request;
    }

    /** 管理者をログイン中にする */
    public void loginAdmin(Long adminId) {
        login(ADMIN_ID, adminId);
    }

    private void login(String key, Long id) {
        request.getSession();          // セッションがなければ作る
        request.changeSessionId();     // ログイン前のIDを使い回されないように変える
        request.getSession().setAttribute(key, id);
    }
}
