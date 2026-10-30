package com.kargo.personel.dto;

public final class PersonelAlanKurallari {

    public static final String AD_SOYAD = "^[\\p{L}][\\p{L} '.-]{1,49}$";
    public static final String AD_SOYAD_MESAJI = "2-50 karakter olmalı ve sadece harf içermeli.";
    public static final String KULLANICI_ADI = "^[A-Za-z0-9._]{3,30}$";
    public static final String KULLANICI_ADI_MESAJI =
            "Kullanıcı adı 3-30 karakter olmalı; sadece harf, rakam, nokta ve alt çizgi içerebilir.";

    private PersonelAlanKurallari() {
    }
}
