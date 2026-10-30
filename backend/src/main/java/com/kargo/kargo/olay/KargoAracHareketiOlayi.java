package com.kargo.kargo.olay;

import java.time.Instant;

public record KargoAracHareketiOlayi(String takipNo, String plaka, boolean yuklendi, String islemYapanKullaniciAdi,
                                     Instant zaman) {
}
