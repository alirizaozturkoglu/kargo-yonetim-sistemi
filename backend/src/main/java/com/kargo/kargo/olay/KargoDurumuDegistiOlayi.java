package com.kargo.kargo.olay;

import com.kargo.kargo.model.KargoDurumu;

import java.time.Instant;

public record KargoDurumuDegistiOlayi(String takipNo, KargoDurumu oncekiDurum, KargoDurumu yeniDurum,
                                      String subeKodu, String islemYapanKullaniciAdi, String aciklama,
                                      Instant zaman) {
}
