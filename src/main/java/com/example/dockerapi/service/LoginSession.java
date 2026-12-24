package com.example.dockerapi.service;

import com.example.dockerapi.exception.ApiException;
import com.example.dockerapi.mapper.ShopManagerMapper;

import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;
import org.springframework.http.HttpStatus;

/** ログイン状態の保存と確認 */
@Component
public class LoginSession {

    private static final String ADMIN_ID = "adminId";
    private static final String MANAGER_ID = "managerId";

    private final HttpServletRequest request;
    private final ShopManagerMapper shopManagerMapper;

    public LoginSession(HttpServletRequest request, ShopManagerMapper shopManagerMapper) {
        this.request = request;
        this.shopManagerMapper = shopManagerMapper;
    }

    /** 管理者をログイン中にする */
    public void loginAdmin(Long adminId) {
        login(ADMIN_ID, adminId);
    }

    /** ログイン中の管理者ID。未ログインなら 401 */
    public Long requireAdminId() {
        return require(ADMIN_ID);
    }

    /** 管理者だけログアウトする（店舗のログインは残す） */
    public void logoutAdmin() {
        logout(ADMIN_ID);
    }

    private void login(String key, Long id) {
        request.getSession();          // セッションがなければ作る
        request.changeSessionId();     // ログイン前のIDを使い回されないように変える
        request.getSession().setAttribute(key, id);
    }

    private Long require(String key) {
        HttpSession session = request.getSession(false); // なければ作らずに null
        Long id = session == null ? null : (Long) session.getAttribute(key);
        if (id == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "ログインしてください");
        }
        return id;
    }

    private void logout(String key) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.removeAttribute(key);
        }
    }

    /** 店舗の担当者をログイン中にする */
    public void loginShop(Long managerId) {
        login(MANAGER_ID, managerId);
    }

    /** ログイン中の担当者ID。未ログインなら 401 */
    public Long requireManagerId() {
        return require(MANAGER_ID);
    }

    /** ログイン中の担当者の店舗ID（DB）。未ログインか、店舗が削除されていたら 401 */
    public Long requireShopId() {
        Long shopId = shopManagerMapper.findShopId(requireManagerId());
        if (shopId == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "ログインしてください");
        }
        return shopId;
    }

    /** 店舗だけログアウトする（管理者のログインは残す） */
    public void logoutShop() {
        logout(MANAGER_ID);
    }
}
