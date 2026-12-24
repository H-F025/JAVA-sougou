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
import com.example.dockerapi.entity.NewShop;
import com.example.dockerapi.dto.shop.ShopUpdateRequest;
import com.example.dockerapi.dto.shop.LatLng;
import com.example.dockerapi.dto.shop.MyShopUpdateRequest;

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

    @Autowired
    private ShopManagerMapper shopManagerMapper;

    @Test
    @DisplayName("登録：DB が付けた ID が入り、営業時間が7曜日分できる")
    void insert() {
        NewShop newShop = new NewShop("テスト食堂", "03-0000-0000", "東京都青梅市1-1", "registered");

        shopMapper.insert(newShop);
        shopManagerMapper.insertPrimary(newShop.getId(), "試験 花子", "test@example.com", "hash");
        shopMapper.insertDefaultBusinessHours(newShop.getId());

        ShopRow shop = shopMapper.findById(newShop.getId());
        assertThat(shop.name()).isEqualTo("テスト食堂");
        assertThat(shop.managerName()).isEqualTo("試験 花子");
        assertThat(shop.approvedAt()).isNotNull();
        assertThat(shopMapper.findBusinessHours(List.of(newShop.getId()))).hasSize(7)
                .allMatch(hour -> hour.openTime().equals(LocalTime.of(17, 0)) && !hour.isHoliday());
    }

    @Test
    @DisplayName("登録：審査中なら承認日時は入らず、空文字の電話番号も保存できる")
    void insertPending() {
        NewShop newShop = new NewShop("新規カフェ", "", "", "pending");

        shopMapper.insert(newShop);
        shopManagerMapper.insertPrimary(newShop.getId(), "青梅 次郎", "cafe@example.com", "hash");

        ShopRow shop = shopMapper.findById(newShop.getId());
        assertThat(shop.phone()).isEmpty();
        assertThat(shop.approvedAt()).isNull();
    }

    @Test
    @DisplayName("管理者の更新 : 送った項目だけが変わる")
    void updateByAdmin() {
      ShopRow before = shopMapper.findById(1L);

      shopMapper.updateByAdmin(1L, new ShopUpdateRequest("新しい名前", null, null, null, null));

      ShopRow after = shopMapper.findById(1L);
      assertThat(after.name()).isEqualTo("新しい名前");
      assertThat(after.phone()).isEqualTo(before.phone());
      assertThat(after.address()).isEqualTo(before.address());
      assertThat(after.updatedAt()).isAfter(before.updatedAt());
    }

    @Test
    @DisplayName("承認：審査中なら1件更新し、2回目は0件になる")
    void approve() {
        assertThat(shopMapper.approve(2L)).isEqualTo(1);
        assertThat(shopMapper.approve(2L)).isZero();

        ShopRow shop = shopMapper.findById(2L);
        assertThat(shop.accountStatus()).isEqualTo("registered");
        assertThat(shop.approvedAt()).isNotNull();
    }

    @Test
    @DisplayName("削除：営業時間と座席も一緒に消え、2回目は0件になる")
    void delete() {
        assertThat(shopMapper.delete(1L)).isEqualTo(1);
        assertThat(shopMapper.delete(1L)).isZero();

        assertThat(shopMapper.findById(1L)).isNull();
        assertThat(shopMapper.findBusinessHours(List.of(1L))).isEmpty();
        assertThat(shopMapper.findSeatTypes(List.of(1L))).isEmpty();
    }

    @Test
    @DisplayName("店舗の更新：送った項目だけが変わり、空文字は未登録に戻る")
    void updateByShop() {
        shopMapper.updateByShop(1L, new MyShopUpdateRequest(
                null, null, "", null, null, null, "恵比寿ビル 3F", null, false, null, null, new LatLng(35.0, 139.0)));

        ShopRow shop = shopMapper.findById(1L);
        assertThat(shop.building()).isEqualTo("恵比寿ビル 3F");
        assertThat(shop.genre()).isEmpty();
        assertThat(shop.isPublished()).isFalse();
        assertThat(shop.lat()).isEqualTo(35.0);
        assertThat(shop.lng()).isEqualTo(139.0);
        assertThat(shop.name()).isEqualTo("焼き鳥居酒屋 太郎");
        assertThat(shop.phone()).isEqualTo("03-1234-5678");
    }

    @Test
    @DisplayName("周辺店舗：半径の中の店舗を、近い順に取得する")
    void findNearby() {
        assertThat(shopMapper.findNearby(35.6467, 139.7101, 200))
                .extracting(ShopRow::id).containsExactly(3L, 1L);
        assertThat(shopMapper.findNearby(35.6467, 139.7101, 50)).isEmpty();
    }

    @Test
    @DisplayName("周辺店舗：掲載していない店舗は取得しない")
    void findNearbyWithoutUnpublished() {
        shopMapper.updateByShop(3L, new MyShopUpdateRequest(
                null, null, null, null, null, null, null, null, false, null, null, null));

        assertThat(shopMapper.findNearby(35.6467, 139.7101, 200))
                .extracting(ShopRow::id).containsExactly(1L);
    }

    @Test
    @DisplayName("営業時間の更新：定休日を営業日に変え、ほかの曜日は変わらない")
    void updateBusinessHour() {
        BusinessHourRow monday = new BusinessHourRow(1L, "mon", LocalTime.of(9, 0), LocalTime.of(15, 0), false);

        shopMapper.updateBusinessHour(monday);

        List<BusinessHourRow> hours = shopMapper.findBusinessHours(List.of(1L));
        assertThat(hours.get(0)).isEqualTo(monday);
        assertThat(hours.get(1).openTime()).isEqualTo(LocalTime.of(17, 0));
    }
}
