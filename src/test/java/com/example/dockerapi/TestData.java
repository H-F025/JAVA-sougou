package com.example.dockerapi;

import com.example.dockerapi.dto.shop.LatLng;
import com.example.dockerapi.dto.shop.ShopResponse;
import java.time.OffsetDateTime;
import java.util.List;

/** テストで使う見本のデータ */
public class TestData {

    private TestData() {}

    /** 店舗情報。ID とアカウントの状態だけを変えられる */
    public static ShopResponse shop(String id, String accountStatus) {
        OffsetDateTime now = OffsetDateTime.now();
        return new ShopResponse(
                id, "焼き鳥居酒屋 太郎", "山田 太郎", "yakitori@example.com", "03-1234-5678", "居酒屋",
                List.of(), "150-0013", "東京都渋谷区恵比寿1-2-3", "恵比寿ビル 2F", "https://example.com/yakitori",
                true, List.of(), "https://www.google.com/maps?q=35.6478,139.7112", new LatLng(35.6478, 139.7112),
                List.of(), now, accountStatus, now, now, now);
    }
}
