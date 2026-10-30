package com.kargo.ortak.zaman;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;

public final class IsGunu {

    public static final ZoneId TURKIYE = ZoneId.of("Europe/Istanbul");

    private IsGunu() {
    }

    public static LocalDate bugun(Clock saat) {
        return LocalDate.now(saat.withZone(TURKIYE));
    }

    public static LocalDate ekle(LocalDate baslangic, int isGunuSayisi) {
        LocalDate tarih = baslangic;
        int eklenen = 0;
        while (eklenen < isGunuSayisi) {
            tarih = tarih.plusDays(1);
            if (isGunuMu(tarih)) {
                eklenen++;
            }
        }
        return tarih;
    }

    private static boolean isGunuMu(LocalDate tarih) {
        return tarih.getDayOfWeek() != DayOfWeek.SATURDAY && tarih.getDayOfWeek() != DayOfWeek.SUNDAY;
    }
}
