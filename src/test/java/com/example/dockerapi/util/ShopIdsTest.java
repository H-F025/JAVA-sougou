package com.example.dockerapi.util;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ShopIdsTest {

    @Test
    @DisplayName("DB → API：3桁になるように 0 で埋める")
    void toApi() {
        assertThat(ShopIds.toApi(1L)).isEqualTo("A-001");
        assertThat(ShopIds.toApi(1000L)).isEqualTo("A-1000");
    }

    @Test
    @DisplayName("API → DB：数字だけを取り出す")
    void toDb() {
        assertThat(ShopIds.toDb("A-001")).isEqualTo(1L);
        assertThat(ShopIds.toDb("A-1000")).isEqualTo(1000L);
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc", "A-1", "B-001", "001", ""})
    @DisplayName("API → DB：形が違う時は null")
    void toDbWithWrongFormat(String shopId) {
        assertThat(ShopIds.toDb(shopId)).isNull();
    }
}
