package com.kargo.kargo.dto;

import com.kargo.kargo.model.KargoDurumu;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DurumGuncelleIstegi(
        @NotNull(message = "Yeni durum zorunlu.")
        KargoDurumu yeniDurum,
        @Size(max = 250, message = "Açıklama en fazla 250 karakter olabilir.")
        String aciklama
) {
}
