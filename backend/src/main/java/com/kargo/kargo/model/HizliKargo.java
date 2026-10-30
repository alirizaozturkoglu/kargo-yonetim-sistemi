package com.kargo.kargo.model;

import com.kargo.ortak.istisna.DogrulamaException;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.math.BigDecimal;

@Entity
@DiscriminatorValue("HIZLI")
public class HizliKargo extends Kargo {

    public static final BigDecimal EN_FAZLA_AGIRLIK = new BigDecimal("30");
    private static final int TESLIM_SURESI_GUN = 1;

    protected HizliKargo() {
    }

    public HizliKargo(KargoBilgileri bilgiler) {
        super(bilgiler);
        if (agirlikKg().compareTo(EN_FAZLA_AGIRLIK) > 0) {
            throw new DogrulamaException("Hızlı kargo en fazla 30 kg olabilir.");
        }
        ucretVeTeslimTarihiniBelirle(bilgiler.tarife(), bilgiler.bugun());
    }

    @Override
    public KargoTuru tur() {
        return KargoTuru.HIZLI;
    }

    @Override
    public BigDecimal ucretHesapla(UcretTarifesi tarife) {
        return standartUcret(tarife).multiply(tarife.hizliCarpan()).add(tarife.ekspresUcreti());
    }

    @Override
    public int teslimSuresiGun() {
        return TESLIM_SURESI_GUN;
    }
}
