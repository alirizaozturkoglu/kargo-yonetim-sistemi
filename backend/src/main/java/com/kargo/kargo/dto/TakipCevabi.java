package com.kargo.kargo.dto;

import com.kargo.kargo.model.HareketKaydi;
import com.kargo.kargo.model.Kargo;
import com.kargo.kargo.model.KargoDurumu;
import com.kargo.kargo.model.KargoTuru;
import com.kargo.sube.model.Sube;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record TakipCevabi(
        String takipNo,
        KargoTuru tur,
        String turEtiketi,
        KargoDurumu durum,
        String durumEtiketi,
        String gondericiMaskeli,
        String aliciMaskeli,
        String aliciKonumu,
        String cikisSubesi,
        String varisSubesi,
        String mevcutSube,
        LocalDate tahminiTeslimTarihi,
        Instant teslimZamani,
        boolean gecikmisMi,
        List<TakipHareketi> hareketler
) {

    public static TakipCevabi olustur(Kargo kargo, LocalDate bugun) {
        return new TakipCevabi(
                kargo.takipNo(),
                kargo.tur(),
                kargo.tur().etiket(),
                kargo.durum(),
                kargo.durum().etiket(),
                kargo.gonderici().maskeliAd(),
                kargo.alici().maskeliAd(),
                kargo.alici().adres().konum(),
                subeAdi(kargo.cikisSubesi()),
                subeAdi(kargo.varisSubesi()),
                subeAdi(kargo.mevcutSube()),
                kargo.tahminiTeslimTarihi(),
                kargo.teslimZamani(),
                kargo.gecikmisMi(bugun),
                kargo.hareketler().stream().map(TakipHareketi::olustur).toList());
    }

    private static String subeAdi(Sube sube) {
        return sube == null ? null : sube.ad() + " (" + sube.il() + ")";
    }

    public record TakipHareketi(Instant zaman, KargoDurumu durum, String durumEtiketi, String sube, String aciklama) {

        public static TakipHareketi olustur(HareketKaydi hareket) {
            return new TakipHareketi(
                    hareket.zaman(),
                    hareket.yeniDurum(),
                    hareket.yeniDurum().etiket(),
                    subeAdi(hareket.sube()),
                    hareket.aciklama());
        }
    }
}
