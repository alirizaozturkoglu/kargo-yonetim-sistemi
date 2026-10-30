package com.kargo.personel.model;

public enum Rol {
    GOREVLI("Kargo Görevlisi"),
    YONETICI("Yönetici");

    private final String etiket;

    Rol(String etiket) {
        this.etiket = etiket;
    }

    public String etiket() {
        return etiket;
    }
}
