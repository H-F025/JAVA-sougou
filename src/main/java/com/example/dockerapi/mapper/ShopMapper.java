package com.example.dockerapi.mapper;

import com.example.dockerapi.entity.BusinessHourRow;
import com.example.dockerapi.entity.SeatTypeRow;
import com.example.dockerapi.entity.ShopRow;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.example.dockerapi.entity.NewShop;

@Mapper
public interface ShopMapper {

    List<ShopRow> findAll();

    /** 複数の店舗の営業時間をまとめて取得（月曜から順） */
    List<BusinessHourRow> findBusinessHours(@Param("shopIds") List<Long> shopIds);

    /** 複数の店舗の座席をまとめて取得 */
    List<SeatTypeRow> findSeatTypes(@Param("shopIds") List<Long> shopIds);

    /** IDで探す。なければ null */
    ShopRow findById(Long id);

    /** 店舗を登録する。付いた id は shop に入る */
    void insert(NewShop shop);

    /** 7曜日分の営業時間（17:00〜23:00）を登録する */
    void insertDefaultBusinessHours(Long shopId);
}