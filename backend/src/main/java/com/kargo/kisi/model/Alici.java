package com.kargo.kisi.model;

import com.kargo.ortak.model.Telefon;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("ALICI")
public class Alici extends Musteri {

    protected Alici() {
    }

    public Alici(String ad, String soyad, Telefon telefon, Adres adres, String eposta) {
        super(ad, soyad, telefon, adres, eposta);
    }

    @Override
    public MusteriTuru tur() {
        return MusteriTuru.ALICI;
    }
}
