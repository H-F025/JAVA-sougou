package com.example.dockerapi.controller;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import com.example.dockerapi.dto.admin.AdminLoginRequest;
import com.example.dockerapi.dto.admin.AdminResponse;
import com.example.dockerapi.service.AdminService;

/** 管理者のログイン・情報取得 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    /** A001 管理者ログイン */
    @PostMapping("/login")
    public AdminResponse login(@Valid @RequestBody AdminLoginRequest request) {
        return adminService.login(request);
    }

    /** A002 管理者ログアウト */
    @PostMapping("/logout")
    public void logout() {
        adminService.logout();
    }

    /** A003 管理者情報取得 */
    @GetMapping
    public AdminResponse getAdmin() {
        return adminService.getAdmin();
    }
}
