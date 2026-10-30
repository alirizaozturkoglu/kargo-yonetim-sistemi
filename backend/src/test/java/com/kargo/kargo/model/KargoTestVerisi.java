package com.kargo.kargo.model;

import com.kargo.kisi.model.Adres;
import com.kargo.kisi.model.Alici;
import com.kargo.kisi.model.Gonderici;
import com.kargo.ortak.model.Boyut;
import com.kargo.ortak.model.Telefon;
import com.kargo.personel.model.KargoGorevlisi;
import com.kargo.sube.model.Sube;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public final class KargoTestVerisi {

    public static final Instant ZAMAN = Instant.parse("2026-10-30T09:00:00Z");
    public static final LocalDate CUMA = LocalDate.of(2026, 10, 30);
    public static final UcretTarifesi TARIFE = new UcretTarifesi(
            new BigDecimal("50.00"), new BigDecimal("10.00"), new BigDecimal("30.00"),
            new BigDecimal("1.5"), new BigDecimal("0.02"));

    public final Sube istanbul = new Sube("IST01", "Kadıköy", "İstanbul");
    public final Sube ankara = new Sube("ANK01", "Çankaya", "Ankara");
    public final KargoGorevlisi istanbulGorevlisi =
            new KargoGorevlisi("Ayşe", "Yılmaz", null, "ayse.yilmaz", "hash", istanbul);
    public final KargoGorevlisi ankaraGorevlisi =
            new KargoGorevlisi("Mehmet", "Kaya", null, "mehmet.kaya", "hash", ankara);
    public final Gonderici gonderici = new Gonderici("Ali", "Demir", Telefon.olustur("05321112233"),
            new Adres("İstanbul", "Kadıköy", "Moda Caddesi No 1", null), null);
    public final Alici alici = new Alici("Zeynep", "Şahin", Telefon.olustur("05324445566"),
            new Adres("Ankara", "Çankaya", "Atatürk Bulvarı No 2", "06100"), null);

    public KargoBilgileri bilgiler(String agirlik, Boyut boyut, Sube varis) {
        return new KargoBilgileri("KRG23456789AB", gonderici, alici, istanbul, varis, new BigDecimal(agirlik),
                boyut, "Kitap", istanbulGorevlisi, ZAMAN, CUMA, TARIFE);
    }

    public StandartKargo standart(String agirlik) {
        return new StandartKargo(bilgiler(agirlik, new Boyut(10, 10, 10), ankara));
    }
}
