package com.kargo.arac.model;

import com.kargo.kargo.model.Kargo;
import com.kargo.sube.model.Sube;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.math.BigDecimal;

@Entity
@DiscriminatorValue("KAMYON")
public class Kamyon extends Arac {

    private static final BigDecimal KAPASITE_KG = new BigDecimal("10000");

    protected Kamyon() {
    }

    public Kamyon(String plaka, Sube sube) {
        super(plaka, sube);
    }

    @Override
    public AracTuru tur() {
        return AracTuru.KAMYON;
    }

    @Override
    public BigDecimal kapasiteKg() {
        return KAPASITE_KG;
    }

    @Override
    public boolean tasiyabilirMi(Kargo kargo) {
        return true;
    }
}
