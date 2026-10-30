package com.kargo.kargo.dto;

import com.kargo.kargo.model.Kargo;
import com.kargo.kargo.model.KargoDurumu;
import com.kargo.kargo.model.KargoTuru;
import com.kargo.sube.dto.SubeOzeti;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record KargoOzetCevabi(
        String takipNo,
        KargoTuru tur,
        KargoDurumu durum,
        String durumEtiketi,
        String gondericiAdi,
        String aliciAdi,
        SubeOzeti cikisSubesi,
        SubeOzeti varisSubesi,
        SubeOzeti mevcutSube,
        BigDecimal agirlikKg,
        BigDecimal ucret,
        LocalDate tahminiTeslimTarihi,
        boolean gecikmisMi,
        Instant olusturulmaZamani
) {

    public static KargoOzetCevabi olustur(Kargo kargo, LocalDate bugun) {
        return new KargoOzetCevabi(
                kargo.takipNo(),
                kargo.tur(),
                kargo.durum(),
                kargo.durum().etiket(),
                kargo.gonderici().tamAd(),
                kargo.alici().tamAd(),
                SubeOzeti.olustur(kargo.cikisSubesi()),
                SubeOzeti.olustur(kargo.varisSubesi()),
                SubeOzeti.olustur(kargo.mevcutSube()),
                kargo.agirlikKg(),
                kargo.ucret(),
                kargo.tahminiTeslimTarihi(),
                kargo.gecikmisMi(bugun),
                kargo.olusturulmaZamani());
    }
}
