package com.kargo.sube.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SubeEkleIstegi(
        @NotBlank(message = "Şube kodu zorunlu.")
        @Pattern(regexp = "^[A-Za-z]{3}\\d{2}$", message = "Şube kodu 3 harf ve 2 rakamdan oluşmalı. Örnek: IST01")
        String kod,
        @NotBlank(message = "Şube adı zorunlu.")
        @Size(min = 2, max = 100, message = "Şube adı 2 ile 100 karakter arasında olmalı.")
        String ad,
        @NotBlank(message = "İl zorunlu.")
        @Size(min = 2, max = 50, message = "İl 2 ile 50 karakter arasında olmalı.")
        String il
) {
}
