package com.example.dockerapi.mapper;

import static org.assertj.core.api.Assertions.*;

import com.example.dockerapi.entity.SeatTypeRow;
import java.time.OffsetDateTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

@MapperTest
class SeatTypeMapperTest {

    @Autowired
    private SeatTypeMapper seatTypeMapper;
    @Autowired
    private ShopMapper shopMapper;

    @Test
    @DisplayName("自分の店舗の座席IDだけを取得する")
    void findIds() {
        assertThat(seatTypeMapper.findIds(1L)).containsExactlyInAnyOrder(1L, 2L, 3L);
    }

    @Test
    @DisplayName("追加：座席が1件増える")
    void insert() {
        seatTypeMapper.insert(new SeatTypeRow(null, 1L, "テラス", 2, 3, 0));

        assertThat(shopMapper.findSeatTypes(List.of(1L))).extracting(SeatTypeRow::name)
                .containsExactly("カウンター", "テーブル(4人)", "個室(6人)", "テラス");
    }

    @Test
    @DisplayName("変更：座席の内容が変わる")
    void update() {
        SeatTypeRow counter = new SeatTypeRow(1L, 1L, "カウンター", 1, 8, 5);

        seatTypeMapper.update(counter);

        assertThat(shopMapper.findSeatTypes(List.of(1L)).get(0)).isEqualTo(counter);
    }

    @Test
    @DisplayName("変更・削除：ほかの店舗の座席は変えられない")
    void otherShopSeat() {
        seatTypeMapper.update(new SeatTypeRow(4L, 1L, "変更", 1, 1, 0));
        seatTypeMapper.delete(4L, 1L);

        assertThat(shopMapper.findSeatTypes(List.of(3L)))
                .containsExactly(new SeatTypeRow(4L, 3L, "カウンター", 1, 10, 7));
    }

    @Test
    @DisplayName("削除：自分の店舗の座席が消える")
    void delete() {
        seatTypeMapper.delete(1L, 1L);

        assertThat(seatTypeMapper.findIds(1L)).containsExactlyInAnyOrder(2L, 3L);
    }

    @Test
    @DisplayName("空席の最終更新日時が新しくなる")
    void touchSeatsUpdatedAt() {
        OffsetDateTime before = shopMapper.findById(1L).seatsUpdatedAt();

        seatTypeMapper.touchSeatsUpdatedAt(1L);

        assertThat(shopMapper.findById(1L).seatsUpdatedAt()).isAfter(before);
    }

    @Test
    @DisplayName("空席更新：席数までは更新でき、超えると0件になる")
    void updateInUse() {
        assertThat(seatTypeMapper.updateInUse(1L, 1L, 6)).isEqualTo(1);
        assertThat(seatTypeMapper.updateInUse(1L, 1L, 7)).isZero();

        assertThat(shopMapper.findSeatTypes(List.of(1L)).get(0).inUse()).isEqualTo(6);
    }

    @Test
    @DisplayName("空席更新：ほかの店舗の座席は更新できない")
    void updateInUseOfOtherShop() {
        assertThat(seatTypeMapper.updateInUse(4L, 1L, 1)).isZero();
    }
}
