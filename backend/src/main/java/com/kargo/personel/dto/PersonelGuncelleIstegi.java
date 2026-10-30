package com.kargo.personel.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record PersonelGuncelleIstegi(
        @NotBlank(message = "Ad zorunlu.")
        @Pattern(regexp = PersonelAlanKurallari.AD_SOYAD, message = PersonelAlanKurallari.AD_SOYAD_MESAJI)
        String ad,
        @NotBlank(message = "Soyad zorunlu.")
        @Pattern(regexp = PersonelAlanKurallari.AD_SOYAD, message = PersonelAlanKurallari.AD_SOYAD_MESAJI)
        String soyad,
        @Size(max = 20, message = "Telefon numarası çok uzun.")
        String telefon,
        Long subeId
) {
}
