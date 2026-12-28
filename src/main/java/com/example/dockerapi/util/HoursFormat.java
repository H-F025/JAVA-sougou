package com.example.dockerapi.util;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** 営業時間の変換（DB の開店・閉店 → API の「17:00~23:00」） */
public class HoursFormat {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("H:mm");
    private static final Pattern FORMAT = Pattern.compile(
            "^((?:[01]?[0-9]|2[0-3]):[0-5][0-9])~((?:[01]?[0-9]|2[0-3]):[0-5][0-9]|24:00)$");

    /** 開店と閉店 */
    public record Range(LocalTime open, LocalTime close) {}

    private HoursFormat() {}

    /** 「17:00~23:00」→ 開店と閉店。形が違う時は null */
    public static Range toDb(String hours) {
        Matcher matcher = FORMAT.matcher(hours == null ? "" : hours.trim());
        if (!matcher.matches()) {
            return null;
        }
        String close = matcher.group(2);
        return new Range(
                LocalTime.parse(matcher.group(1), TIME),
                close.equals("24:00") ? LocalTime.MIDNIGHT : LocalTime.parse(close, TIME));
    }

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