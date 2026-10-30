package com.kargo.arac.model;

public enum AracTuru {
    MOTOSIKLET("Motosiklet"),
    KAMYONET("Kamyonet"),
    KAMYON("Kamyon");

    private final String etiket;

    AracTuru(String etiket) {
        this.etiket = etiket;
    }

    public String etiket() {
        return etiket;
    }
}
