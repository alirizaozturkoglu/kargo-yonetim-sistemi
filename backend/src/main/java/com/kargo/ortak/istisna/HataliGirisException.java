package com.kargo.ortak.istisna;

public class HataliGirisException extends KargoSistemiException {

    public HataliGirisException() {
        super("Kullanıcı adı veya şifre hatalı ya da hesap geçici olarak kullanılamıyor.");
    }

    @Override
    public HataKodu hataKodu() {
        return HataKodu.GIRIS_HATALI;
    }
}
