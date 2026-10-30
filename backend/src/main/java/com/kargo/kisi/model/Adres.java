package com.kargo.kisi.model;

import com.kargo.ortak.istisna.DogrulamaException;
import com.kargo.ortak.model.Metin;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.regex.Pattern;

@Embeddable
public class Adres {

    private static final Pattern POSTA_KODU = Pattern.compile("^\\d{5}$");

    @Column(name = "il", nullable = false, length = 50)
    private String il;

    @Column(name = "ilce", nullable = false, length = 50)
    private String ilce;

    @Column(name = "acik_adres", nullable = false, length = 250)
    private String acikAdres;

    @Column(name = "posta_kodu", length = 5)
    private String postaKodu;

    protected Adres() {
    }

    public Adres(String il, String ilce, String acikAdres, String postaKodu) {
        this.il = Metin.zorunlu(il, "İl", 2, 50);
        this.ilce = Metin.zorunlu(ilce, "İlçe", 2, 50);
        this.acikAdres = Metin.zorunlu(acikAdres, "Açık adres", 10, 250);
        this.postaKodu = postaKoduDogrula(postaKodu);
    }

    public String konum() {
        return ilce + " / " + il;
    }

    private static String postaKoduDogrula(String postaKodu) {
        if (postaKodu == null || postaKodu.isBlank()) {
            return null;
        }
        String temiz = postaKodu.strip();
        if (!POSTA_KODU.matcher(temiz).matches()) {
            throw new DogrulamaException("Posta kodu 5 haneli olmalı.");
        }
        return temiz;
    }

    public String il() {
        return il;
    }

    public String ilce() {
        return ilce;
    }

    public String acikAdres() {
        return acikAdres;
    }

    public String postaKodu() {
        return postaKodu;
    }
}
