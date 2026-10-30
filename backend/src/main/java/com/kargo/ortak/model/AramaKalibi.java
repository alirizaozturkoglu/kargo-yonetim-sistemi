package com.kargo.ortak.model;

import java.util.Locale;

public final class AramaKalibi {

    public static final char KACIS = '\\';

    private AramaKalibi() {
    }

    public static String icerir(String arama) {
        return "%" + kacisla(arama.strip().toLowerCase(Locale.ROOT)) + "%";
    }

    public static String ileBaslar(String arama) {
        return kacisla(arama.strip()) + "%";
    }

    private static String kacisla(String metin) {
        return metin.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
