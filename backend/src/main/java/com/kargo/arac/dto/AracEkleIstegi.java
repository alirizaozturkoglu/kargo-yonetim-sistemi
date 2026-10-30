package com.kargo.arac.dto;

import com.kargo.arac.model.AracTuru;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AracEkleIstegi(
        @NotNull(message = "Araç türü zorunlu.")
        AracTuru tur,
        @NotBlank(message = "Plaka zorunlu.")
        @Size(max = 12, message = "Plaka çok uzun.")
        String plaka,
        @NotNull(message = "Şube zorunlu.")
        Long subeId
) {
}
