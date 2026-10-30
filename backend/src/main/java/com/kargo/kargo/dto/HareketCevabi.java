package com.kargo.kargo.dto;

import com.kargo.kargo.model.HareketKaydi;
import com.kargo.kargo.model.KargoDurumu;
import com.kargo.sube.dto.SubeOzeti;

import java.time.Instant;

public record HareketCevabi(
        Instant zaman,
        KargoDurumu oncekiDurum,
        KargoDurumu yeniDurum,
        String durumEtiketi,
        SubeOzeti sube,
        String islemYapan,
        String aciklama
) {

    public static HareketCevabi olustur(HareketKaydi hareket) {
        return new HareketCevabi(
                hareket.zaman(),
                hareket.oncekiDurum(),
                hareket.yeniDurum(),
                hareket.yeniDurum().etiket(),
                SubeOzeti.olustur(hareket.sube()),
                hareket.islemYapanAdi(),
                hareket.aciklama());
    }
}
