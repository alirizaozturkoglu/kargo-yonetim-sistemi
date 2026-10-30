package com.kargo.personel.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record GirisIstegi(
        @NotBlank(message = "Kullanıcı adı zorunlu.")
        @Size(max = 30, message = "Kullanıcı adı çok uzun.")
        String kullaniciAdi,
        @NotBlank(message = "Şifre zorunlu.")
        @Size(max = 72, message = "Şifre çok uzun.")
        String sifre
) {

    @Override
    public String toString() {
        return "GirisIstegi[gizli]";
    }
}
