package com.kargo.kisi.model;

import com.kargo.ortak.istisna.DogrulamaException;
import com.kargo.ortak.model.Telefon;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.util.Locale;
import java.util.regex.Pattern;

@Entity
@Table(name = "musteriler",
        uniqueConstraints = @UniqueConstraint(name = "uk_musteri_tur_telefon", columnNames = {"musteri_tipi", "telefon"}),
        indexes = @Index(name = "ix_musteriler_soyad", columnList = "soyad"))
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "musteri_tipi", length = 20)
public abstract class Musteri extends Kisi {

    private static final Pattern EPOSTA = Pattern.compile("^[A-Za-z0-9._%+-]{1,64}@[A-Za-z0-9.-]{1,180}\\.[A-Za-z]{2,24}$");

    @Embedded
    private Adres adres;

    @Column(name = "eposta", length = 254)
    private String eposta;

    protected Musteri() {
    }

    protected Musteri(String ad, String soyad, Telefon telefon, Adres adres, String eposta) {
        bilgileriGuncelle(ad, soyad, telefon, adres, eposta);
    }

    public abstract MusteriTuru tur();

    @Override
    public String kisiTuru() {
        return tur().etiket();
    }

    public final void bilgileriGuncelle(String ad, String soyad, Telefon telefon, Adres adres, String eposta) {
        if (telefon == null) {
            throw new DogrulamaException("Müşterinin telefon numarası zorunlu.");
        }
        if (adres == null) {
            throw new DogrulamaException("Müşterinin adresi zorunlu.");
        }
        kisiBilgileriniGuncelle(ad, soyad, telefon);
        this.adres = adres;
        this.eposta = epostaDogrula(eposta);
    }

    public String maskeliAd() {
        return ad() + " " + soyad().charAt(0) + ".";
    }

    private static String epostaDogrula(String eposta) {
        if (eposta == null || eposta.isBlank()) {
            return null;
        }
        String temiz = eposta.strip().toLowerCase(Locale.ROOT);
        if (!EPOSTA.matcher(temiz).matches()) {
            throw new DogrulamaException("Geçerli bir e-posta adresi girin.");
        }
        return temiz;
    }

    public Adres adres() {
        return adres;
    }

    public String eposta() {
        return eposta;
    }
}
