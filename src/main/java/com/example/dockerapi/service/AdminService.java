package com.example.dockerapi.service;

import com.example.dockerapi.dto.admin.AdminLoginRequest;
import com.example.dockerapi.dto.admin.AdminResponse;
import com.example.dockerapi.entity.Admin;
import com.example.dockerapi.exception.ApiException;
import com.example.dockerapi.mapper.AdminMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/** 管理者のログイン・情報取得 */
@Service
public class AdminService {

    private final AdminMapper adminMapper;
    private final PasswordHasher passwordHasher;
    private final LoginSession loginSession;

    public AdminService(AdminMapper adminMapper, PasswordHasher passwordHasher, LoginSession loginSession) {
        this.adminMapper = adminMapper;
        this.passwordHasher = passwordHasher;
        this.loginSession = loginSession;
    }

    public AdminResponse login(AdminLoginRequest request) {
        Admin admin = adminMapper.findByEmail(request.email());
        // どちらが違うかは教えない（登録済みのメールアドレスを調べられないように）
        if (admin == null || !passwordHasher.matches(request.password(), admin.passwordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "メールアドレスまたはパスワードが正しくありません");
        }
        loginSession.loginAdmin(admin.id());
        return toResponse(admin);
    }

    public void logout() {
        loginSession.requireAdminId();
        loginSession.logoutAdmin();
    }

    private AdminResponse toResponse(Admin admin) {
        return new AdminResponse(String.valueOf(admin.id()), admin.name());
    }

    public AdminResponse getAdmin() {
        Admin admin = adminMapper.findById(loginSession.requireAdminId());
        if (admin == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "ログインしてください");
        }
        return toResponse(admin);
    }
}
