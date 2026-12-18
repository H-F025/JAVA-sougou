package com.example.dockerapi.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** 店舗IDの変換（DB の 1 ⇔ API の A-001） */
public class ShopIds {

    private static final Pattern FORMAT = Pattern.compile("^A-([0-9]{3,18})$");

    private ShopIds() {}

    public static String toApi(Long id) {
        return String.format("A-%03d", id);
    }

    /** 形が違う時は null */
    public static Long toDb(String shopId) {
        Matcher matcher = FORMAT.matcher(shopId);
        return matcher.matches() ? Long.valueOf(matcher.group(1)) : null;
    }
}