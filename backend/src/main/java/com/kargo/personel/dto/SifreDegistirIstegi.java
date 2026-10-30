package com.kargo.personel.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SifreDegistirIstegi(
        @NotBlank(message = "Mevcut şifre zorunlu.")
        @Size(max = 72, message = "Şifre çok uzun.")
        String mevcutSifre,
        @NotBlank(message = "Yeni şifre zorunlu.")
        @Size(max = 72, message = "Şifre çok uzun.")
        String yeniSifre
) {

    @Override
    public String toString() {
        return "SifreDegistirIstegi[gizli]";
    }
}
