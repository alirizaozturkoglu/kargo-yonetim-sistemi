package com.kargo.ortak.istisna;

public class CokFazlaIstekException extends KargoSistemiException {

    public CokFazlaIstekException() {
        super("Çok fazla istek gönderildi. Lütfen bir dakika sonra tekrar deneyin.");
    }

    @Override
    public HataKodu hataKodu() {
        return HataKodu.COK_FAZLA_ISTEK;
    }
}
