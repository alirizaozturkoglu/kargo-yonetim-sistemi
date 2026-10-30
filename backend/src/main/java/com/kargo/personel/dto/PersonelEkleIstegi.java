package com.kargo.personel.dto;

import com.kargo.personel.model.Rol;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record PersonelEkleIstegi(
        @NotNull(message = "Rol zorunlu.")
        Rol rol,
        @NotBlank(message = "Ad zorunlu.")
        @Pattern(regexp = PersonelAlanKurallari.AD_SOYAD, message = PersonelAlanKurallari.AD_SOYAD_MESAJI)
        String ad,
        @NotBlank(message = "Soyad zorunlu.")
        @Pattern(regexp = PersonelAlanKurallari.AD_SOYAD, message = PersonelAlanKurallari.AD_SOYAD_MESAJI)
        String soyad,
        @Size(max = 20, message = "Telefon numarası çok uzun.")
        String telefon,
        @NotBlank(message = "Kullanıcı adı zorunlu.")
        @Pattern(regexp = PersonelAlanKurallari.KULLANICI_ADI, message = PersonelAlanKurallari.KULLANICI_ADI_MESAJI)
        String kullaniciAdi,
        @NotBlank(message = "Şifre zorunlu.")
        @Size(max = 72, message = "Şifre çok uzun.")
        String sifre,
        Long subeId
) {

    @Override
    public String toString() {
        return "PersonelEkleIstegi[rol=" + rol + ", kullaniciAdi=" + kullaniciAdi + ", subeId=" + subeId + "]";
    }
}
