package com.kargo.ortak.model;

import java.util.regex.Pattern;

public final class LogMetni {

    private static final Pattern KONTROL_KARAKTERLERI = Pattern.compile("[\\p{Cntrl}\\u2028\\u2029]");
    private static final int EN_UZUN = 250;

    private LogMetni() {
    }

    public static String temizle(String metin) {
        if (metin == null) {
            return "-";
        }
        String temiz = KONTROL_KARAKTERLERI.matcher(metin).replaceAll(" ").strip();
        return temiz.length() > EN_UZUN ? temiz.substring(0, EN_UZUN) : temiz;
    }
}
