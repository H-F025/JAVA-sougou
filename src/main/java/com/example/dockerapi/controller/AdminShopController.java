package com.example.dockerapi.controller;

import com.example.dockerapi.dto.shop.ShopUpdateRequest;
import com.example.dockerapi.dto.shop.ShopResponse;
import com.example.dockerapi.service.AdminShopService;
import com.example.dockerapi.dto.shop.ShopCreateRequest;
import com.example.dockerapi.dto.shop.ShopCreateResponse;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/** 管理者が行う店舗の登録・更新・審査 */
@RestController
@RequestMapping("/api/shops")
public class AdminShopController {

    private final AdminShopService adminShopService;

    public AdminShopController(AdminShopService adminShopService) {
        this.adminShopService = adminShopService;
    }

    /** A004 店舗一覧取得 */
    @GetMapping
    public List<ShopResponse> getShops() {
        return adminShopService.getShops();
    }

    /** A005 店舗詳細取得 */
    @GetMapping("/{id}")
    public ShopResponse getShop(@PathVariable("id") String id) {
        return adminShopService.getShop(id);
    }

    /** A006 店舗登録 */
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public ShopCreateResponse createShop(@Valid @RequestBody ShopCreateRequest request) {
        return adminShopService.createShop(request);
    }

    /** A007 店舗更新 */
    @PatchMapping("/{id}")
    public ShopResponse updateShop(@PathVariable("id") String id, @Valid @RequestBody ShopUpdateRequest request) {
        return adminShopService.updateShop(id, request);
    }

    /** A008 審査承認 */
    @PostMapping("/{id}/approve")
    public ShopResponse approveShop(@PathVariable("id") String id) {
        return adminShopService.approveShop(id);
    }

    /** A009 店舗削除 */
    @DeleteMapping("/{id}")
    public void deleteShop(@PathVariable("id") String id) {
        adminShopService.deleteShop(id);
    }
}