package com.kargo.kisi.model;

import com.kargo.ortak.model.Telefon;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("GONDERICI")
public class Gonderici extends Musteri {

    protected Gonderici() {
    }

    public Gonderici(String ad, String soyad, Telefon telefon, Adres adres, String eposta) {
        super(ad, soyad, telefon, adres, eposta);
    }

    @Override
    public MusteriTuru tur() {
        return MusteriTuru.GONDERICI;
    }
}
