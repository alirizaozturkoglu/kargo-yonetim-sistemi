package com.kargo.kisi.model;

import com.kargo.ortak.model.Metin;
import com.kargo.ortak.model.TemelEntity;
import com.kargo.ortak.model.Telefon;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.MappedSuperclass;

@MappedSuperclass
public abstract class Kisi extends TemelEntity {

    @Column(name = "ad", nullable = false, length = 50)
    private String ad;

    @Column(name = "soyad", nullable = false, length = 50)
    private String soyad;

    @Embedded
    private Telefon telefon;

    protected Kisi() {
    }

    protected Kisi(String ad, String soyad, Telefon telefon) {
        kisiBilgileriniGuncelle(ad, soyad, telefon);
    }

    protected final void kisiBilgileriniGuncelle(String ad, String soyad, Telefon telefon) {
        this.ad = Metin.zorunlu(ad, "Ad", 2, 50);
        this.soyad = Metin.zorunlu(soyad, "Soyad", 2, 50);
        this.telefon = telefon;
    }

    public abstract String kisiTuru();

    public String tamAd() {
        return ad + " " + soyad;
    }

    public String ad() {
        return ad;
    }

    public String soyad() {
        return soyad;
    }

    public Telefon telefon() {
        return telefon;
    }
}
