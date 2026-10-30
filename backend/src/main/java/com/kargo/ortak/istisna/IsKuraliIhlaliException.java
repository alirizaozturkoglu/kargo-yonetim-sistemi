package com.kargo.ortak.istisna;

public class IsKuraliIhlaliException extends KargoSistemiException {

    public IsKuraliIhlaliException(String mesaj) {
        super(mesaj);
    }

    @Override
    public HataKodu hataKodu() {
        return HataKodu.IS_KURALI_IHLALI;
    }
}
