package com.kargo.ortak.istisna;

public class DogrulamaException extends KargoSistemiException {

    public DogrulamaException(String mesaj) {
        super(mesaj);
    }

    @Override
    public HataKodu hataKodu() {
        return HataKodu.DOGRULAMA_HATASI;
    }
}
