package com.example.dockerapi.service;

import com.example.dockerapi.dto.shop.ShopUpdateRequest;
import com.example.dockerapi.exception.ApiException;
import com.example.dockerapi.mapper.ShopManagerMapper;
import com.example.dockerapi.mapper.ShopMapper;
import com.example.dockerapi.dto.shop.ShopCreateRequest;
import com.example.dockerapi.dto.shop.ShopCreateResponse;
import com.example.dockerapi.dto.shop.ShopResponse;
import com.example.dockerapi.entity.NewShop;
import com.example.dockerapi.util.ShopIds;
import java.security.SecureRandom;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;

/** 管理者が行う店舗の登録・更新・審査 */
@Service
public class AdminShopService {

    /** 仮パスワードに使う文字（0とO、1とlなど、見間違えやすい文字は除く） */
    private static final String PASSWORD_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789";
    private static final int TEMP_PASSWORD_LENGTH = 10;

    private final LoginSession loginSession;
    private final ShopReader shopReader;
    private final ShopRegistrar shopRegistrar;
    private final ShopMailer shopMailer;
    private final ShopMapper shopMapper;
    private final ShopManagerMapper shopManagerMapper;
    private final SecureRandom random = new SecureRandom();

    public AdminShopService(
        LoginSession loginSession, ShopReader shopReader, ShopRegistrar shopRegistrar, ShopMailer shopMailer,
        ShopMapper shopMapper, ShopManagerMapper shopManagerMapper) {
        this.loginSession = loginSession;
        this.shopReader = shopReader;
        this.shopRegistrar = shopRegistrar;
        this.shopMailer = shopMailer;
        this.shopMapper = shopMapper;
        this.shopManagerMapper = shopManagerMapper;
    }

    public List<ShopResponse> getShops() {
        loginSession.requireAdminId();
        return shopReader.findAll();
    }

    public ShopResponse getShop(String shopId) {
        loginSession.requireAdminId();
        return shopReader.getById(ShopIds.toDb(shopId));
    }

    @Transactional
    public ShopCreateResponse createShop(ShopCreateRequest request) {
        loginSession.requireAdminId();
        String tempPassword = createTempPassword();
        Long id = shopRegistrar.register(
                new NewShop(request.name(), request.phone(), request.address(), "registered"),
                request.managerName(), request.email(), tempPassword);
        ShopResponse shop = shopReader.getById(id);
        shopMailer.sendAccountCreated(shop, tempPassword);
        return new ShopCreateResponse(shop, tempPassword);
    }

    private String createTempPassword() {
        StringBuilder password = new StringBuilder();
        for (int i = 0; i < TEMP_PASSWORD_LENGTH; i++) {
            password.append(PASSWORD_CHARS.charAt(random.nextInt(PASSWORD_CHARS.length())));
        }
        return password.toString();
    }

    @Transactional
    public ShopResponse updateShop(String shopId, ShopUpdateRequest request) {
        loginSession.requireAdminId();
        Long id = ShopIds.toDb(shopId);
        shopReader.getById(id); // なければ 404
        if (request.email() != null && shopManagerMapper.existsByEmailExceptPrimary(request.email(), id)) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "このメールアドレスはすでに登録されています");
        }
        shopMapper.updateByAdmin(id, request);
        shopManagerMapper.updatePrimary(id, request.managerName(), request.email());
        return shopReader.getById(id);
    }

    @Transactional
    public ShopResponse approveShop(String shopId) {
        loginSession.requireAdminId();
        Long id = ShopIds.toDb(shopId);
        shopReader.getById(id); // なければ 404
        if (shopMapper.approve(id) == 0) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "この店舗はすでに承認済みです");
        }
        ShopResponse shop = shopReader.getById(id);
        shopMailer.sendApproved(shop);
        return shop;
    }

    @Transactional
    public void deleteShop(String shopId) {
        loginSession.requireAdminId();
        Long id = ShopIds.toDb(shopId);
        if (id == null || shopMapper.delete(id) == 0) {
            throw new ApiException(HttpStatus.NOT_FOUND, "店舗が見つかりません");
        }
    }
}