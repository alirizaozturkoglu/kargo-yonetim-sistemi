package com.kargo.kisi.repository;

import com.kargo.kisi.model.Musteri;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MusteriRepository extends JpaRepository<Musteri, Long>, JpaSpecificationExecutor<Musteri> {

    @Query("select count(m) > 0 from Musteri m where type(m) = :sinif and m.telefon.numara = :numara and m.id <> :haricId")
    boolean ayniTelefonluBaskaMusteriVarMi(@Param("sinif") Class<? extends Musteri> sinif,
                                           @Param("numara") String numara,
                                           @Param("haricId") Long haricId);
}
