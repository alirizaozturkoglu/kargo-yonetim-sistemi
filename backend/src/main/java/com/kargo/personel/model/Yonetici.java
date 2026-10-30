package com.kargo.personel.model;

import com.kargo.ortak.model.Telefon;
import com.kargo.sube.model.Sube;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.util.EnumSet;
import java.util.Set;

@Entity
@DiscriminatorValue("YONETICI")
public class Yonetici extends Personel {

    protected Yonetici() {
    }

    public Yonetici(String ad, String soyad, Telefon telefon, String kullaniciAdi, String sifreOzeti, Sube sube) {
        super(ad, soyad, telefon, kullaniciAdi, sifreOzeti, sube);
    }

    @Override
    public Rol rol() {
        return Rol.YONETICI;
    }

    @Override
    public Set<Yetki> yetkiler() {
        return Set.copyOf(EnumSet.allOf(Yetki.class));
    }

    @Override
    public boolean tumSubelereErisebilir() {
        return true;
    }

    @Override
    protected Sube subeDogrula(Sube sube) {
        return sube;
    }
}
