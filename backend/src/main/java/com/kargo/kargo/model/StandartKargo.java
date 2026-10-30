package com.kargo.kargo.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.math.BigDecimal;

@Entity
@DiscriminatorValue("STANDART")
public class StandartKargo extends Kargo {

    private static final int TESLIM_SURESI_GUN = 3;

    protected StandartKargo() {
    }

    public StandartKargo(KargoBilgileri bilgiler) {
        super(bilgiler);
        ucretVeTeslimTarihiniBelirle(bilgiler.tarife(), bilgiler.bugun());
    }

    @Override
    public KargoTuru tur() {
        return KargoTuru.STANDART;
    }

    @Override
    public BigDecimal ucretHesapla(UcretTarifesi tarife) {
        return standartUcret(tarife);
    }

    @Override
    public int teslimSuresiGun() {
        return TESLIM_SURESI_GUN;
    }
}
