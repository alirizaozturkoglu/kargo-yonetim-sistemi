package com.kargo.ortak.model;

import com.kargo.ortak.istisna.DogrulamaException;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;
import java.util.regex.Pattern;

@Embeddable
public class Telefon {

    private static final Pattern GECERLI_NUMARA = Pattern.compile("^0[2-5]\\d{9}$");
    private static final Pattern AYIRICI_KARAKTERLER = Pattern.compile("[\\s\\-()]");

    @Column(name = "telefon", length = 11)
    private String numara;

    protected Telefon() {
    }

    private Telefon(String numara) {
        this.numara = numara;
    }

    public static Telefon olustur(String hamNumara) {
        if (hamNumara == null || hamNumara.isBlank()) {
            throw new DogrulamaException("Telefon numarası boş olamaz.");
        }
        String numara = AYIRICI_KARAKTERLER.matcher(hamNumara).replaceAll("");
        if (numara.startsWith("+90")) {
            numara = "0" + numara.substring(3);
        } else if (numara.startsWith("90") && numara.length() == 12) {
            numara = "0" + numara.substring(2);
        } else if (numara.length() == 10) {
            numara = "0" + numara;
        }
        if (!GECERLI_NUMARA.matcher(numara).matches()) {
            throw new DogrulamaException("Geçerli bir telefon numarası girin.");
        }
        return new Telefon(numara);
    }

    public String numara() {
        return numara;
    }

    public String maskeli() {
        return numara.substring(0, 4) + "***" + numara.substring(7);
    }

    @Override
    public boolean equals(Object diger) {
        if (this == diger) {
            return true;
        }
        if (!(diger instanceof Telefon digerTelefon)) {
            return false;
        }
        return Objects.equals(numara, digerTelefon.numara);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(numara);
    }

    @Override
    public String toString() {
        return maskeli();
    }
}
