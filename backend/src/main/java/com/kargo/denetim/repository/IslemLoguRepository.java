package com.kargo.denetim.repository;

import com.kargo.denetim.model.IslemLogu;
import com.kargo.denetim.model.IslemTuru;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;

public interface IslemLoguRepository extends JpaRepository<IslemLogu, Long> {

    @Query("""
            select l from IslemLogu l
            where (:tur is null or l.islemTuru = :tur)
              and (:kullaniciAdi is null or l.yapanKullaniciAdi = :kullaniciAdi)
              and (:baslangic is null or l.zaman >= :baslangic)
              and (:bitis is null or l.zaman < :bitis)
            """)
    Page<IslemLogu> filtrele(@Param("tur") IslemTuru tur,
                             @Param("kullaniciAdi") String kullaniciAdi,
                             @Param("baslangic") Instant baslangic,
                             @Param("bitis") Instant bitis,
                             Pageable sayfa);
}
