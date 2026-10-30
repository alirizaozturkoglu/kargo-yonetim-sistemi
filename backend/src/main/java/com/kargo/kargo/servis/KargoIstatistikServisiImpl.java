package com.kargo.kargo.servis;

import com.kargo.kargo.model.KargoDurumu;
import com.kargo.kargo.model.KargoTuru;
import com.kargo.kargo.repository.DurumSayimi;
import com.kargo.kargo.repository.KargoRepository;
import com.kargo.kargo.repository.KargoSpesifikasyonlari;
import com.kargo.kargo.repository.SubeSayimi;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class KargoIstatistikServisiImpl implements KargoIstatistikServisi {

    private final KargoRepository kargoRepository;

    public KargoIstatistikServisiImpl(KargoRepository kargoRepository) {
        this.kargoRepository = kargoRepository;
    }

    @Override
    public long toplamKargo() {
        return kargoRepository.count();
    }

    @Override
    public long olusturulanSayisi(Instant baslangic) {
        return kargoRepository.olusturulanSayisi(baslangic);
    }

    @Override
    public long devamEdenSayisi() {
        return kargoRepository.durumlarDisindakiSayisi(KargoSpesifikasyonlari.sonDurumlar());
    }

    @Override
    public long teslimEdilenSayisi() {
        return kargoRepository.durumdakiSayisi(KargoDurumu.TESLIM_EDILDI);
    }

    @Override
    public long gecikenSayisi(LocalDate bugun) {
        return kargoRepository.gecikenSayisi(KargoSpesifikasyonlari.sonDurumlar(), bugun);
    }

    @Override
    public List<DurumSayimi> durumaGoreSayilar(Long subeId) {
        return kargoRepository.durumaGoreSay(subeId);
    }

    @Override
    public List<SubeSayimi> cikisSubesineGoreSayilar() {
        return kargoRepository.cikisSubesineGoreSay();
    }

    @Override
    public List<SubeSayimi> teslimEdilenlerVarisSubesineGore() {
        return kargoRepository.teslimEdilenleriVarisSubesineGoreSay();
    }

    @Override
    public List<SubeSayimi> bekleyenlerMevcutSubeyeGore() {
        return kargoRepository.bekleyenleriMevcutSubeyeGoreSay(KargoSpesifikasyonlari.sonDurumlar());
    }

    @Override
    public TurCirosu turCirosu(KargoTuru tur, Instant baslangic, Instant bitis, Long subeId) {
        BigDecimal toplam = kargoRepository.ciro(tur.sinif(), baslangic, bitis, subeId);
        long adet = kargoRepository.ciroAdedi(tur.sinif(), baslangic, bitis, subeId);
        return new TurCirosu(tur, adet, toplam.setScale(2, RoundingMode.HALF_UP));
    }
}
