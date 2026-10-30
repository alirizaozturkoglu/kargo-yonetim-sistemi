package com.kargo.ortak.istisna;

public abstract class KargoSistemiException extends RuntimeException {

    protected KargoSistemiException(String mesaj) {
        super(mesaj);
    }

    public abstract HataKodu hataKodu();
}
