package com.example.dockerapi.mapper;

import static org.assertj.core.api.Assertions.*;

import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;

import com.example.dockerapi.entity.SeatTypeRow;
import com.example.dockerapi.entity.BusinessHourRow;
import com.example.dockerapi.entity.ShopRow;

@MapperTest
class ShopMapperTest {

  @Autowired
  private ShopMapper shopMapper;

  @Test
  @DisplayName("一覧 : ID 順に取得し、代表の担当者も入る")
  void findAll() {
    List<ShopRow> shops = shopMapper.findAll();

    assertThat(shops).extracting(ShopRow::id).containsExactly(1L, 2L, 3L);
    assertThat(shops.get(0).managerName()).isEqualTo("山田 太郎");
    assertThat(shops.get(0).email()).isEqualTo("yakitori@example.com");
  }

  @Test
  @DisplayName("一覧 : 未登録 (NULL) の空文字、位置は null になる")
  void findAllWithNull() {
    ShopRow shop = shopMapper.findAll().get(1);

    assertThat(shop.genre()).isEmpty();
    assertThat(shop.mapUrl()).isEmpty();
    assertThat(shop.lat()).isNull();
  }

  @Test
  @DisplayName("営業時間 : 指定した店舗だけを、月曜から順に取得する")
  void findBusinessHours() {
    List<BusinessHourRow> hours = shopMapper.findBusinessHours(List.of(1L));

    assertThat(hours).extracting(BusinessHourRow::day)
                .containsExactly("mon", "tue", "wed", "thu", "fri", "sat", "sun");
        assertThat(hours.get(0)).isEqualTo(new BusinessHourRow(1L, "mon", null, null, true));
        assertThat(hours.get(4)).isEqualTo(
                new BusinessHourRow(1L, "fri", LocalTime.of(17, 0), LocalTime.of(1, 0), false));
  }

  @Test
  @DisplayName("座席 : 複数の店舗のぶんをまとめて取得する")
  void findSeatType() {
    List<SeatTypeRow> seats = shopMapper.findSeatTypes(List.of(1L, 3L));

    assertThat(seats).extracting(SeatTypeRow::shopId).containsExactly(1L, 1L, 1L, 3L);
    assertThat(seats.get(0)).isEqualTo(new SeatTypeRow(1L, 1L, "カウンター", 1, 6, 4));
  }

  @Test
  @DisplayName("詳細 : ID の店舗を取得する。なければ null")
  void findById() {
    assertThat(shopMapper.findById(1L).name()).isEqualTo("焼き鳥居酒屋 太郎");
    assertThat(shopMapper.findById(999L)).isNull();
  }
}
