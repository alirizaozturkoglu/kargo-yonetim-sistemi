package com.kargo.kargo.repository;

import com.kargo.kargo.model.Kargo;
import com.kargo.kargo.model.KargoDurumu;
import com.kargo.kargo.model.KargoTuru;
import com.kargo.ortak.model.AramaKalibi;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class KargoSpesifikasyonlari {

    private KargoSpesifikasyonlari() {
    }

    public static Specification<Kargo> filtrele(KargoFiltresi filtre, LocalDate bugun) {
        return (kok, sorgu, kriter) -> {
            List<Predicate> kosullar = new ArrayList<>();
            if (filtre.erisimSubeId() != null) {
                kosullar.add(kriter.or(
                        kriter.equal(kok.get("mevcutSube").get("id"), filtre.erisimSubeId()),
                        kriter.equal(kok.get("cikisSubesi").get("id"), filtre.erisimSubeId()),
                        kriter.equal(kok.get("varisSubesi").get("id"), filtre.erisimSubeId())));
            }
            if (filtre.durum() != null) {
                kosullar.add(kriter.equal(kok.get("durum"), filtre.durum()));
            }
            if (filtre.tur() != null) {
                kosullar.add(kriter.equal(kok.type(), filtre.tur().sinif()));
            }
            if (filtre.subeId() != null) {
                kosullar.add(kriter.equal(kok.get("mevcutSube").get("id"), filtre.subeId()));
            }
            if (filtre.musteriId() != null) {
                kosullar.add(kriter.or(
                        kriter.equal(kok.get("gonderici").get("id"), filtre.musteriId()),
                        kriter.equal(kok.get("alici").get("id"), filtre.musteriId())));
            }
            if (filtre.baslangic() != null) {
                kosullar.add(kriter.greaterThanOrEqualTo(kok.get("olusturulmaZamani"), filtre.baslangic()));
            }
            if (filtre.bitis() != null) {
                kosullar.add(kriter.lessThan(kok.get("olusturulmaZamani"), filtre.bitis()));
            }
            if (filtre.takipNoOneki() != null && !filtre.takipNoOneki().isBlank()) {
                kosullar.add(kriter.like(kok.get("takipNo"),
                        AramaKalibi.ileBaslar(filtre.takipNoOneki().toUpperCase(Locale.ROOT)), AramaKalibi.KACIS));
            }
            if (filtre.sadeceGecikmis()) {
                kosullar.add(kriter.not(kok.get("durum").in(sonDurumlar())));
                kosullar.add(kriter.lessThan(kok.get("tahminiTeslimTarihi"), bugun));
            }
            return kriter.and(kosullar.toArray(Predicate[]::new));
        };
    }

    public static Set<KargoDurumu> sonDurumlar() {
        Set<KargoDurumu> sonlar = EnumSet.noneOf(KargoDurumu.class);
        for (KargoDurumu durum : KargoDurumu.values()) {
            if (durum.sonDurumMu()) {
                sonlar.add(durum);
            }
        }
        return sonlar;
    }

    public record KargoFiltresi(
            Long erisimSubeId,
            KargoDurumu durum,
            KargoTuru tur,
            Long subeId,
            Long musteriId,
            Instant baslangic,
            Instant bitis,
            String takipNoOneki,
            boolean sadeceGecikmis
    ) {

        public KargoFiltresi erisimSubesiyle(Long subeId) {
            return new KargoFiltresi(subeId, durum, tur, this.subeId, musteriId, baslangic, bitis, takipNoOneki, sadeceGecikmis);
        }
    }
}
