package com.kargo.kisi.model;

public enum MusteriTuru {
    GONDERICI("Gönderici", Gonderici.class),
    ALICI("Alıcı", Alici.class);

    private final String etiket;
    private final Class<? extends Musteri> sinif;

    MusteriTuru(String etiket, Class<? extends Musteri> sinif) {
        this.etiket = etiket;
        this.sinif = sinif;
    }

    public String etiket() {
        return etiket;
    }

    public Class<? extends Musteri> sinif() {
        return sinif;
    }
}
