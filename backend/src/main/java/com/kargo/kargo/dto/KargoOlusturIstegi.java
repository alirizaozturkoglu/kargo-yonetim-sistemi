package com.kargo.kargo.dto;

import com.kargo.kargo.model.KargoTuru;
import com.kargo.kisi.dto.MusteriIstegi;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record KargoOlusturIstegi(
        @NotNull(message = "Kargo türü zorunlu.")
        KargoTuru tur,
        Long gondericiId,
        @Valid
        MusteriIstegi yeniGonderici,
        Long aliciId,
        @Valid
        MusteriIstegi yeniAlici,
        @NotNull(message = "Varış şubesi zorunlu.")
        Long varisSubeId,
        Long cikisSubeId,
        @NotNull(message = "Ağırlık zorunlu.")
        @DecimalMin(value = "0.01", message = "Ağırlık en az 0,01 kg olmalı.")
        @DecimalMax(value = "1000", message = "Ağırlık en fazla 1000 kg olabilir.")
        @Digits(integer = 4, fraction = 2, message = "Ağırlık en fazla 2 ondalık basamak içerebilir.")
        BigDecimal agirlikKg,
        @NotNull(message = "Boyut zorunlu.")
        @Valid
        BoyutIstegi boyut,
        @Size(max = 250, message = "İçerik açıklaması en fazla 250 karakter olabilir.")
        String icerikAciklamasi,
        @DecimalMin(value = "0.01", message = "Beyan değeri 0'dan büyük olmalı.")
        @DecimalMax(value = "1000000", message = "Beyan değeri en fazla 1.000.000 TL olabilir.")
        @Digits(integer = 7, fraction = 2, message = "Beyan değeri en fazla 2 ondalık basamak içerebilir.")
        BigDecimal beyanDegeri
) {
}
