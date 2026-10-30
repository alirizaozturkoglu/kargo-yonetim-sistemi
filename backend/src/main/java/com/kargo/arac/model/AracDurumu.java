package com.kargo.arac.model;

public enum AracDurumu {
    MUSAIT("Müsait"),
    YOLDA("Yolda"),
    BAKIMDA("Bakımda");

    private final String etiket;

    AracDurumu(String etiket) {
        this.etiket = etiket;
    }

    public String etiket() {
        return etiket;
    }
}
