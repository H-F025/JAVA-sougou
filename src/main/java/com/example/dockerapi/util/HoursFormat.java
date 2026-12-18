package com.example.dockerapi.util;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/** 営業時間の変換（DB の開店・閉店 → API の「17:00~23:00」） */
public class HoursFormat {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    private HoursFormat() {}

    /** 定休日（NULL）は空文字 */
    public static String toApi(LocalTime open, LocalTime close) {
        if (open == null || close == null) {
            return "";
        }
        // LocalTime は 24:00 を持てないので、閉店の 0:00 は 24:00 と表示する
        String closeText = close.equals(LocalTime.MIDNIGHT) ? "24:00" : close.format(TIME);
        return open.format(TIME) + "~" + closeText;
    }
}