package com.example.dockerapi.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.transaction.annotation.Transactional;

import com.example.dockerapi.dto.shop.SeatTypeRequest;
import com.example.dockerapi.dto.shop.ShopResponse;
import com.example.dockerapi.entity.SeatTypeRow;
import com.example.dockerapi.mapper.SeatTypeMapper;
import com.example.dockerapi.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/** 座席の登録と空席の更新 */
@Service
public class SeatService {

    private final LoginSession loginSession;
    private final SeatTypeMapper seatTypeMapper;
    private final ShopReader shopReader;

    public SeatService(LoginSession loginSession, SeatTypeMapper seatTypeMapper, ShopReader shopReader) {
          this.loginSession = loginSession;
          this.seatTypeMapper = seatTypeMapper;
          this.shopReader = shopReader;
    }

    @Transactional
    public ShopResponse saveSeatTypes(List<SeatTypeRequest> seats) {
      Long shopId = loginSession.requireShopId();
      // 今ある座席のID。使ったものから外していき、最後に残ったものを削除する
      Set<Long> restIds = new HashSet<>(seatTypeMapper.findIds(shopId));
          for (SeatTypeRequest seat : seats) {
              Long id = parseId(seat.id());
              int inUse = Math.min(seat.inUse(), seat.total()); // 席数を超えたら席数に合わせる
              SeatTypeRow row = new SeatTypeRow(id, shopId, seat.name(), seat.capacity(), seat.total(), inUse);
              if (restIds.remove(id)) {
                  seatTypeMapper.update(row);
              } else {
                  seatTypeMapper.insert(row);
              }
          }
          restIds.forEach(id -> seatTypeMapper.delete(id, shopId));
          seatTypeMapper.touchSeatsUpdatedAt(shopId);
          return shopReader.getById(shopId);
      }

    /** 数字でない ID（フロントで付けた仮の ID など）は null */
    private Long parseId(String id) {
        try {
            return Long.valueOf(id);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @Transactional
    public ShopResponse updateSeatUsage(String seatId, int inUse) {
        Long shopId = loginSession.requireShopId();
        Long id = parseId(seatId);
        if (id == null || !seatTypeMapper.findIds(shopId).contains(id)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "座席が見つかりません");
        }
        if (seatTypeMapper.updateInUse(id, shopId, inUse) == 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "利用中の数は席数以下で入力してください");
        }
        seatTypeMapper.touchSeatsUpdatedAt(shopId);
        return shopReader.getById(shopId);
    }
}
