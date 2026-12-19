package com.kargo.sube.model;

import com.kargo.ortak.istisna.DogrulamaException;
import com.kargo.ortak.model.Metin;
import com.kargo.ortak.model.TemelEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.util.Locale;
import java.util.regex.Pattern;

@Entity
@Table(name = "subeler")
public class Sube extends TemelEntity {

    private static final Pattern KOD_BICIMI = Pattern.compile("^[A-Z]{3}\\d{2}$");
    private static final Locale TURKCE = Locale.forLanguageTag("tr");

    @Column(name = "kod", nullable = false, unique = true, updatable = false, length = 5)
    private String kod;

    @Column(name = "ad", nullable = false, length = 100)
    private String ad;

    @Column(name = "il", nullable = false, length = 50)
    private String il;

    @Column(name = "aktif", nullable = false)
    private boolean aktif = true;

    protected Sube() {
    }

    public Sube(String kod, String ad, String il) {
        this.kod = kodDogrula(kod);
        bilgileriGuncelle(ad, il);
    }

    public void bilgileriGuncelle(String ad, String il) {
        this.ad = Metin.zorunlu(ad, "Şube adı", 2, 100);
        this.il = Metin.zorunlu(il, "İl", 2, 50);
    }

    public void aktiflikDegistir(boolean aktif) {
        this.aktif = aktif;
    }

    public boolean ayniIldeMi(Sube diger) {
        return il.toLowerCase(TURKCE).equals(diger.il().toLowerCase(TURKCE));
    }

    public static String kodDogrula(String hamKod) {
        String temizKod = Metin.zorunlu(hamKod, "Şube kodu", 5, 5).toUpperCase(Locale.ROOT);
        if (!KOD_BICIMI.matcher(temizKod).matches()) {
            throw new DogrulamaException("Şube kodu 3 harf ve 2 rakamdan oluşmalı. Örnek: IST01");
        }
        return temizKod;
    }

    public String kod() {
        return kod;
    }

    public String ad() {
        return ad;
    }

    public String il() {
        return il;
    }

    public boolean aktifMi() {
        return aktif;
    }
}
