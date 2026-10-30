package com.kargo.kargo.servis;

import com.kargo.kargo.model.KargoTuru;
import com.kargo.kargo.repository.DurumSayimi;
import com.kargo.kargo.repository.SubeSayimi;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public interface KargoIstatistikServisi {

    long toplamKargo();

    long olusturulanSayisi(Instant baslangic);

    long devamEdenSayisi();

    long teslimEdilenSayisi();

    long gecikenSayisi(LocalDate bugun);

    List<DurumSayimi> durumaGoreSayilar(Long subeId);

    List<SubeSayimi> cikisSubesineGoreSayilar();

    List<SubeSayimi> teslimEdilenlerVarisSubesineGore();

    List<SubeSayimi> bekleyenlerMevcutSubeyeGore();

    TurCirosu turCirosu(KargoTuru tur, Instant baslangic, Instant bitis, Long subeId);

    record TurCirosu(KargoTuru tur, long adet, BigDecimal toplam) {
    }
}
