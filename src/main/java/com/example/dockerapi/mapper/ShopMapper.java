package com.example.dockerapi.mapper;

import com.example.dockerapi.entity.BusinessHourRow;
import com.example.dockerapi.entity.SeatTypeRow;
import com.example.dockerapi.entity.ShopRow;
import com.example.dockerapi.dto.shop.ShopUpdateRequest;
import com.example.dockerapi.entity.NewShop;
import com.example.dockerapi.dto.shop.MyShopUpdateRequest;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;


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

    /** 管理者による更新（null の項目は変えない） */
    void updateByAdmin(@Param("id") Long id, @Param("shop") ShopUpdateRequest shop);

    /** 審査中の店舗を承認する。更新した件数を返す（承認済みなら 0） */
    int approve(Long id);

    /** 店舗を削除する。削除した件数を返す */
    int delete(Long id);

    /** 店舗による更新（null の項目は変えない） */
    void updateByShop(@Param("id") Long id, @Param("shop") MyShopUpdateRequest shop);

    /** 半径 radius（m）の中にある掲載中の店舗（近い順） */
    List<ShopRow> findNearby(@Param("lat") double lat, @Param("lng") double lng, @Param("radius") int radius);

    /** 1曜日分の営業時間を更新する */
    void updateBusinessHour(BusinessHourRow hour);
}