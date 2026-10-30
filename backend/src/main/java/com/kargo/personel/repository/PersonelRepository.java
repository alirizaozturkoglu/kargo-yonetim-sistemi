package com.kargo.personel.repository;

import com.kargo.personel.model.Personel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PersonelRepository extends JpaRepository<Personel, Long>, JpaSpecificationExecutor<Personel> {

    @Query("select p from Personel p where p.kullaniciAdi = :kullaniciAdi")
    Optional<Personel> kullaniciAdiylaBul(@Param("kullaniciAdi") String kullaniciAdi);

    @Query("select count(p) > 0 from Personel p where p.kullaniciAdi = :kullaniciAdi")
    boolean kullaniciAdiVarMi(@Param("kullaniciAdi") String kullaniciAdi);

    @Query("select count(y) > 0 from Yonetici y")
    boolean yoneticiVarMi();

    @Query("select count(y) from Yonetici y where y.aktif = true")
    long aktifYoneticiSayisi();
}
