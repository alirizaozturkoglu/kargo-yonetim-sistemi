package com.kargo.personel.servis;

import com.kargo.ortak.istisna.DogrulamaException;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

public final class SifreKurali {

    public static final int EN_KISA = 10;
    public static final int EN_UZUN_BAYT = 72;

    private SifreKurali() {
    }

    public static void dogrula(String sifre, String kullaniciAdi) {
        if (sifre == null || sifre.length() < EN_KISA) {
            throw new DogrulamaException("Şifre en az " + EN_KISA + " karakter olmalı.");
        }
        if (sifre.getBytes(StandardCharsets.UTF_8).length > EN_UZUN_BAYT) {
            throw new DogrulamaException("Şifre çok uzun.");
        }
        if (!sifre.chars().anyMatch(Character::isLetter) || !sifre.chars().anyMatch(Character::isDigit)) {
            throw new DogrulamaException("Şifre en az bir harf ve bir rakam içermeli.");
        }
        if (sifre.chars().anyMatch(Character::isWhitespace)) {
            throw new DogrulamaException("Şifre boşluk içeremez.");
        }
        if (kullaniciAdi != null && sifre.toLowerCase(Locale.ROOT).contains(kullaniciAdi.toLowerCase(Locale.ROOT))) {
            throw new DogrulamaException("Şifre kullanıcı adını içeremez.");
        }
    }
}
