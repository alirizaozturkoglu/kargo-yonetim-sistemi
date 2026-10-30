package com.kargo.arac.dto;

import com.kargo.arac.model.Arac;
import com.kargo.arac.model.AracDurumu;
import com.kargo.arac.model.AracTuru;
import com.kargo.kargo.model.Kargo;
import com.kargo.kargo.model.KargoDurumu;
import com.kargo.personel.model.KargoGorevlisi;
import com.kargo.sube.dto.SubeOzeti;

import java.math.BigDecimal;
import java.util.List;

public record AracCevabi(
        Long id,
        AracTuru tur,
        String turEtiketi,
        String plaka,
        SubeOzeti sube,
        AracDurumu durum,
        String durumEtiketi,
        GorevliOzeti atananGorevli,
        BigDecimal kapasiteKg,
        BigDecimal mevcutYukKg,
        BigDecimal kalanKapasiteKg,
        int dolulukYuzdesi,
        List<YukOzeti> yuk
) {

    public static AracCevabi olustur(Arac arac) {
        return new AracCevabi(
                arac.id(),
                arac.tur(),
                arac.tur().etiket(),
                arac.plaka(),
                SubeOzeti.olustur(arac.sube()),
                arac.durum(),
                arac.durum().etiket(),
                GorevliOzeti.olustur(arac.atananGorevli()),
                arac.kapasiteKg(),
                arac.mevcutYukKg(),
                arac.kalanKapasiteKg(),
                arac.dolulukYuzdesi(),
                arac.yuk().stream().map(YukOzeti::olustur).toList());
    }

    public record GorevliOzeti(Long id, String adSoyad) {

        static GorevliOzeti olustur(KargoGorevlisi gorevli) {
            return gorevli == null ? null : new GorevliOzeti(gorevli.id(), gorevli.tamAd());
        }
    }

    public record YukOzeti(String takipNo, BigDecimal agirlikKg, KargoDurumu durum) {

        static YukOzeti olustur(Kargo kargo) {
            return new YukOzeti(kargo.takipNo(), kargo.agirlikKg(), kargo.durum());
        }
    }
}
