package com.kargo.sube.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SubeGuncelleIstegi(
        @NotBlank(message = "Şube adı zorunlu.")
        @Size(min = 2, max = 100, message = "Şube adı 2 ile 100 karakter arasında olmalı.")
        String ad,
        @NotBlank(message = "İl zorunlu.")
        @Size(min = 2, max = 50, message = "İl 2 ile 50 karakter arasında olmalı.")
        String il
) {
}
