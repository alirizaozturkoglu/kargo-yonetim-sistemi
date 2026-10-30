package com.kargo.ortak.model;

import com.kargo.ortak.istisna.DogrulamaException;

public final class Metin {

    private Metin() {
    }

    public static String zorunlu(String deger, String alanAdi, int enAz, int enCok) {
        if (deger == null || deger.isBlank()) {
            throw new DogrulamaException(alanAdi + " boş olamaz.");
        }
        String temiz = deger.strip();
        if (temiz.length() < enAz || temiz.length() > enCok) {
            throw new DogrulamaException(alanAdi + " " + enAz + " ile " + enCok + " karakter arasında olmalı.");
        }
        return temiz;
    }
}
