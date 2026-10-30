package com.kargo.kargo.repository;

import com.kargo.kargo.model.Kargo;
import com.kargo.kargo.model.KargoDurumu;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface KargoRepository extends JpaRepository<Kargo, Long>, JpaSpecificationExecutor<Kargo> {

    @EntityGraph(attributePaths = {"gonderici", "alici", "cikisSubesi", "varisSubesi", "mevcutSube", "arac"})
    @Query("select k from Kargo k where k.takipNo = :takipNo")
    Optional<Kargo> takipNoIleBul(@Param("takipNo") String takipNo);

    @Query("select count(k) > 0 from Kargo k where k.takipNo = :takipNo")
    boolean takipNoVarMi(@Param("takipNo") String takipNo);

    @Query("select count(k) from Kargo k where k.olusturulmaZamani >= :baslangic")
    long olusturulanSayisi(@Param("baslangic") Instant baslangic);

    @Query("select count(k) from Kargo k where k.durum = :durum")
    long durumdakiSayisi(@Param("durum") KargoDurumu durum);

    @Query("select count(k) from Kargo k where k.durum not in :durumlar")
    long durumlarDisindakiSayisi(@Param("durumlar") Collection<KargoDurumu> durumlar);

    @Query("select count(k) from Kargo k where k.durum not in :sonDurumlar and k.tahminiTeslimTarihi < :bugun")
    long gecikenSayisi(@Param("sonDurumlar") Collection<KargoDurumu> sonDurumlar, @Param("bugun") LocalDate bugun);

    @Query("""
            select new com.kargo.kargo.repository.DurumSayimi(k.durum, count(k))
            from Kargo k
            where (:subeId is null or k.mevcutSube.id = :subeId)
            group by k.durum
            """)
    List<DurumSayimi> durumaGoreSay(@Param("subeId") Long subeId);

    @Query("select new com.kargo.kargo.repository.SubeSayimi(k.cikisSubesi.id, count(k)) from Kargo k group by k.cikisSubesi.id")
    List<SubeSayimi> cikisSubesineGoreSay();

    @Query("""
            select new com.kargo.kargo.repository.SubeSayimi(k.varisSubesi.id, count(k))
            from Kargo k where k.durum = com.kargo.kargo.model.KargoDurumu.TESLIM_EDILDI
            group by k.varisSubesi.id
            """)
    List<SubeSayimi> teslimEdilenleriVarisSubesineGoreSay();

    @Query("""
            select new com.kargo.kargo.repository.SubeSayimi(k.mevcutSube.id, count(k))
            from Kargo k where k.durum not in :sonDurumlar
            group by k.mevcutSube.id
            """)
    List<SubeSayimi> bekleyenleriMevcutSubeyeGoreSay(@Param("sonDurumlar") Collection<KargoDurumu> sonDurumlar);

    @Query("""
            select coalesce(sum(k.ucret), 0) from Kargo k
            where type(k) = :sinif
              and k.durum <> com.kargo.kargo.model.KargoDurumu.IPTAL
              and k.olusturulmaZamani >= :baslangic and k.olusturulmaZamani < :bitis
              and (:subeId is null or k.cikisSubesi.id = :subeId)
            """)
    BigDecimal ciro(@Param("sinif") Class<? extends Kargo> sinif,
                    @Param("baslangic") Instant baslangic,
                    @Param("bitis") Instant bitis,
                    @Param("subeId") Long subeId);

    @Query("""
            select count(k) from Kargo k
            where type(k) = :sinif
              and k.durum <> com.kargo.kargo.model.KargoDurumu.IPTAL
              and k.olusturulmaZamani >= :baslangic and k.olusturulmaZamani < :bitis
              and (:subeId is null or k.cikisSubesi.id = :subeId)
            """)
    long ciroAdedi(@Param("sinif") Class<? extends Kargo> sinif,
                   @Param("baslangic") Instant baslangic,
                   @Param("bitis") Instant bitis,
                   @Param("subeId") Long subeId);
}
