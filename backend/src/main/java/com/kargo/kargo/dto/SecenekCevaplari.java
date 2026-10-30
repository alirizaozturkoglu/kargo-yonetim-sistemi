package com.kargo.kargo.dto;

import com.kargo.kargo.model.KargoDurumu;
import com.kargo.kargo.model.KargoTuru;

public final class SecenekCevaplari {

    private SecenekCevaplari() {
    }

    public record DurumSecenegi(KargoDurumu durum, String etiket, boolean aciklamaZorunlu, boolean sonDurum) {

        public static DurumSecenegi olustur(KargoDurumu durum) {
            return new DurumSecenegi(durum, durum.etiket(), durum.aciklamaZorunluMu(), durum.sonDurumMu());
        }
    }

    public record TurSecenegi(KargoTuru tur, String etiket, String aciklama) {

        public static TurSecenegi olustur(KargoTuru tur) {
            return new TurSecenegi(tur, tur.etiket(), tur.aciklama());
        }
    }
}
