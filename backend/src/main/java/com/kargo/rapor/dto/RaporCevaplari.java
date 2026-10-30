package com.kargo.rapor.dto;

import com.kargo.kargo.model.KargoDurumu;
import com.kargo.kargo.model.KargoTuru;
import com.kargo.sube.dto.SubeOzeti;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public final class RaporCevaplari {

    private RaporCevaplari() {
    }

    public record OzetRaporu(
            long toplamKargo,
            long bugunOlusturulan,
            long devamEden,
            long teslimEdilen,
            long geciken,
            BigDecimal buAyCiro
    ) {
    }

    public record DurumSatiri(KargoDurumu durum, String etiket, long sayi) {
    }

    public record SubeSatiri(SubeOzeti sube, long cikan, long teslimEdilen, long bekleyen) {
    }

    public record CiroRaporu(LocalDate baslangic, LocalDate bitis, BigDecimal toplam, List<TurSatiri> turlereGore) {
    }

    public record TurSatiri(KargoTuru tur, String etiket, long adet, BigDecimal toplam) {
    }
}
