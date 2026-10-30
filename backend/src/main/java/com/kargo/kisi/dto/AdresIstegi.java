package com.kargo.kisi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AdresIstegi(
        @NotBlank(message = "İl zorunlu.")
        @Size(min = 2, max = 50, message = "İl 2 ile 50 karakter arasında olmalı.")
        String il,
        @NotBlank(message = "İlçe zorunlu.")
        @Size(min = 2, max = 50, message = "İlçe 2 ile 50 karakter arasında olmalı.")
        String ilce,
        @NotBlank(message = "Açık adres zorunlu.")
        @Size(min = 10, max = 250, message = "Açık adres 10 ile 250 karakter arasında olmalı.")
        String acikAdres,
        @Pattern(regexp = "^\\d{5}$", message = "Posta kodu 5 haneli olmalı.")
        String postaKodu
) {
}
