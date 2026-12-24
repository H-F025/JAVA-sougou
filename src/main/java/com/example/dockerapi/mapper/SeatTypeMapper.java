package com.example.dockerapi.mapper;

import com.example.dockerapi.entity.SeatTypeRow;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface SeatTypeMapper {

    List<Long> findIds(Long shopId);

    void insert(SeatTypeRow seat);

    void update(SeatTypeRow seat);

    void delete(@Param("id") Long id, @Param("shopId") Long shopId);

    /** 店舗の「空席の最終更新日時」を今にする */
    void touchSeatsUpdatedAt(Long shopId);

    /** 利用中の数を変える。席数を超える時は更新せず 0 を返す */
    int updateInUse(@Param("id") Long id, @Param("shopId") Long shopId, @Param("inUse") int inUse);
}
