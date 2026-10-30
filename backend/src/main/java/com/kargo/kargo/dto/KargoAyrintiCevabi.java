package com.kargo.kargo.dto;

import com.kargo.kargo.model.Kargo;
import com.kargo.kargo.model.KargoDurumu;
import com.kargo.kargo.model.KargoTuru;
import com.kargo.kargo.model.KirilabilirKargo;
import com.kargo.kisi.dto.MusteriCevabi;
import com.kargo.ortak.model.Boyut;
import com.kargo.sube.dto.SubeOzeti;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record KargoAyrintiCevabi(
        String takipNo,
        KargoTuru tur,
        String turEtiketi,
        KargoDurumu durum,
        String durumEtiketi,
        MusteriCevabi gonderici,
        MusteriCevabi alici,
        SubeOzeti cikisSubesi,
        SubeOzeti varisSubesi,
        SubeOzeti mevcutSube,
        BigDecimal agirlikKg,
        BoyutCevabi boyut,
        BigDecimal faturalanacakAgirlik,
        String icerikAciklamasi,
        BigDecimal beyanDegeri,
        BigDecimal ucret,
        LocalDate tahminiTeslimTarihi,
        Instant teslimZamani,
        boolean gecikmisMi,
        AracOzeti arac,
        Instant olusturulmaZamani,
        List<HareketCevabi> hareketler
) {

    public static KargoAyrintiCevabi olustur(Kargo kargo, LocalDate bugun) {
        return new KargoAyrintiCevabi(
                kargo.takipNo(),
                kargo.tur(),
                kargo.tur().etiket(),
                kargo.durum(),
                kargo.durum().etiket(),
                MusteriCevabi.olustur(kargo.gonderici()),
                MusteriCevabi.olustur(kargo.alici()),
                SubeOzeti.olustur(kargo.cikisSubesi()),
                SubeOzeti.olustur(kargo.varisSubesi()),
                SubeOzeti.olustur(kargo.mevcutSube()),
                kargo.agirlikKg(),
                BoyutCevabi.olustur(kargo.boyut()),
                kargo.faturalanacakAgirlik(),
                kargo.icerikAciklamasi(),
                kargo instanceof KirilabilirKargo kirilabilir ? kirilabilir.beyanDegeri() : null,
                kargo.ucret(),
                kargo.tahminiTeslimTarihi(),
                kargo.teslimZamani(),
                kargo.gecikmisMi(bugun),
                kargo.arac() == null ? null : new AracOzeti(kargo.arac().id(), kargo.arac().plaka()),
                kargo.olusturulmaZamani(),
                kargo.hareketler().stream().map(HareketCevabi::olustur).toList());
    }

    public record BoyutCevabi(int enCm, int boyCm, int yukseklikCm, BigDecimal desi) {

        public static BoyutCevabi olustur(Boyut boyut) {
            return new BoyutCevabi(boyut.enCm(), boyut.boyCm(), boyut.yukseklikCm(), boyut.desi());
        }
    }

    public record AracOzeti(Long id, String plaka) {
    }
}
