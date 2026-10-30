package com.kargo.kisi.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record MusteriIstegi(
        @NotBlank(message = "Ad zorunlu.")
        @Pattern(regexp = "^[\\p{L}][\\p{L} '.-]{1,49}$", message = "Ad 2-50 karakter olmalı ve sadece harf içermeli.")
        String ad,
        @NotBlank(message = "Soyad zorunlu.")
        @Pattern(regexp = "^[\\p{L}][\\p{L} '.-]{1,49}$", message = "Soyad 2-50 karakter olmalı ve sadece harf içermeli.")
        String soyad,
        @NotBlank(message = "Telefon zorunlu.")
        @Size(max = 20, message = "Telefon numarası çok uzun.")
        String telefon,
        @Email(message = "Geçerli bir e-posta adresi girin.")
        @Size(max = 254, message = "E-posta adresi çok uzun.")
        String eposta,
        @NotNull(message = "Adres zorunlu.")
        @Valid
        AdresIstegi adres
) {
}
