package com.kargo.rapor.servis;

import com.kargo.rapor.dto.RaporCevaplari.CiroRaporu;
import com.kargo.rapor.dto.RaporCevaplari.DurumSatiri;
import com.kargo.rapor.dto.RaporCevaplari.OzetRaporu;
import com.kargo.rapor.dto.RaporCevaplari.SubeSatiri;

import java.time.LocalDate;
import java.util.List;

public interface RaporServisi {

    OzetRaporu ozet();

    List<DurumSatiri> durumlar(Long subeId);

    List<SubeSatiri> subeler();

    CiroRaporu ciro(LocalDate baslangic, LocalDate bitis, Long subeId);
}
