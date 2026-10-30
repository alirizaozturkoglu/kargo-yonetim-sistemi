package com.kargo.ortak.istisna;

public class YetkisizIslemException extends KargoSistemiException {

    public YetkisizIslemException(String mesaj) {
        super(mesaj);
    }

    @Override
    public HataKodu hataKodu() {
        return HataKodu.YETKISIZ_ISLEM;
    }
}
