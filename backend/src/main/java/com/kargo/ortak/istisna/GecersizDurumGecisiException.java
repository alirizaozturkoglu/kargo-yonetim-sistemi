package com.kargo.ortak.istisna;

public class GecersizDurumGecisiException extends KargoSistemiException {

    public GecersizDurumGecisiException(String mesaj) {
        super(mesaj);
    }

    @Override
    public HataKodu hataKodu() {
        return HataKodu.GECERSIZ_DURUM_GECISI;
    }
}
