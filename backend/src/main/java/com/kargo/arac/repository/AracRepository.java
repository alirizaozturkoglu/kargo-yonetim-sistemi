package com.kargo.arac.repository;

import com.kargo.arac.model.Arac;
import com.kargo.arac.model.AracDurumu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AracRepository extends JpaRepository<Arac, Long> {

    @Query("select count(a) > 0 from Arac a where a.plaka = :plaka")
    boolean plakaVarMi(@Param("plaka") String plaka);

    @Query("""
            select a from Arac a
            where (:subeId is null or a.sube.id = :subeId)
              and (:durum is null or a.durum = :durum)
              and (:sinif is null or type(a) = :sinif)
            order by a.plaka
            """)
    List<Arac> filtrele(@Param("subeId") Long subeId,
                        @Param("durum") AracDurumu durum,
                        @Param("sinif") Class<? extends Arac> sinif);
}
