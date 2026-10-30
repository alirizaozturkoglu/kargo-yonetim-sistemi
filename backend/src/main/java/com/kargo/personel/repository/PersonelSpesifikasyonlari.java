package com.kargo.personel.repository;

import com.kargo.ortak.model.AramaKalibi;
import com.kargo.personel.model.KargoGorevlisi;
import com.kargo.personel.model.Personel;
import com.kargo.personel.model.Rol;
import com.kargo.personel.model.Yonetici;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class PersonelSpesifikasyonlari {

    private PersonelSpesifikasyonlari() {
    }

    public static Specification<Personel> filtrele(Rol rol, Long subeId, Boolean aktif, String arama) {
        return (kok, sorgu, kriter) -> {
            List<Predicate> kosullar = new ArrayList<>();
            if (rol != null) {
                Class<? extends Personel> tur = rol == Rol.YONETICI ? Yonetici.class : KargoGorevlisi.class;
                kosullar.add(kriter.equal(kok.type(), tur));
            }
            if (subeId != null) {
                kosullar.add(kriter.equal(kok.get("sube").get("id"), subeId));
            }
            if (aktif != null) {
                kosullar.add(kriter.equal(kok.get("aktif"), aktif));
            }
            if (arama != null && !arama.isBlank()) {
                String kalip = AramaKalibi.icerir(arama);
                kosullar.add(kriter.or(
                        kriter.like(kriter.lower(kok.get("ad")), kalip, AramaKalibi.KACIS),
                        kriter.like(kriter.lower(kok.get("soyad")), kalip, AramaKalibi.KACIS),
                        kriter.like(kok.get("kullaniciAdi"), kalip, AramaKalibi.KACIS)));
            }
            return kriter.and(kosullar.toArray(Predicate[]::new));
        };
    }
}
