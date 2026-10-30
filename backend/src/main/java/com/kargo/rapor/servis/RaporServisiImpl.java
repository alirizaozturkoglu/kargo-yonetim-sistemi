package com.kargo.rapor.servis;

import com.kargo.kargo.model.KargoDurumu;
import com.kargo.kargo.model.KargoTuru;
import com.kargo.kargo.repository.DurumSayimi;
import com.kargo.kargo.repository.SubeSayimi;
import com.kargo.kargo.servis.KargoIstatistikServisi;
import com.kargo.kargo.servis.KargoIstatistikServisi.TurCirosu;
import com.kargo.ortak.istisna.DogrulamaException;
import com.kargo.ortak.zaman.IsGunu;
import com.kargo.rapor.dto.RaporCevaplari.CiroRaporu;
import com.kargo.rapor.dto.RaporCevaplari.DurumSatiri;
import com.kargo.rapor.dto.RaporCevaplari.OzetRaporu;
import com.kargo.rapor.dto.RaporCevaplari.SubeSatiri;
import com.kargo.rapor.dto.RaporCevaplari.TurSatiri;
import com.kargo.sube.dto.SubeCevabi;
import com.kargo.sube.dto.SubeOzeti;
import com.kargo.sube.servis.SubeServisi;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class RaporServisiImpl implements RaporServisi {

    private static final long EN_UZUN_RAPOR_GUNU = 366;

    private final KargoIstatistikServisi istatistikServisi;
    private final SubeServisi subeServisi;
    private final Clock saat;

    public RaporServisiImpl(KargoIstatistikServisi istatistikServisi, SubeServisi subeServisi, Clock saat) {
        this.istatistikServisi = istatistikServisi;
        this.subeServisi = subeServisi;
        this.saat = saat;
    }

    @Override
    public OzetRaporu ozet() {
        LocalDate bugun = IsGunu.bugun(saat);
        LocalDate ayBasi = bugun.withDayOfMonth(1);
        return new OzetRaporu(
                istatistikServisi.toplamKargo(),
                istatistikServisi.olusturulanSayisi(gununBasi(bugun)),
                istatistikServisi.devamEdenSayisi(),
                istatistikServisi.teslimEdilenSayisi(),
                istatistikServisi.gecikenSayisi(bugun),
                ciro(ayBasi, bugun, null).toplam());
    }

    @Override
    public List<DurumSatiri> durumlar(Long subeId) {
        Map<KargoDurumu, Long> sayilar = new EnumMap<>(KargoDurumu.class);
        for (DurumSayimi sayim : istatistikServisi.durumaGoreSayilar(subeId)) {
            sayilar.put(sayim.durum(), sayim.sayi());
        }
        return Arrays.stream(KargoDurumu.values())
                .map(durum -> new DurumSatiri(durum, durum.etiket(), sayilar.getOrDefault(durum, 0L)))
                .toList();
    }

    @Override
    public List<SubeSatiri> subeler() {
        Map<Long, Long> cikan = haritaya(istatistikServisi.cikisSubesineGoreSayilar());
        Map<Long, Long> teslimEdilen = haritaya(istatistikServisi.teslimEdilenlerVarisSubesineGore());
        Map<Long, Long> bekleyen = haritaya(istatistikServisi.bekleyenlerMevcutSubeyeGore());
        return subeServisi.listele().stream()
                .map(sube -> new SubeSatiri(
                        ozet(sube),
                        cikan.getOrDefault(sube.id(), 0L),
                        teslimEdilen.getOrDefault(sube.id(), 0L),
                        bekleyen.getOrDefault(sube.id(), 0L)))
                .toList();
    }

    @Override
    public CiroRaporu ciro(LocalDate baslangic, LocalDate bitis, Long subeId) {
        LocalDate bugun = IsGunu.bugun(saat);
        LocalDate ilkGun = baslangic == null ? bugun.withDayOfMonth(1) : baslangic;
        LocalDate sonGun = bitis == null ? bugun : bitis;
        if (sonGun.isBefore(ilkGun)) {
            throw new DogrulamaException("Bitiş tarihi başlangıç tarihinden önce olamaz.");
        }
        if (ChronoUnit.DAYS.between(ilkGun, sonGun) > EN_UZUN_RAPOR_GUNU) {
            throw new DogrulamaException("Rapor aralığı en fazla bir yıl olabilir.");
        }
        Instant ilk = gununBasi(ilkGun);
        Instant son = gununBasi(sonGun.plusDays(1));
        List<TurSatiri> satirlar = Arrays.stream(KargoTuru.values())
                .map(tur -> istatistikServisi.turCirosu(tur, ilk, son, subeId))
                .map(RaporServisiImpl::turSatiri)
                .toList();
        BigDecimal toplam = satirlar.stream().map(TurSatiri::toplam).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new CiroRaporu(ilkGun, sonGun, toplam, satirlar);
    }

    private static TurSatiri turSatiri(TurCirosu ciro) {
        return new TurSatiri(ciro.tur(), ciro.tur().etiket(), ciro.adet(), ciro.toplam());
    }

    private static Map<Long, Long> haritaya(List<SubeSayimi> sayimlar) {
        return sayimlar.stream().collect(Collectors.toMap(SubeSayimi::subeId, SubeSayimi::sayi));
    }

    private static SubeOzeti ozet(SubeCevabi sube) {
        return new SubeOzeti(sube.id(), sube.kod(), sube.ad());
    }

    private static Instant gununBasi(LocalDate gun) {
        return gun.atStartOfDay(IsGunu.TURKIYE).toInstant();
    }
}
