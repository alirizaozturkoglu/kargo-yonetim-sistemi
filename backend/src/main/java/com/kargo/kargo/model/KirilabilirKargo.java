package com.kargo.kargo.model;

import com.kargo.ortak.istisna.DogrulamaException;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Entity
@DiscriminatorValue("KIRILABILIR")
public class KirilabilirKargo extends Kargo {

    public static final BigDecimal EN_FAZLA_BEYAN_DEGERI = new BigDecimal("1000000");
    private static final int TESLIM_SURESI_GUN = 3;

    @Column(name = "beyan_degeri", precision = 12, scale = 2, updatable = false)
    private BigDecimal beyanDegeri;

    protected KirilabilirKargo() {
    }

    public KirilabilirKargo(KargoBilgileri bilgiler, BigDecimal beyanDegeri) {
        super(bilgiler);
        if (beyanDegeri == null || beyanDegeri.signum() <= 0 || beyanDegeri.compareTo(EN_FAZLA_BEYAN_DEGERI) > 0) {
            throw new DogrulamaException("Kırılabilir kargoda beyan değeri 0 ile 1.000.000 TL arasında olmalı.");
        }
        this.beyanDegeri = beyanDegeri.setScale(2, RoundingMode.HALF_UP);
        ucretVeTeslimTarihiniBelirle(bilgiler.tarife(), bilgiler.bugun());
    }

    @Override
    public KargoTuru tur() {
        return KargoTuru.KIRILABILIR;
    }

    @Override
    public BigDecimal ucretHesapla(UcretTarifesi tarife) {
        return standartUcret(tarife).add(beyanDegeri.multiply(tarife.sigortaOrani()));
    }

    @Override
    public int teslimSuresiGun() {
        return TESLIM_SURESI_GUN;
    }

    @Override
    public boolean motosikletleTasinabilirMi() {
        return false;
    }

    public BigDecimal beyanDegeri() {
        return beyanDegeri;
    }
}
