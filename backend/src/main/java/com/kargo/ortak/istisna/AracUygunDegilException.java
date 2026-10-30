package com.kargo.ortak.istisna;

public class AracUygunDegilException extends KargoSistemiException {

    public AracUygunDegilException(String mesaj) {
        super(mesaj);
    }

    @Override
    public HataKodu hataKodu() {
        return HataKodu.ARAC_UYGUN_DEGIL;
    }
}
