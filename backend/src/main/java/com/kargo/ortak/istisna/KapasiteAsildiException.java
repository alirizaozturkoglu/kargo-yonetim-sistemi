package com.kargo.ortak.istisna;

public class KapasiteAsildiException extends KargoSistemiException {

    public KapasiteAsildiException(String mesaj) {
        super(mesaj);
    }

    @Override
    public HataKodu hataKodu() {
        return HataKodu.KAPASITE_ASILDI;
    }
}
