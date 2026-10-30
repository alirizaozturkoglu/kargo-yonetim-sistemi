package com.kargo.kargo.olay;

import com.kargo.kargo.model.KargoTuru;

import java.time.Instant;

public record KargoOlusturulduOlayi(String takipNo, KargoTuru tur, String cikisSubeKodu, String varisSubeKodu,
                                    String islemYapanKullaniciAdi, Instant zaman) {
}
