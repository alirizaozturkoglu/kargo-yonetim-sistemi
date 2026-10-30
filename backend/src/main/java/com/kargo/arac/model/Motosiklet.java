package com.kargo.arac.model;

import com.kargo.kargo.model.Kargo;
import com.kargo.sube.model.Sube;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.math.BigDecimal;

@Entity
@DiscriminatorValue("MOTOSIKLET")
public class Motosiklet extends Arac {

    private static final BigDecimal KAPASITE_KG = new BigDecimal("30");

    protected Motosiklet() {
    }

    public Motosiklet(String plaka, Sube sube) {
        super(plaka, sube);
    }

    @Override
    public AracTuru tur() {
        return AracTuru.MOTOSIKLET;
    }

    @Override
    public BigDecimal kapasiteKg() {
        return KAPASITE_KG;
    }

    @Override
    public boolean tasiyabilirMi(Kargo kargo) {
        return kargo.motosikletleTasinabilirMi();
    }
}
