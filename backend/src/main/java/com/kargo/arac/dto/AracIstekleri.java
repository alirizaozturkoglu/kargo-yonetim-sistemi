package com.kargo.arac.dto;

import com.kargo.arac.model.AracDurumu;
import com.kargo.kargo.takipno.TakipNumarasiUretici;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public final class AracIstekleri {

    private AracIstekleri() {
    }

    public record GorevliAtamaIstegi(Long gorevliId) {
    }

    public record AracDurumuIstegi(@NotNull(message = "Araç durumu zorunlu.") AracDurumu durum) {
    }

    public record YuklemeIstegi(
            @NotBlank(message = "Takip numarası zorunlu.")
            @Pattern(regexp = TakipNumarasiUretici.BICIM, message = "Takip numarası biçimi geçersiz.")
            String takipNo
    ) {
    }
}
