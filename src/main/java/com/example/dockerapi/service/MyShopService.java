package com.example.dockerapi.service;

import com.example.dockerapi.dto.shop.ShopResponse;
import com.example.dockerapi.dto.shop.MyShopUpdateRequest;
import com.example.dockerapi.mapper.ShopMapper;
import com.example.dockerapi.dto.shop.BusinessHour;
import com.example.dockerapi.entity.BusinessHourRow;
import com.example.dockerapi.exception.ApiException;
import com.example.dockerapi.util.HoursFormat;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

/** ログイン中の店舗の情報 */
@Service
public class MyShopService {

    private static final int DAYS_PER_WEEK = 7;
    private final LoginSession loginSession;
    private final ShopReader shopReader;
    private final ShopMapper shopMapper;

    public MyShopService(LoginSession loginSession, ShopReader shopReader, ShopMapper shopMapper) {
        this.loginSession = loginSession;
        this.shopReader = shopReader;
        this.shopMapper = shopMapper;
    }

    public ShopResponse getMyShop() {
        return shopReader.getById(loginSession.requireShopId());
    }

    @Transactional
    public ShopResponse updateMyShop(MyShopUpdateRequest request) {
        Long shopId = loginSession.requireShopId();
        if (request.businessHours() != null) {
            updateBusinessHours(shopId, request.businessHours());
        }
        shopMapper.updateByShop(shopId, request);
        return shopReader.getById(shopId);
    }

    private void updateBusinessHours(Long shopId, List<BusinessHour> hours) {
        if (hours.stream().map(BusinessHour::day).distinct().count() != DAYS_PER_WEEK) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "営業時間は7曜日分を送ってください");
        }
        for (BusinessHour hour : hours) {
            HoursFormat.Range range = new HoursFormat.Range(null, null); // 定休日は両方 NULL
            if (!hour.isHoliday()) {
                range = HoursFormat.toDb(hour.hours());
                if (range == null) {
                    throw new ApiException(HttpStatus.BAD_REQUEST, "営業時間は 17:00~23:00 の形で入力してください");
                }
            }
            shopMapper.updateBusinessHour(new BusinessHourRow(
                    shopId, hour.day(), range.open(), range.close(), hour.isHoliday()));
        }
    }
}
