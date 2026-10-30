package com.kargo.sube.repository;

import com.kargo.sube.model.Sube;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SubeRepository extends JpaRepository<Sube, Long> {

    @Query("select count(s) > 0 from Sube s where s.kod = :kod")
    boolean kodVarMi(@Param("kod") String kod);

    @Query("select s from Sube s order by s.kod")
    List<Sube> kodaGoreSiraliListe();
}
