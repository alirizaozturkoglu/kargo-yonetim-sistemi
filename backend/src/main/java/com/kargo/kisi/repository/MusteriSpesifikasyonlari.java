package com.kargo.kisi.repository;

import com.kargo.kisi.model.Musteri;
import com.kargo.kisi.model.MusteriTuru;
import com.kargo.ortak.model.AramaKalibi;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class MusteriSpesifikasyonlari {

    private MusteriSpesifikasyonlari() {
    }

    public static Specification<Musteri> filtrele(MusteriTuru tur, String telefon, String arama) {
        return (kok, sorgu, kriter) -> {
            List<Predicate> kosullar = new ArrayList<>();
            if (tur != null) {
                kosullar.add(kriter.equal(kok.type(), tur.sinif()));
            }
            if (telefon != null) {
                kosullar.add(kriter.equal(kok.get("telefon").get("numara"), telefon));
            }
            if (arama != null && !arama.isBlank()) {
                String kalip = AramaKalibi.icerir(arama);
                kosullar.add(kriter.or(
                        kriter.like(kriter.lower(kok.get("ad")), kalip, AramaKalibi.KACIS),
                        kriter.like(kriter.lower(kok.get("soyad")), kalip, AramaKalibi.KACIS)));
            }
            return kriter.and(kosullar.toArray(Predicate[]::new));
        };
    }
}
