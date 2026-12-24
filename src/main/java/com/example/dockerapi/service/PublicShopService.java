package com.example.dockerapi.service;

import com.example.dockerapi.dto.shop.PublicShopResponse;
import com.example.dockerapi.exception.ApiException;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/** 顧客画面で使う店舗の検索 */
@Service
public class PublicShopService {

    private static final int MAX_RADIUS = 1000;

    private final ShopReader shopReader;

    public PublicShopService(ShopReader shopReader) {
        this.shopReader = shopReader;
    }

    public List<PublicShopResponse> getNearbyShops(double lat, double lng, int radius) {
        // 「範囲の中か」で判定する（数字ではない NaN も 400 にできる）
        if (!(Math.abs(lat) <= 90 && Math.abs(lng) <= 180)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "現在地の緯度・経度が正しくありません");
        }
        if (radius < 1 || radius > MAX_RADIUS) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "半径は1〜1000mで指定してください");
        }
        return shopReader.findNearby(lat, lng, radius).stream().map(PublicShopResponse::from).toList();
    }
}
