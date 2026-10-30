package com.kargo.kisi.dto;

import com.kargo.kisi.model.Adres;
import com.kargo.kisi.model.Musteri;
import com.kargo.kisi.model.MusteriTuru;

import java.time.Instant;

public record MusteriCevabi(
        Long id,
        MusteriTuru tur,
        String turEtiketi,
        String ad,
        String soyad,
        String telefon,
        String eposta,
        AdresCevabi adres,
        Instant olusturulmaZamani
) {

    public static MusteriCevabi olustur(Musteri musteri) {
        return new MusteriCevabi(
                musteri.id(),
                musteri.tur(),
                musteri.tur().etiket(),
                musteri.ad(),
                musteri.soyad(),
                musteri.telefon().numara(),
                musteri.eposta(),
                AdresCevabi.olustur(musteri.adres()),
                musteri.olusturulmaZamani());
    }

    public record AdresCevabi(String il, String ilce, String acikAdres, String postaKodu) {

        public static AdresCevabi olustur(Adres adres) {
            return new AdresCevabi(adres.il(), adres.ilce(), adres.acikAdres(), adres.postaKodu());
        }
    }
}
