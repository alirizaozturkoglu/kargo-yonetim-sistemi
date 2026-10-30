package com.kargo.kargo.model;

import com.kargo.kisi.model.Alici;
import com.kargo.kisi.model.Gonderici;
import com.kargo.ortak.model.Boyut;
import com.kargo.personel.model.Personel;
import com.kargo.sube.model.Sube;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record KargoBilgileri(
        String takipNo,
        Gonderici gonderici,
        Alici alici,
        Sube cikisSubesi,
        Sube varisSubesi,
        BigDecimal agirlikKg,
        Boyut boyut,
        String icerikAciklamasi,
        Personel olusturan,
        Instant zaman,
        LocalDate bugun,
        UcretTarifesi tarife
) {
}
