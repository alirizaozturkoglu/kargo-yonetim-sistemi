package com.kargo.ortak.istisna;

public class ZatenVarException extends KargoSistemiException {

    public ZatenVarException(String mesaj) {
        super(mesaj);
    }

    @Override
    public HataKodu hataKodu() {
        return HataKodu.ZATEN_VAR;
    }
}
