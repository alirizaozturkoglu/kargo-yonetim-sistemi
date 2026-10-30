package com.kargo.personel.model;

import com.kargo.ortak.istisna.DogrulamaException;
import com.kargo.ortak.model.Telefon;
import com.kargo.sube.model.Sube;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.util.EnumSet;
import java.util.Set;

@Entity
@DiscriminatorValue("GOREVLI")
public class KargoGorevlisi extends Personel {

    private static final Set<Yetki> YETKILER = EnumSet.of(
            Yetki.MUSTERI_YONET,
            Yetki.KARGO_OLUSTUR,
            Yetki.KARGO_DURUM_GUNCELLE,
            Yetki.KARGO_IPTAL,
            Yetki.ARAC_YUKLE);

    protected KargoGorevlisi() {
    }

    public KargoGorevlisi(String ad, String soyad, Telefon telefon, String kullaniciAdi, String sifreOzeti, Sube sube) {
        super(ad, soyad, telefon, kullaniciAdi, sifreOzeti, sube);
    }

    @Override
    public Rol rol() {
        return Rol.GOREVLI;
    }

    @Override
    public Set<Yetki> yetkiler() {
        return Set.copyOf(YETKILER);
    }

    @Override
    public boolean tumSubelereErisebilir() {
        return false;
    }

    @Override
    protected Sube subeDogrula(Sube sube) {
        if (sube == null) {
            throw new DogrulamaException("Kargo görevlisinin bir şubesi olmalı.");
        }
        return sube;
    }
}
