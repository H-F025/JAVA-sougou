package com.example.dockerapi.service;

import com.example.dockerapi.dto.shop.BusinessHour;
import com.example.dockerapi.dto.shop.LatLng;
import com.example.dockerapi.dto.shop.SeatTypeResponse;
import com.example.dockerapi.dto.shop.ShopResponse;
import com.example.dockerapi.entity.BusinessHourRow;
import com.example.dockerapi.entity.SeatTypeRow;
import com.example.dockerapi.entity.ShopRow;
import com.example.dockerapi.mapper.ShopMapper;
import com.example.dockerapi.util.HoursFormat;
import com.example.dockerapi.util.ShopIds;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import com.example.dockerapi.exception.ApiException;
import org.springframework.http.HttpStatus;

/** 店舗情報を DB から取得して、返す形に組み立てる */
@Component
public class ShopReader {

    private final ShopMapper shopMapper;

    public ShopReader(ShopMapper shopMapper) {
        this.shopMapper = shopMapper;
    }

    public List<ShopResponse> findAll() {
        return toResponses(shopMapper.findAll());
    }

    private List<ShopResponse> toResponses(List<ShopRow> shops) {
        if (shops.isEmpty()) {
            return List.of();
        }
        List<Long> ids = shops.stream().map(ShopRow::id).toList();

        // まとめて取得してから、店舗IDごとに分ける
        Map<Long, List<BusinessHour>> hours = shopMapper.findBusinessHours(ids).stream()
                .collect(Collectors.groupingBy(BusinessHourRow::shopId,
                        Collectors.mapping(this::toBusinessHour, Collectors.toList())));
        Map<Long, List<SeatTypeResponse>> seats = shopMapper.findSeatTypes(ids).stream()
                .collect(Collectors.groupingBy(SeatTypeRow::shopId,
                        Collectors.mapping(this::toSeatType, Collectors.toList())));
        // 写真は A014 で保存できるようにするまで空
        Map<Long, List<String>> photos = Map.of();

        return shops.stream()
                .map(shop -> toResponse(shop,
                        photos.getOrDefault(shop.id(), List.of()),
                        hours.getOrDefault(shop.id(), List.of()),
                        seats.getOrDefault(shop.id(), List.of())))
                .toList();
    }

    private ShopResponse toResponse(
            ShopRow shop, List<String> photos, List<BusinessHour> hours, List<SeatTypeResponse> seats) {
        return new ShopResponse(
                ShopIds.toApi(shop.id()),
                shop.name(),
                shop.managerName(),
                shop.email(),
                shop.phone(),
                shop.genre(),
                photos,
                shop.postalCode(),
                shop.address(),
                shop.building(),
                shop.reservationUrl(),
                shop.isPublished(),
                hours,
                shop.mapUrl(),
                shop.lat() == null ? null : new LatLng(shop.lat(), shop.lng()),
                seats,
                shop.seatsUpdatedAt(),
                shop.accountStatus(),
                shop.approvedAt(),
                shop.createdAt(),
                shop.updatedAt());
    }

    private BusinessHour toBusinessHour(BusinessHourRow row) {
        return new BusinessHour(row.day(), HoursFormat.toApi(row.openTime(), row.closeTime()), row.isHoliday());
    }

    private SeatTypeResponse toSeatType(SeatTypeRow row) {
        return new SeatTypeResponse(String.valueOf(row.id()), row.name(), row.capacity(), row.total(), row.inUse());
    }

    /** DB の ID で1店舗を取得。なければ 404 */
    public ShopResponse getById(Long id) {
        ShopRow shop = id == null ? null : shopMapper.findById(id);
        if (shop == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "店舗が見つかりません");
        }
        return toResponses(List.of(shop)).get(0);
    }

    public List<ShopResponse> findNearby(double lat, double lng, int radius) {
        return toResponses(shopMapper.findNearby(lat, lng, radius));
    }
}