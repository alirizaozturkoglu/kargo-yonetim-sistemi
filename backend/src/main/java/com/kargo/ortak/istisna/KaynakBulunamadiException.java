package com.kargo.ortak.istisna;

public class KaynakBulunamadiException extends KargoSistemiException {

    public KaynakBulunamadiException(String kaynakAdi) {
        super(kaynakAdi + " bulunamadı.");
    }

    @Override
    public HataKodu hataKodu() {
        return HataKodu.KAYNAK_BULUNAMADI;
    }
}
