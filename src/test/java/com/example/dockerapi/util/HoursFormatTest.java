package com.example.dockerapi.util;

import static org.assertj.core.api.Assertions.*;

import java.time.LocalTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class HoursFormatTest {

    @Test
    @DisplayName("DB → API：「17:00~23:00」の形になる")
    void toApi() {
        assertThat(HoursFormat.toApi(LocalTime.of(17, 0), LocalTime.of(23, 0))).isEqualTo("17:00~23:00");
    }

    @Test
    @DisplayName("DB → API：1桁の時刻は 0 を付けない（フロントと同じ形）")
    void toApiWithOneDigitHour() {
        assertThat(HoursFormat.toApi(LocalTime.of(17, 0), LocalTime.of(1, 0))).isEqualTo("17:00~1:00");
    }

    @Test
    @DisplayName("DB → API：閉店の 0:00 は 24:00 と表示する")
    void toApiWithMidnight() {
        assertThat(HoursFormat.toApi(LocalTime.of(17, 0), LocalTime.MIDNIGHT)).isEqualTo("17:00~24:00");
    }

    @Test
    @DisplayName("DB → API：定休日（NULL）は空文字")
    void toApiWithHoliday() {
        assertThat(HoursFormat.toApi(null, null)).isEmpty();
    }
}
