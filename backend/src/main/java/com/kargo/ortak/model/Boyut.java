package com.kargo.ortak.model;

import com.kargo.ortak.istisna.DogrulamaException;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Embeddable
public class Boyut {

    public static final int EN_KUCUK_CM = 1;
    public static final int EN_BUYUK_CM = 300;
    private static final BigDecimal DESI_BOLENI = BigDecimal.valueOf(3000);

    @Column(name = "en_cm", nullable = false)
    private int enCm;

    @Column(name = "boy_cm", nullable = false)
    private int boyCm;

    @Column(name = "yukseklik_cm", nullable = false)
    private int yukseklikCm;

    protected Boyut() {
    }

    public Boyut(int enCm, int boyCm, int yukseklikCm) {
        this.enCm = olcuDogrula(enCm, "En");
        this.boyCm = olcuDogrula(boyCm, "Boy");
        this.yukseklikCm = olcuDogrula(yukseklikCm, "Yükseklik");
    }

    public BigDecimal desi() {
        return BigDecimal.valueOf((long) enCm * boyCm * yukseklikCm)
                .divide(DESI_BOLENI, 2, RoundingMode.HALF_UP);
    }

    private static int olcuDogrula(int olcu, String alanAdi) {
        if (olcu < EN_KUCUK_CM || olcu > EN_BUYUK_CM) {
            throw new DogrulamaException(alanAdi + " " + EN_KUCUK_CM + " ile " + EN_BUYUK_CM + " cm arasında olmalı.");
        }
        return olcu;
    }

    public int enCm() {
        return enCm;
    }

    public int boyCm() {
        return boyCm;
    }

    public int yukseklikCm() {
        return yukseklikCm;
    }
}
